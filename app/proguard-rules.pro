# CameraX OEM Extensions classes loaded reflectively (e.g., Samsung One UI 7)
-keep class androidx.camera.extensions.impl.** { *; }
-dontwarn androidx.camera.extensions.impl.**
-keepclassmembers class * implements androidx.camera.extensions.impl.** { *; }

# Keep Camera2 config provider and ViewModel constructors
-keep class androidx.camera.camera2.Camera2Config$DefaultProvider { *; }
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# Suppress benign kotlinx.coroutines / sun.misc.Unsafe warnings in R8 release builds
-dontwarn sun.misc.Unsafe
-dontwarn kotlinx.coroutines.debug.**
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
