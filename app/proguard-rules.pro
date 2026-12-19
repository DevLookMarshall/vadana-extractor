# Keep FFmpegKit & SmartException JNI classes and native callbacks
-keep class com.arthenica.ffmpegkit.** { *; }
-keep class com.arthenica.smartexception.** { *; }
-dontwarn com.arthenica.ffmpegkit.**
-dontwarn com.arthenica.smartexception.**

# Keep Android entry points & ViewModel
-keep class ir.vadana.extractor.MainActivity { *; }
-keep class ir.vadana.extractor.service.ExtractionService { *; }
-keep class ir.vadana.extractor.ui.MainViewModel { *; }

# Keep OkHttp / Okio optional TLS provider references clean
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Preserve stack trace line numbers for diagnostics
-keepattributes SourceFile,LineNumberTable
