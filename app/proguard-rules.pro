# Keep Compose and Kotlin coroutine/flow metadata if R8/Proguard is enabled
-keep class de.meshkidschat.app.** { *; }
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
