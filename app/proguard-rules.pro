# Proguard rules for Panda Browser release build
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable

# Keep WebView, JavaScript interface, and WebSettings
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keep class android.webkit.** { *; }
-keep class androidx.webkit.** { *; }

# Keep Kotlin Coroutines internal classes
-keep class kotlinx.coroutines.** { *; }
-keep class kotlin.coroutines.** { *; }
-keep class kotlin.sequences.** { *; }

# Keep Compose runtime
-keep class androidx.compose.runtime.** { *; }

# Keep PandaBrowser models, downloaders, and backup managers
-keep class com.panda.browser.** { *; }
-keepclassmembers class com.panda.browser.** { *; }
-keep class com.panda.browser.BuildConfig { *; }
