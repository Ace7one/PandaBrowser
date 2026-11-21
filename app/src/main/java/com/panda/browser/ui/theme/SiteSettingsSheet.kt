package com.panda.browser.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.IconButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoDelete
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material.icons.rounded.Vrpano
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.panda.browser.data.BrowserSettings
import com.panda.browser.data.SitePermissionState
import com.panda.browser.util.HapticsManager

/**
 * Dedicated Site Settings Sheet for granular, operational management of
 * web permissions, JavaScript execution, popups, and unused permission auto-revocation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiteSettingsSheet(
    visible: Boolean,
    settings: BrowserSettings,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val context = LocalContext.current
    val siteSettings = settings.siteSettings
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var showUnusedPermissionInfo by remember { mutableStateOf(false) }
    var showDeleteAllDataConfirmDialog by remember { mutableStateOf(false) }
    var showSiteDataViewerSheet by remember { mutableStateOf(false) }
    var showAddExceptionDialog by remember { mutableStateOf(false) }
    var newExceptionDomain by remember { mutableStateOf("") }
    var newExceptionAllow by remember { mutableStateOf(true) }

    fun triggerTapHaptic() {
        HapticsManager.performTap(context, settings.hapticIntensity)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Surface(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.outlineVariant
            ) {}
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .drawVerticalScrollbar(scrollState)
                .verticalScroll(scrollState)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Site Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                BouncyIconButton(
                    onClick = {
                        triggerTapHaptic()
                        onDismiss()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Hardware & Media Permissions
            Text(
                text = "Permissions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Location
                    TriStatePermissionRow(
                        icon = Icons.Rounded.LocationOn,
                        title = "Location",
                        subtitle = "Access precise physical geolocation",
                        state = siteSettings.location,
                        onStateChange = {
                            triggerTapHaptic()
                            siteSettings.location = it
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Camera
                    TriStatePermissionRow(
                        icon = Icons.Rounded.Videocam,
                        title = "Camera",
                        subtitle = "Video capture & WebRTC streaming",
                        state = siteSettings.camera,
                        onStateChange = {
                            triggerTapHaptic()
                            siteSettings.camera = it
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Microphone
                    TriStatePermissionRow(
                        icon = Icons.Rounded.Mic,
                        title = "Microphone",
                        subtitle = "Audio capture & voice input",
                        state = siteSettings.microphone,
                        onStateChange = {
                            triggerTapHaptic()
                            siteSettings.microphone = it
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Notifications
                    TriStatePermissionRow(
                        icon = Icons.Rounded.Notifications,
                        title = "Notifications",
                        subtitle = "Web alerts & background pushes",
                        state = siteSettings.notifications,
                        onStateChange = {
                            triggerTapHaptic()
                            siteSettings.notifications = it
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Content & Window Behaviors
            Text(
                text = "Content & Scripts",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // JavaScript
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .bouncyClick(cornerRadius = 12.dp) {
                                triggerTapHaptic()
                                siteSettings.javascriptAllowed = !siteSettings.javascriptAllowed
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Code, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                            Column {
                                Text("JavaScript", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    if (siteSettings.javascriptAllowed) "Allowed (Recommended)" else "Blocked",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = siteSettings.javascriptAllowed,
                            onCheckedChange = {
                                triggerTapHaptic()
                                siteSettings.javascriptAllowed = it
                            }
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Popups and redirects
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .bouncyClick(cornerRadius = 12.dp) {
                                triggerTapHaptic()
                                siteSettings.popupsAndRedirects = !siteSettings.popupsAndRedirects
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                            Column {
                                Text("Pop-ups and redirects", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    if (siteSettings.popupsAndRedirects) "Allowed (Default)" else "Blocked",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = siteSettings.popupsAndRedirects,
                            onCheckedChange = {
                                triggerTapHaptic()
                                siteSettings.popupsAndRedirects = it
                            }
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Motion Sensors
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .bouncyClick(cornerRadius = 12.dp) {
                                triggerTapHaptic()
                                siteSettings.motionSensors = !siteSettings.motionSensors
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.ScreenRotation, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                            Column {
                                Text("Motion Sensors", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    if (siteSettings.motionSensors) "Allowed (Default — Gyroscope & Accelerometer)" else "Blocked",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = siteSettings.motionSensors,
                            onCheckedChange = {
                                triggerTapHaptic()
                                siteSettings.motionSensors = it
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Advanced Capabilities & Hardware Interop
            Text(
                text = "Hardware & Advanced APIs",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Clipboard (Tri-state: Ask First [Default], Allowed, Blocked)
                    TriStatePermissionRow(
                        icon = Icons.Rounded.ContentPaste,
                        title = "Clipboard",
                        subtitle = "Read text and images copied to clipboard",
                        state = siteSettings.clipboard,
                        onStateChange = {
                            triggerTapHaptic()
                            siteSettings.clipboard = it
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // USB
                    BiStatePermissionRow(
                        icon = Icons.Rounded.Usb,
                        title = "USB",
                        subtitle = "Connect to WebUSB external devices",
                        state = siteSettings.usb,
                        onStateChange = {
                            triggerTapHaptic()
                            siteSettings.usb = it
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Serial Port
                    BiStatePermissionRow(
                        icon = Icons.Rounded.Cable,
                        title = "Serial Port",
                        subtitle = "Access WebSerial microcontrollers & ports",
                        state = siteSettings.serialPort,
                        onStateChange = {
                            triggerTapHaptic()
                            siteSettings.serialPort = it
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // NFC
                    BiStatePermissionRow(
                        icon = Icons.Rounded.Nfc,
                        title = "NFC",
                        subtitle = "Tap and read contactless WebNFC tags",
                        state = siteSettings.nfc,
                        onStateChange = {
                            triggerTapHaptic()
                            siteSettings.nfc = it
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // File Editing
                    BiStatePermissionRow(
                        icon = Icons.Rounded.Description,
                        title = "File Editing",
                        subtitle = "File System Access API local file modification",
                        state = siteSettings.fileEditing,
                        onStateChange = {
                            triggerTapHaptic()
                            siteSettings.fileEditing = it
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Virtual Reality (VR)
                    BiStatePermissionRow(
                        icon = Icons.Rounded.Vrpano,
                        title = "Virtual Reality (VR)",
                        subtitle = "Immersive WebXR 3D VR sessions",
                        state = siteSettings.virtualReality,
                        onStateChange = {
                            triggerTapHaptic()
                            siteSettings.virtualReality = it
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Augmented Reality (AR)
                    BiStatePermissionRow(
                        icon = Icons.Rounded.ViewInAr,
                        title = "Augmented Reality (AR)",
                        subtitle = "WebXR camera tracking and spatial planes",
                        state = siteSettings.augmentedReality,
                        onStateChange = {
                            triggerTapHaptic()
                            siteSettings.augmentedReality = it
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Apps on device
                    BiStatePermissionRow(
                        icon = Icons.Rounded.OpenInBrowser,
                        title = "Apps on device",
                        subtitle = "Launch installed apps from external URL schemes",
                        state = siteSettings.appsOnDevice,
                        onStateChange = {
                            triggerTapHaptic()
                            siteSettings.appsOnDevice = it
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Automated Permission Hygiene (At the bottom, on by default)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .bouncyClick(cornerRadius = 20.dp) {
                            triggerTapHaptic()
                            siteSettings.autoRevokeUnused = !siteSettings.autoRevokeUnused
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoDelete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Auto-remove unused permissions",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                BouncyIconButton(
                                    onClick = {
                                        triggerTapHaptic()
                                        showUnusedPermissionInfo = true
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = "Info",
                                        tint = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (siteSettings.autoRevokeUnused) "On — Revokes permissions from inactive sites" else "Off",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = siteSettings.autoRevokeUnused,
                        onCheckedChange = {
                            triggerTapHaptic()
                            siteSettings.autoRevokeUnused = it
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 5. Stored Site Data & Device Storage (Like in Brave)
            Text(
                text = "Stored Site Data & Storage",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Toggle: Allow sites to save data on device
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .bouncyClick(cornerRadius = 12.dp) {
                                triggerTapHaptic()
                                siteSettings.allowSiteDataOnDevice = !siteSettings.allowSiteDataOnDevice
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "Save data on device",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (siteSettings.allowSiteDataOnDevice) "Websites can store cookies, offline databases & local storage" else "Websites are blocked from saving persistent local data",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = siteSettings.allowSiteDataOnDevice,
                            onCheckedChange = {
                                triggerTapHaptic()
                                siteSettings.allowSiteDataOnDevice = it
                            }
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Button: View Stored Site Data & Manage
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .bouncyClick(cornerRadius = 12.dp) {
                                triggerTapHaptic()
                                showSiteDataViewerSheet = true
                            }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "Stored Site Data",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "View stored websites, databases, cookies, and clear all data",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Site Exceptions Header
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Site Exceptions (${siteSettings.siteDataExceptions.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Custom storage rules per website",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (siteSettings.siteDataExceptions.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        siteSettings.siteDataExceptions.forEach { exc ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (exc.isAllowed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                                    ) {
                                        Text(
                                            text = if (exc.isAllowed) "Allowed" else "Blocked",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (exc.isAllowed) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = exc.domain,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                BouncyIconButton(
                                    onClick = {
                                        triggerTapHaptic()
                                        siteSettings.removeSiteDataException(exc.domain)
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Expanded Add Exception Button on the bottom
                    FilledTonalButton(
                        onClick = {
                            triggerTapHaptic()
                            newExceptionDomain = ""
                            newExceptionAllow = true
                            showAddExceptionDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Site Exception", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    val originsList = remember { mutableStateListOf<Pair<String, Long>>() }
    var isOriginLoading by remember { mutableStateOf(false) }

    fun refreshOrigins() {
        isOriginLoading = true
        try {
            android.webkit.WebStorage.getInstance().getOrigins { map ->
                originsList.clear()
                if (map != null) {
                    val cookieManager = android.webkit.CookieManager.getInstance()
                    for ((_, originObj) in map) {
                        if (originObj is android.webkit.WebStorage.Origin) {
                            val cookies = try { cookieManager.getCookie(originObj.origin) } catch (_: Throwable) { null }
                            // Filter out 0-byte ghost origins that have no cookies
                            if (originObj.usage > 0L || !cookies.isNullOrEmpty()) {
                                originsList.add(originObj.origin to originObj.usage)
                            }
                        }
                    }
                }
                isOriginLoading = false
            }
        } catch (_: Exception) {
            isOriginLoading = false
        }
    }

    fun formatUsage(usage: Long): String {
        return when {
            usage <= 0L -> "Cookies only"
            usage < 1024L -> "< 1 KB data stored"
            usage < 1024L * 1024L -> "${usage / 1024L} KB data stored"
            else -> String.format(java.util.Locale.US, "%.1f MB data stored", usage / (1024.0 * 1024.0))
        }
    }

    // Delete All Site Data Confirmation Dialog
    if (showDeleteAllDataConfirmDialog) {
        AlertDialog(
            onDismissRequest = {
                triggerTapHaptic()
                showDeleteAllDataConfirmDialog = false
            },
            icon = {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = MaterialTheme.colorScheme.error)
            },
            title = {
                Text("Delete All Stored Site Data?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text("This will permanently remove all offline storage, WebSQL databases, IndexedDB data, and cookies stored by all websites on your device.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        triggerTapHaptic()
                        try {
                            val cookieManager = android.webkit.CookieManager.getInstance()
                            cookieManager.removeAllCookies {
                                cookieManager.flush()
                                val webStorage = android.webkit.WebStorage.getInstance()
                                if (androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.DELETE_BROWSING_DATA)) {
                                    try {
                                        androidx.webkit.WebStorageCompat.deleteBrowsingData(
                                            webStorage,
                                            androidx.core.content.ContextCompat.getMainExecutor(context)
                                        ) {
                                            try { context.cacheDir.deleteRecursively() } catch (_: Exception) {}
                                            refreshOrigins()
                                        }
                                    } catch (_: Throwable) {
                                        val originsToDelete = originsList.map { it.first }.toList()
                                        for (origin in originsToDelete) {
                                            webStorage.deleteOrigin(origin)
                                        }
                                        webStorage.deleteAllData()
                                        try { context.cacheDir.deleteRecursively() } catch (_: Exception) {}
                                        coroutineScope.launch {
                                            kotlinx.coroutines.delay(350)
                                            refreshOrigins()
                                        }
                                    }
                                } else {
                                    val originsToDelete = originsList.map { it.first }.toList()
                                    for (origin in originsToDelete) {
                                        webStorage.deleteOrigin(origin)
                                    }
                                    webStorage.deleteAllData()
                                    try { context.cacheDir.deleteRecursively() } catch (_: Exception) {}
                                    coroutineScope.launch {
                                        kotlinx.coroutines.delay(350)
                                        refreshOrigins()
                                    }
                                }
                            }
                        } catch (_: Exception) {}
                        HapticsManager.performDismiss(context, settings.hapticIntensity)
                        showDeleteAllDataConfirmDialog = false
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Delete All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDataConfirmDialog = false }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    // Stored Site Data Viewer Sheet
    if (showSiteDataViewerSheet) {
        LaunchedEffect(Unit) {
            refreshOrigins()
        }

        ModalBottomSheet(
            onDismissRequest = { showSiteDataViewerSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Stored Site Data",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${originsList.size} websites storing offline data on this device",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    BouncyIconButton(onClick = { showSiteDataViewerSheet = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isOriginLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Reading local storage...", color = MaterialTheme.colorScheme.outline)
                    }
                } else if (originsList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.Storage,
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No stored site data or cookies found",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .heightIn(max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(originsList) { (origin, usage) ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = origin,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = formatUsage(usage),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            triggerTapHaptic()
                                            try {
                                                android.webkit.WebStorage.getInstance().deleteOrigin(origin)
                                                originsList.removeAll { it.first == origin }
                                            } catch (_: Exception) {}
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Delete",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Delete all site data button at the bottom
                Button(
                    onClick = {
                        if (originsList.isNotEmpty()) {
                            triggerTapHaptic()
                            showDeleteAllDataConfirmDialog = true
                        }
                    },
                    enabled = originsList.isNotEmpty() && !isOriginLoading,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                    )
                ) {
                    Icon(imageVector = Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Delete All Site Data", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // Add Site Exception Dialog
    if (showAddExceptionDialog) {
        AlertDialog(
            onDismissRequest = { showAddExceptionDialog = false },
            icon = {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            },
            title = {
                Text("Add Site Storage Exception", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Specify a domain (e.g. nytimes.com, github.com) and whether to allow or block saving data on device:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newExceptionDomain,
                        onValueChange = { newExceptionDomain = it },
                        label = { Text("Website Domain") },
                        placeholder = { Text("example.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .bouncyClick(cornerRadius = 8.dp) {
                                triggerTapHaptic()
                                newExceptionAllow = true
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = newExceptionAllow,
                            onClick = {
                                triggerTapHaptic()
                                newExceptionAllow = true
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Allow saving data on device", style = MaterialTheme.typography.bodyMedium)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .bouncyClick(cornerRadius = 8.dp) {
                                triggerTapHaptic()
                                newExceptionAllow = false
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = !newExceptionAllow,
                            onClick = {
                                triggerTapHaptic()
                                newExceptionAllow = false
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Block saving data on device", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        triggerTapHaptic()
                        if (newExceptionDomain.isNotBlank()) {
                            siteSettings.addSiteDataException(newExceptionDomain, newExceptionAllow)
                        }
                        showAddExceptionDialog = false
                    }
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddExceptionDialog = false }) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }

    if (showUnusedPermissionInfo) {
        AlertDialog(
            onDismissRequest = {
                triggerTapHaptic()
                showUnusedPermissionInfo = false
            },
            icon = {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
            },
            title = {
                Text("Automatic Permission Revocation", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "When enabled, Panda actively monitors site interaction lifecycles. If you haven't visited a website in 30 days, any sensitive device permissions granted to it (such as camera, microphone, or location) are automatically revoked and cleared to safeguard your privacy and battery life."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        triggerTapHaptic()
                        showUnusedPermissionInfo = false
                    }
                ) {
                    Text("Got it")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

@Composable
private fun TriStatePermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    state: SitePermissionState,
    onStateChange: (SitePermissionState) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Column {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SiteOptionChip(
                label = "Ask First",
                isSelected = state == SitePermissionState.ASK_FIRST,
                onClick = { onStateChange(SitePermissionState.ASK_FIRST) },
                modifier = Modifier.weight(1f)
            )
            SiteOptionChip(
                label = "Allowed",
                isSelected = state == SitePermissionState.ALLOWED,
                onClick = { onStateChange(SitePermissionState.ALLOWED) },
                modifier = Modifier.weight(1f)
            )
            SiteOptionChip(
                label = "Blocked",
                isSelected = state == SitePermissionState.BLOCKED,
                onClick = { onStateChange(SitePermissionState.BLOCKED) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BiStatePermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    state: SitePermissionState,
    onStateChange: (SitePermissionState) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Column {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SiteOptionChip(
                label = "Ask First",
                isSelected = state == SitePermissionState.ASK_FIRST,
                onClick = { onStateChange(SitePermissionState.ASK_FIRST) },
                modifier = Modifier.weight(1f)
            )
            SiteOptionChip(
                label = "Blocked",
                isSelected = state == SitePermissionState.BLOCKED,
                onClick = { onStateChange(SitePermissionState.BLOCKED) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SiteOptionChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .bouncyClick(cornerRadius = 12.dp, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 7.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                maxLines = 1,
                softWrap = false,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
