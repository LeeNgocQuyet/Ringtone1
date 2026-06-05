# --- Debug stack traces ---
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes *Annotation*

# --- Kotlin ---
-dontwarn kotlin.**
-keep class kotlin.Metadata { *; }
-keepclassmembers class **$WhenMappings {
    <fields>;
}
-keepclassmembers class kotlin.coroutines.** {
    *;
}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# --- Gson (API + TikTok navigation JSON) ---
-keep class com.google.gson.** { *; }
-keep class * extends com.google.gson.TypeAdapter
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

-keep class com.custom.ringtone.music.sounds.data.remote.dto.** { <fields>; }
-keep class com.custom.ringtone.music.sounds.domain.** { <fields>; }

# --- Retrofit ---
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation

-keep interface com.custom.ringtone.music.sounds.data.remote.api.** { *; }

# --- OkHttp (AudioFileDownloader) ---
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-keep class okio.** { *; }

-keep class com.custom.ringtone.music.sounds.data.remote.AudioFileDownloader { *; }

# --- Room (download history / saved ringtones) ---
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *
-keep class com.custom.ringtone.music.sounds.data.local.** { *; }
-keep enum com.custom.ringtone.music.sounds.util.AudioSource { *; }

# --- Hilt / Dagger ---
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }
-keep @dagger.hilt.android.lifecycle.HiltViewModel class * { *; }
-keep class com.custom.ringtone.music.sounds.di.** { *; }
-keep class * implements dagger.hilt.internal.GeneratedComponent
-keep class **_HiltModules_** { *; }
-keep class **_HiltComponents_** { *; }
-keep class **_Factory { *; }
-keep class **_MembersInjector { *; }

# --- Kotlinx Serialization (navigation routes) ---
-keep @kotlinx.serialization.Serializable class * { *; }
-keep class com.custom.ringtone.music.sounds.navigation.Routes { *; }
-keep class com.custom.ringtone.music.sounds.navigation.Routes$* { *; }

# --- Media3 / ExoPlayer ---
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# --- Download ringtone flow ---
-keep class com.custom.ringtone.music.sounds.ui.audio_info.AudioDownloadViewModel { *; }
-keep class com.custom.ringtone.music.sounds.ui.ringtone_preview.RingtoneAudioPreviewViewModel { *; }
-keep class com.custom.ringtone.music.sounds.ui.download.** { *; }
-keep class com.custom.ringtone.music.sounds.ui.download_audio_preview.** { *; }
-keep class com.custom.ringtone.music.sounds.ui.download_history.** { *; }
-keep class com.custom.ringtone.music.sounds.util.SystemRingtoneHelper { *; }
-keep class com.custom.ringtone.music.sounds.util.RingtoneType { *; }

# --- Compose / Android ---
-keep class * extends android.app.Application
-keep class * extends androidx.activity.ComponentActivity
-keep class com.custom.ringtone.music.sounds.MainActivity { *; }
-keep class com.custom.ringtone.music.sounds.RingtoneApplication { *; }
-keep class com.custom.ringtone.music.sounds.BuildConfig { *; }

# --- Parcelize ---
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}
