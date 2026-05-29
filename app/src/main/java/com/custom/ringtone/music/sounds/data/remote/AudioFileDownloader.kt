package com.custom.ringtone.music.sounds.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.IOException
import javax.inject.Inject

class AudioFileDownloader @Inject constructor(
    private val client: OkHttpClient
) {
    suspend fun download(
        audioUrl: String,
        destination: File,
        onProgress: (Float) -> Unit = {}
    ): File = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(audioUrl)
            .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 10)")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IOException("Server returned ${response.code}")
                }

                val body = response.body ?: throw IOException("Response body is empty")
                val contentLength = body.contentLength()
                var totalRead = 0L
                var lastEmittedPct = -1

                body.byteStream().use { input ->
                    destination.outputStream().use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        while (true) {
                            val count = input.read(buffer)
                            if (count == -1) break

                            output.write(buffer, 0, count)
                            totalRead += count

                            if (contentLength > 0) {
                                val pct = ((totalRead * 100) / contentLength)
                                    .toInt()
                                    .coerceIn(0, 100)
                                if (pct != lastEmittedPct) {
                                    lastEmittedPct = pct
                                    onProgress(
                                        (totalRead.toFloat() / contentLength).coerceIn(0f, 1f)
                                    )
                                }
                            }
                        }
                    }
                }
                onProgress(1f)
            }
            destination
        } catch (exception: Exception) {
            destination.delete()
            throw exception
        }
    }
}
