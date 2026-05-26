package com.example.ringtonev2.ui.audioInfo

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ringtonev2.data.local.dao.DownloadedRingtoneDao
import com.example.ringtonev2.data.local.entity.TikTokDownloadEntity
import com.example.ringtonev2.data.mapper.toDownloadedRingtoneEntity
import com.example.ringtonev2.data.remote.AudioFileDownloader
import com.example.ringtonev2.data.remote.dto.TikTokData
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject


@HiltViewModel
class AudioDownloadViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val downloadedRingtoneDao: DownloadedRingtoneDao,
    private val audioFileDownloader: AudioFileDownloader
) : ViewModel() {

    private val _uiState = MutableStateFlow<AudioDownloadUiState>(AudioDownloadUiState.Idle)
    val uiState: StateFlow<AudioDownloadUiState> = _uiState.asStateFlow()

    fun reset() {
        _uiState.value = AudioDownloadUiState.Idle
    }
    fun markInvalidUrl() {
        _uiState.value = AudioDownloadUiState.Error
    }

    fun startDownloadIfNeeded(audioUrl: String, data: TikTokData) {
        if (_uiState.value != AudioDownloadUiState.Idle) return
        downloadFileInternal(audioUrl, data)
    }

    private fun downloadFileInternal(audioUrl: String, data: TikTokData) {
        val fileName = "tiktok_${System.currentTimeMillis()}.mp3"
        val file = File(appContext.filesDir, fileName)
        viewModelScope.launch {
            _uiState.value = AudioDownloadUiState.Downloading(0f)
            try {
                audioFileDownloader.download(audioUrl, file) { progress ->
                    _uiState.value = AudioDownloadUiState.Downloading(progress)
                }
                Log.d("AudioDownloadViewModel", "Saved internal: ${file.absolutePath}")
                val entity = TikTokDownloadEntity(
                    ringtoneId = data.id ?: "",
                    title = data.title ?: "Unknown",
                    artist = data.author?.nickname ?: "Unknown",
                    filePath = file.absolutePath,
                    downloadedAt = System.currentTimeMillis(),
                    duration = data.duration ?: 0L
                )
                downloadedRingtoneDao.saveDownloadedRingtone(entity.toDownloadedRingtoneEntity())
                Log.d("AudioDownloadViewModel", "Saved to database: $entity")
                _uiState.value = AudioDownloadUiState.Success(file.absolutePath)
            } catch (e: Exception) {
                Log.e("AudioDownloadViewModel", "Download failed", e)
                _uiState.value = AudioDownloadUiState.Error
            }
        }
    }
}
