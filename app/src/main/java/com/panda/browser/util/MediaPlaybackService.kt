package com.panda.browser.util

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.panda.browser.MainActivity

/**
 * Foreground service conforming to Android 14-17 FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK.
 * Holds active MediaSession to keep audio running and prevent process freezing
 * when PandaBrowser is backgrounded or screen turns off.
 */
class MediaPlaybackService : Service() {

    companion object {
        const val CHANNEL_ID = "panda_media_playback"
        const val CHANNEL_NAME = "Media Playback"
        const val NOTIFICATION_ID = 9002

        const val ACTION_START = "com.panda.browser.media.START"
        const val ACTION_UPDATE = "com.panda.browser.media.UPDATE"
        const val ACTION_STOP = "com.panda.browser.media.STOP"
        const val ACTION_PLAY = "com.panda.browser.media.PLAY"
        const val ACTION_PAUSE = "com.panda.browser.media.PAUSE"

        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_DOMAIN = "extra_domain"
        const val EXTRA_IS_PLAYING = "extra_is_playing"

        @Volatile
        var isPlaybackActive: Boolean = false
            private set

        fun start(context: Context, title: String, domain: String, isPlaying: Boolean = true) {
            isPlaybackActive = isPlaying
            val intent = Intent(context, MediaPlaybackService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_DOMAIN, domain)
                putExtra(EXTRA_IS_PLAYING, isPlaying)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun updateState(context: Context, isPlaying: Boolean) {
            isPlaybackActive = isPlaying
            val intent = Intent(context, MediaPlaybackService::class.java).apply {
                action = ACTION_UPDATE
                putExtra(EXTRA_IS_PLAYING, isPlaying)
            }
            context.startService(intent)
        }

        fun stop(context: Context) {
            isPlaybackActive = false
            val intent = Intent(context, MediaPlaybackService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private var mediaSession: MediaSession? = null
    private var currentTitle: String = "Playing Web Media"
    private var currentDomain: String = "Panda Background Play"
    private var isPlaying: Boolean = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        initChannel()
        initMediaSession()
    }

    private fun initChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows media playback controls when playing in background"
                setShowBadge(false)
                enableVibration(false)
                enableLights(false)
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.createNotificationChannel(channel)
        }
    }

    private fun initMediaSession() {
        mediaSession = MediaSession(this, "PandaMediaPlayback").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() {
                    isPlaying = true
                    isPlaybackActive = true
                    updateNotification()
                }

                override fun onPause() {
                    isPlaying = false
                    isPlaybackActive = false
                    updateNotification()
                }

                override fun onStop() {
                    stopService()
                }
            })
            isActive = true
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: return START_NOT_STICKY

        when (action) {
            ACTION_START -> {
                currentTitle = intent.getStringExtra(EXTRA_TITLE)?.takeIf { it.isNotBlank() } ?: "Playing Web Media"
                currentDomain = intent.getStringExtra(EXTRA_DOMAIN)?.takeIf { it.isNotBlank() } ?: "Panda Background Play"
                isPlaying = intent.getBooleanExtra(EXTRA_IS_PLAYING, true)
                isPlaybackActive = isPlaying

                updateMediaMetadata()
                updatePlaybackState()

                val notif = buildNotification()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(NOTIFICATION_ID, notif, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
                } else {
                    startForeground(NOTIFICATION_ID, notif)
                }
            }

            ACTION_UPDATE -> {
                isPlaying = intent.getBooleanExtra(EXTRA_IS_PLAYING, isPlaying)
                isPlaybackActive = isPlaying
                updatePlaybackState()
                updateNotification()
            }

            ACTION_PLAY -> {
                isPlaying = true
                isPlaybackActive = true
                updatePlaybackState()
                updateNotification()
            }

            ACTION_PAUSE -> {
                isPlaying = false
                isPlaybackActive = false
                updatePlaybackState()
                updateNotification()
            }

            ACTION_STOP -> {
                stopService()
            }
        }

        return START_NOT_STICKY
    }

    private fun updateMediaMetadata() {
        val metadata = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, currentTitle)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, currentDomain)
            .build()
        mediaSession?.setMetadata(metadata)
    }

    private fun updatePlaybackState() {
        val state = if (isPlaying) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED
        val actions = PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_STOP
        val playbackState = PlaybackState.Builder()
            .setActions(actions)
            .setState(state, PlaybackState.PLAYBACK_POSITION_UNKNOWN, 1.0f)
            .build()
        mediaSession?.setPlaybackState(playbackState)
    }

    private fun updateNotification() {
        val notif = buildNotification()
        try {
            NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, notif)
        } catch (_: SecurityException) {}
    }

    private fun buildNotification(): Notification {
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val playPauseAction = if (isPlaying) {
            val pauseIntent = PendingIntent.getService(
                this,
                1,
                Intent(this, MediaPlaybackService::class.java).apply { action = ACTION_PAUSE },
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            )
            NotificationCompat.Action.Builder(
                android.R.drawable.ic_media_pause,
                "Pause",
                pauseIntent
            ).build()
        } else {
            val playIntent = PendingIntent.getService(
                this,
                2,
                Intent(this, MediaPlaybackService::class.java).apply { action = ACTION_PLAY },
                PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
            )
            NotificationCompat.Action.Builder(
                android.R.drawable.ic_media_play,
                "Play",
                playIntent
            ).build()
        }

        val stopIntent = PendingIntent.getService(
            this,
            3,
            Intent(this, MediaPlaybackService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )
        val stopAction = NotificationCompat.Action.Builder(
            android.R.drawable.ic_menu_close_clear_cancel,
            "Stop",
            stopIntent
        ).build()

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(if (isPlaying) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause)
            .setContentTitle(currentTitle)
            .setContentText(currentDomain)
            .setContentIntent(contentIntent)
            .setOngoing(isPlaying)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(playPauseAction)
            .addAction(stopAction)
            .build()
    }

    private fun stopService() {
        isPlaybackActive = false
        mediaSession?.isActive = false
        mediaSession?.release()
        mediaSession = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(true)
        }
        stopSelf()
    }

    override fun onDestroy() {
        stopService()
        super.onDestroy()
    }
}
