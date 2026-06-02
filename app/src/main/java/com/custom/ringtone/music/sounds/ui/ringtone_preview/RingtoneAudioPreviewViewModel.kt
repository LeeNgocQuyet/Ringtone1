package com.custom.ringtone.music.sounds.ui.ringtone_preview

import android.content.ContentUris
import android.content.Context
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.custom.ringtone.music.sounds.data.local.entity.DownloadedRingtoneEntity
import com.custom.ringtone.music.sounds.data.mapper.toAudioPreview
import com.custom.ringtone.music.sounds.data.mapper.toDomain
import com.custom.ringtone.music.sounds.data.remote.AudioFileDownloader
import com.custom.ringtone.music.sounds.data.remote.api.ApiService
import com.custom.ringtone.music.sounds.domain.Ringtone
import com.custom.ringtone.music.sounds.domain.RingtoneRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import androidx.core.net.toUri
import com.custom.ringtone.music.sounds.R
import com.custom.ringtone.music.sounds.util.AudioSource
import com.custom.ringtone.music.sounds.util.RingtoneType
import com.custom.ringtone.music.sounds.util.SystemRingtoneHelper


@HiltViewModel
class RingtoneAudioPreviewScreenViewModel @Inject constructor(
    private val repository: RingtoneRepository,
    private val api: ApiService,
    private val audioFileDownloader: AudioFileDownloader
) : ViewModel() {

    private val _uiState = MutableStateFlow<RingtoneAudioPreviewState>(RingtoneAudioPreviewState.Idle)
    val uiState = _uiState.asStateFlow()
    val favoriteIds =
        repository.observeFavorites()
            .map { list ->
                list.map { it.id }.toSet()
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptySet()
            )

    fun load(audioId: String) {
        viewModelScope.launch {
            _uiState.value = RingtoneAudioPreviewState.Loading

            val localAudio = repository.getDownloadedRingtoneById(audioId)
            val ringtone = localAudio?.toDomain()
            if (localAudio != null && !localAudio.filePath.isNullOrEmpty() && ringtone!= null) {
                _uiState.value = RingtoneAudioPreviewState.Success(
                    data = localAudio.toDomain().toAudioPreview(
                        isDownloaded = true,
                        audioPathOverride = Uri.fromFile(File(localAudio.filePath)).toString()
                    ),
                    ringtone = ringtone
                )
            } else {
                try {
                    val response = api.getRingtones(listIds = audioId)
                    val ringtone = response.data.first()
                    if (response.status && response.data.isNotEmpty()) {
                        val remoteAudio = response.data.first()
                        if (remoteAudio.audioPath.isNullOrBlank()) {
                            _uiState.value = RingtoneAudioPreviewState.Error(R.string.audio_not_found)
                            return@launch
                        }
                        _uiState.value = RingtoneAudioPreviewState.Success(
                            data = remoteAudio.toAudioPreview(
                                isDownloaded = false
                            ),
                            ringtone = ringtone
                        )
                    } else {
                        _uiState.value = RingtoneAudioPreviewState.Error(R.string.data_not_found)
                    }
                } catch (e: Exception) {
                    _uiState.value = RingtoneAudioPreviewState.Error(e.message ?: R.string.unknown_error)
                }
            }
        }
    }

    fun toggleFavorite() {
        val currentState = _uiState.value
        if (currentState !is RingtoneAudioPreviewState.Success) return

        viewModelScope.launch {
            repository.toggleFavorite(currentState.ringtone)
        }
    }
    fun toggleFavorite(ringtone: Ringtone) {
        viewModelScope.launch {
            repository.toggleFavorite(ringtone)
        }
    }

    fun seekTo(position: Long) {
        val currentState = _uiState.value
        if (currentState is RingtoneAudioPreviewState.Success) {
            _uiState.value = currentState.copy(data = currentState.data.copy(currentPosition = position))
        }
    }

    fun setPlaying(isPlaying: Boolean) {
        val currentState = _uiState.value
        if (currentState is RingtoneAudioPreviewState.Success) {
            _uiState.value = currentState.copy(data = currentState.data.copy(isPlaying = isPlaying))
        }
    }

    fun deleteRingtone(
        context: Context,
        onSuccess: () -> Unit
    ) {
        val currentState = _uiState.value
        if (currentState !is RingtoneAudioPreviewState.Success) return

        val appContext = context.applicationContext
        val ringtoneId = currentState.data.ringtoneId

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val ringtoneEntity = repository.getDownloadedRingtoneById(ringtoneId)
                    ?: return@launch
                if (ringtoneEntity.source != AudioSource.TIKTOK) return@launch

                deleteExternalCopies(appContext, ringtoneEntity.filePath)

                repository.deleteDownloadedRingtoneById(ringtoneId)
                repository.removeFavorite(ringtoneId)

                withContext(Dispatchers.Main) {
                    onSuccess()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun deleteExternalCopies(context: Context, filePath: String?) {
        //  Todo Tách ra thành hàm để có thể tái sử dụng
        val fileName = filePath
            ?.takeIf { it.isNotBlank() }
            ?.let { path ->
                if (path.startsWith("file://")) {
                    path.toUri().lastPathSegment
                } else {
                    File(path).name
                }
            }
            ?: return

        val resolver = context.contentResolver
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Audio.Media._ID)

        val relativePaths = arrayOf(
            "${Environment.DIRECTORY_RINGTONES}/",
            "${Environment.DIRECTORY_NOTIFICATIONS}/",
            "${Environment.DIRECTORY_ALARMS}/"
        )

        val selection: String
        val selectionArgs: Array<String>
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            selection = """
                ${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND
                ${MediaStore.MediaColumns.RELATIVE_PATH} IN (?, ?, ?)
            """.trimIndent()
            selectionArgs = arrayOf(fileName, *relativePaths)
        } else {
            selection = "${MediaStore.MediaColumns.DISPLAY_NAME} = ?"
            selectionArgs = arrayOf(fileName)
        }

        resolver.query(collection, projection, selection, selectionArgs, null)?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            while (cursor.moveToNext()) {
                val uri = ContentUris.withAppendedId(collection, cursor.getLong(idColumn))
                if (clearDefaultSoundIfNeeded(context, uri)) {
                    resolver.delete(uri, null, null)
                }
            }
        }
    }

    private fun clearDefaultSoundIfNeeded(context: Context, uri: Uri): Boolean {
        val types = listOf(
            RingtoneType.RINGTONE,
            RingtoneType.NOTIFICATION,
            RingtoneType.ALARM
        )

        var canDelete = true
        types.forEach { type ->
            val currentDefaultUri =
                RingtoneManager.getActualDefaultRingtoneUri(context, type.value)

            if (currentDefaultUri?.toString() == uri.toString()) {
                if (Settings.System.canWrite(context)) {
                    RingtoneManager.setActualDefaultRingtoneUri(context, type.value, null)
                } else {
                    canDelete = false
                }
            }
        }

        return canDelete
    }

    fun downloadRingtone(context: Context) {
        val currentState = _uiState.value
        if (currentState !is RingtoneAudioPreviewState.Success) return

        val previewData = currentState.data
        if (previewData.ringtoneId.isBlank()) {
            _uiState.value = RingtoneAudioPreviewState.Error(R.string.invalid_ringtone_id)
            return
        }
        val url = previewData.audioPath
        if (url.isBlank() || !url.startsWith("http")) {
            _uiState.value = RingtoneAudioPreviewState.Error(R.string.invalid_audio_url)
            return
        }


        viewModelScope.launch {
            try {
                _uiState.value = currentState.copy(data = previewData.copy(isDownloading = true, downloadProgress = 0))

                val fileName = "ringtone_${previewData.ringtoneId}.mp3"
                val file = File(context.applicationContext.filesDir, fileName)

                audioFileDownloader.download(url, file) { progress ->
                    val updatedState = _uiState.value
                    if (updatedState is RingtoneAudioPreviewState.Success) {
                        _uiState.value = updatedState.copy(
                            data = updatedState.data.copy(downloadProgress = (progress * 100).toInt())
                        )
                    }
                }

                val ringtoneDomain = DownloadedRingtoneEntity(
                    position = 0,
                    id = previewData.ringtoneId,
                    title = previewData.title,
                    artist = "",
                    category = "",
                    duration = previewData.duration,
                    coverUrl = "",
                    audioUrl = Uri.fromFile(File(file.absolutePath)).toString(),
                    plays = 0,
                    cachedAt = System.currentTimeMillis(),
                    filePath = file.absolutePath,
                    source = AudioSource.RINGTONE,
                )

                repository.saveDownloadedRingtone(ringtoneDomain)

                repository.updateDownloadedRingtoneFilePath(
                    previewData.ringtoneId,
                    file.absolutePath
                )

                val finalState = _uiState.value
                if (finalState is RingtoneAudioPreviewState.Success) {
                    _uiState.value = finalState.copy(data = finalState.data.copy(
                        isDownloading = false,
                        isDownloaded = true,
                        audioPath = file.absolutePath)
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
                val errorState = _uiState.value
                if (errorState is RingtoneAudioPreviewState.Success) {
                    _uiState.value = errorState.copy(data = errorState.data.copy(isDownloading = false, downloadProgress = 0))
                }
            }
        }
    }

    fun setAsSystemSound(context: Context, type: RingtoneType, onSuccess: () -> Unit) {
        val currentState = _uiState.value
        if (currentState !is RingtoneAudioPreviewState.Success) return

        viewModelScope.launch {
            val success = SystemRingtoneHelper.setAsSystemSound(
                context = context,
                audioPath = currentState.data.audioPath,
                title = currentState.data.title,
                type = type,
            )
            if (success) onSuccess()
        }
    }
}
