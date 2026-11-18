# Proguard rules for Panda Browser release build
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable

# Keep WebView, JavaScript interface, and WebSettings
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keep class android.webkit.** { *; }
-keep class androidx.webkit.** { *; }

# Keep Kotlin Coroutines internal classes to prevent IllegalAccessError
-keep class kotlinx.coroutines.** { *; }
-keep class kotlin.coroutines.** { *; }
-keep class kotlin.sequences.** { *; }

# Keep Compose runtime
-keep class androidx.compose.runtime.** { *; }

# Keep data models
-keep class com.panda.browser.data.** { *; }
