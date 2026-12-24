# ProGuard rules for LUXE Music Player

# ===============================================================================
# Hilt / Dagger
# ===============================================================================
-keep class dagger.hilt.** { *; }
-keep class com.google.dagger.hilt.** { *; }
-keep class * extends dagger.hilt.android.HiltAndroidApp
-keep class * extends dagger.hilt.android.HiltApplication
-keep class * extends dagger.hilt.android.HiltFragment
-keep class * extends dagger.hilt.android.HiltViewModel

# Hilt Entry Points
-keep class * implements dagger.hilt.EntryPoint { *; }

# Dagger AssistedInject
-keep class dagger.assisted.** { *; }

# ===============================================================================
# Room Database
# ===============================================================================
-keep class com.luxe.music.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class * extends androidx.room.Entity { *; }
-keep class * extends androidx.room.Dao { *; }
-keep class * implements androidx.room.TypeConverter { *; }
-keep class * implements androidx.room.migration.Migration { *; }
-keepclassmembers class * {
    @androidx.room.Entity *;
    @androidx.room.PrimaryKey *;
    @androidx.room.ColumnInfo *;
    @androidx.room.ForeignKey *;
    @androidx.room.Index *;
    @androidx.room.TypeConverters *;
    @androidx.room.Dao *;
    @androidx.room.Query *;
    @androidx.room.Insert *;
    @androidx.room.Update *;
    @androidx.room.Delete *;
    @androidx.room.RawQuery *;
    @androidx.room.Transaction *;
}
-keepclassmembers class * extends androidx.room.RoomDatabase {
    @androidx.room.Database *;
}

# ===============================================================================
# Media3 / ExoPlayer
# ===============================================================================
-keep class androidx.media3.** { *; }
-keep class com.google.android.exoplayer2.** { *; }
-keep class com.google.android.media.** { *; }

# MediaSession
-keep class androidx.media3.session.** { *; }
-keep class androidx.media.** { *; }

# ExoPlayer specific
-keep class com.google.android.exoplayer2.upstream.** { *; }
-keep class com.google.android.exoplayer2.source.** { *; }
-keep class com.google.android.exoplayer2.extractor.** { *; }
-keep class com.google.android.exoplayer2.drm.** { *; }

# ===============================================================================
# Kotlinx Serialization
# ===============================================================================
-keep class kotlinx.serialization.** { *; }
-keep class com.luxe.music.data.model.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.Serializable *;
    @kotlinx.serialization.SerialName *;
    @kotlinx.serialization.Contextual *;
    @kotlinx.serialization.Transient *;
}

# Keep Kotlinx Serialization generated classes
-keep class kotlinx.serialization.descriptors.** { *; }
-keep class kotlinx.serialization.encoding.** { *; }
-keep class kotlinx.serialization.json.** { *; }

# ===============================================================================
# Coil Image Loading
# ===============================================================================
-keep class coil.** { *; }
-keep class coil3.** { *; }

# ===============================================================================
# OkHttp / Retrofit
# ===============================================================================
-keep class okhttp3.** { *; }
-keep class okio.** { *; }
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* *;
}

# ===============================================================================
# Coroutines / Flow
# ===============================================================================
-keep class kotlinx.coroutines.** { *; }
-keepclassmembers class * {
    @kotlinx.coroutines.** *;
}

# ===============================================================================
# WebView / JavaScript Bridge
# ===============================================================================
-keep class com.luxe.music.ui.JavaScriptBridge { *; }
-keepclassmembers class com.luxe.music.ui.JavaScriptBridge {
    @android.webkit.JavascriptInterface *;
}

# ===============================================================================
# Application classes
# ===============================================================================
-keep class com.luxe.music.LuxeApplication { *; }
-keep class com.luxe.music.ui.MainActivity { *; }

# ===============================================================================
# Services and Receivers
# ===============================================================================
-keep class com.luxe.music.player.LuxeMediaSessionService { *; }
-keep class com.luxe.music.player.MediaButtonReceiver { *; }
-keep class com.luxe.music.player.PlaybackNotificationManager { *; }
-keep class com.luxe.music.player.ExoPlayerWrapper { *; }
-keep class com.luxe.music.player.VisualizerManager { *; }
-keep class com.luxe.music.player.EqualizerManager { *; }
-keep class com.luxe.music.player.AudioEffectsManager { *; }

# ===============================================================================
# Kotlin Standard Library
# ===============================================================================
-keep class kotlin.** { *; }
-keep class kotlinx.coroutines.** { *; }
-keep class kotlinx.serialization.** { *; }

# ===============================================================================
# Google Common (Guava) - used for ListenableFuture
# ===============================================================================
-keep class com.google.common.** { *; }
-keep class com.google.common.util.concurrent.** { *; }

# ===============================================================================
# Hilt specific: Keep ViewModel factory and AssistedInject
# ===============================================================================
-keep class dagger.hilt.android.internal.lifecycle.HiltViewModelFactory { *; }
-keep class dagger.hilt.android.internal.managers.** { *; }

# ===============================================================================
# Prevent obfuscation of resource classes
# ===============================================================================
-keep class **.R
-keep class **.R$* {
    <fields>;
}

# ===============================================================================
# Keep annotations
# ===============================================================================
-keep @interface * { *; }
-keepclassmembers class * {
    @interface *;
}

# ===============================================================================
# Remove logging in release builds
# ===============================================================================
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}