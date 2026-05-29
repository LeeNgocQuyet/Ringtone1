package com.custom.ringtone.music.sounds.util

import android.content.ContentValues
import android.content.Context
import android.media.RingtoneManager
import android.os.Environment
import android.provider.MediaStore
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream

object SystemRingtoneHelper {

    fun resolveAudioFile(audioPath: String): File? {
        if (audioPath.isEmpty() || audioPath.startsWith("http")) return null

        val file = if (audioPath.startsWith("file://")) {
            File(audioPath.toUri().path ?: return null)
        } else {
            File(audioPath)
        }
        return file.takeIf { it.exists() }
    }

    suspend fun setAsSystemSound(
        context: Context,
        audioPath: String,
        title: String,
        type: RingtoneType,
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val internalFile = resolveAudioFile(audioPath) ?: return@withContext false
            val appContext = context.applicationContext
            val resolver = appContext.contentResolver
            val audioUri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI

            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, internalFile.name)
                put(MediaStore.MediaColumns.TITLE, title)
                put(MediaStore.MediaColumns.MIME_TYPE, "audio/mpeg")
                val folder = when (type) {
                    RingtoneType.ALARM -> Environment.DIRECTORY_ALARMS
                    RingtoneType.NOTIFICATION -> Environment.DIRECTORY_NOTIFICATIONS
                    RingtoneType.RINGTONE -> Environment.DIRECTORY_RINGTONES
                }
                put(MediaStore.MediaColumns.RELATIVE_PATH, folder)
                put(MediaStore.Audio.Media.IS_RINGTONE, type == RingtoneType.RINGTONE)
                put(MediaStore.Audio.Media.IS_NOTIFICATION, type == RingtoneType.NOTIFICATION)
                put(MediaStore.Audio.Media.IS_ALARM, type == RingtoneType.ALARM)
            }

            val newUri = resolver.insert(audioUri, values) ?: return@withContext false
            resolver.openOutputStream(newUri)?.use { output ->
                FileInputStream(internalFile).use { input -> input.copyTo(output) }
            }
            RingtoneManager.setActualDefaultRingtoneUri(appContext, type.value, newUri)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
