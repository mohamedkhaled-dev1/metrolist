# Preserve retrace and source-context metadata. Libraries provide their own
# consumer rules; app code is referenced directly or rooted by the manifest.
-keepattributes SourceFile,LineNumberTable

# Keep real class and method names so user-submitted crash reports are readable
# without the private R8 mapping. Shrinking and optimization stay enabled.
-dontobfuscate

# Ktor's optional IntelliJ debugger detector references desktop-only JMX APIs.
-dontwarn java.lang.management.ManagementFactory
-dontwarn java.lang.management.RuntimeMXBean

# Ktor 3.6.0's unused named-module loader and receive(KClass) overload.
# Keep this list narrow so new reflection helper classes fail the release build.
-dontwarn kotlin.reflect.full.KCallables
-dontwarn kotlin.reflect.full.KClasses
-dontwarn kotlin.reflect.full.KClassifiers
-dontwarn kotlin.reflect.jvm.ReflectJvmMapping

# ScrobbleManager uses coroutine lambdas that R8 may strip as unreachable.
-keep class com.metrolist.shared.scrobble.ScrobbleManager$** { *; }

# PrivilegedInstaller reaches Shizuku's private newProcess through reflection.
-keepclassmembers class rikka.shizuku.Shizuku {
    private static rikka.shizuku.ShizukuRemoteProcess newProcess(java.lang.String[], java.lang.String[], java.lang.String);
}

# Koin ships no consumer rules of its own: in the merged configuration for the moka variant its
# three artifacts contribute a rules file with nothing in it. Koin resolves modules, definitions and
# view model factories through reflection, so -dontobfuscate alone is not enough - names survive but
# R8 can still drop code it cannot see called. Keep Koin and the view model constructors it creates.
-keep class io.insert.koin.** { *; }
-keep class * extends androidx.lifecycle.ViewModel { *; }

# Haze: the glass surface is resolved through its own effect pipeline, and R8 shrinking it would
# leave the pill and the bar painting a plain tint with no blur and no error.
-keep class dev.chrisbanes.haze.** { *; }
-dontwarn dev.chrisbanes.haze.**
