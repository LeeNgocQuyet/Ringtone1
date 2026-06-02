package com.custom.ringtone.music.sounds.data.mapper

import android.net.Uri
import com.custom.ringtone.music.sounds.data.local.entity.TikTokDownloadEntity
import com.custom.ringtone.music.sounds.data.local.entity.FavoriteEntity
import com.custom.ringtone.music.sounds.data.local.entity.DownloadedRingtoneEntity
import com.custom.ringtone.music.sounds.domain.Ringtone
import com.custom.ringtone.music.sounds.domain.RingtoneAudioPreview
import com.custom.ringtone.music.sounds.util.AudioSource
import java.io.File


fun Ringtone.toFavoriteEntity(): FavoriteEntity {
    return FavoriteEntity(
        ringtoneId = id,
        title = name ?: "",
        categoryId = categoryId ?: 0,
        duration = duration,
        audioUrl = audioPath ?: "",
        source = source ?: AudioSource.RINGTONE,
    )
}
fun FavoriteEntity.toDomain(): Ringtone {
    return Ringtone(
        id = ringtoneId,
        name = title,
        duration = duration,
        audioPath = audioUrl,
        categoryId = categoryId,
        image = null,
        watchCount = null,
        source = source,
    )
}
fun DownloadedRingtoneEntity.toDomain(): Ringtone {
    return Ringtone(
        id = id,
        name = title,
        duration = duration,
        audioPath = audioUrl,
        categoryId = null,
        image = coverUrl,
        watchCount = plays,
        source = source,
    )
}

fun Ringtone.toAudioPreview(
    isDownloaded: Boolean = false,
    audioPathOverride: String? = null
): RingtoneAudioPreview {
    return RingtoneAudioPreview(
        ringtoneId = id,
        title = name ?: "",
        audioPath = audioPathOverride ?: audioPath.orEmpty(),
        duration = duration,
        isDownloaded = isDownloaded
    )
}

fun TikTokDownloadEntity.toDownloadedRingtoneEntity(): DownloadedRingtoneEntity {
    return DownloadedRingtoneEntity(
        id = ringtoneId,
        title = title,
        artist = artist,
        category = "",
        duration = duration*1000,
        coverUrl = "",
        audioUrl = Uri.fromFile(File(filePath)).toString(),
        plays = 0,
        cachedAt = downloadedAt,
        filePath = filePath,
        position = 0,
        source = AudioSource.TIKTOK,
    )
}
