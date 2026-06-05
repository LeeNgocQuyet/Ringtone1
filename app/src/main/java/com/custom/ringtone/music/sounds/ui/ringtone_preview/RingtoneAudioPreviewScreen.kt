package com.custom.ringtone.music.sounds.ui.ringtone_preview

import com.custom.ringtone.music.sounds.ui.theme.*

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay

import com.custom.ringtone.music.sounds.R
import com.custom.ringtone.music.sounds.components.AssignUsageDialog
import com.custom.ringtone.music.sounds.components.BackNavigationIconButton
import com.custom.ringtone.music.sounds.components.DeleteRingtoneDialog
import com.custom.ringtone.music.sounds.components.SetRingtoneSuccessDialog
import com.custom.ringtone.music.sounds.ui.theme.AppTypography
import androidx.core.net.toUri
import com.custom.ringtone.music.sounds.util.AudioSource
import com.custom.ringtone.music.sounds.util.RingtoneType
import com.custom.ringtone.music.sounds.util.canWriteSettings
import com.custom.ringtone.music.sounds.util.formatDurationMillisecond
import com.custom.ringtone.music.sounds.util.requestWriteSettingsPermission


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RingtoneAudioPreviewScreen(
    ringtoneId: String,
    onBack: () -> Unit,
    onDeleted: () -> Unit
) {
    val viewModel: RingtoneAudioPreviewScreenViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    LaunchedEffect(ringtoneId) {
        viewModel.load(ringtoneId)
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when (val state = uiState) {
            is RingtoneAudioPreviewState.Idle,
            is RingtoneAudioPreviewState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BackgroundBrand)
                }
            }

            is RingtoneAudioPreviewState.Success -> {
                AudioPreviewContent(
                    state = state,
                    viewModel = viewModel,
                    onBack = onBack,
                    onDeleted = onDeleted
                )
            }

            is RingtoneAudioPreviewState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    val displayMessage = when (val msg = state.message) {
                        is Int -> stringResource(id = msg)
                        is String -> msg
                        else -> msg.toString()
                    }
                    Text(text = displayMessage, color = Color.Red)
                }
            }
        }
    }
    val successState = uiState as? RingtoneAudioPreviewState.Success
    val data = successState?.data

    if (data?.isDownloading ?: false) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.6f)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                CircularProgressIndicator(
                    progress = { data.downloadProgress / 100f },
                    color = BackgroundBrand,
                    strokeWidth = ProgressIndicatorDefaults.CircularStrokeWidth,
                    trackColor = ProgressIndicatorDefaults.circularIndeterminateTrackColor,
                    strokeCap = ProgressIndicatorDefaults.CircularDeterminateStrokeCap,
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.downloading) + "${data.downloadProgress}%...",
                    style = AppTypography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.W500
                    ),
                    color = Color.White
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioPreviewContent(
    state: RingtoneAudioPreviewState.Success,
    viewModel: RingtoneAudioPreviewScreenViewModel,
    onBack: () -> Unit,
    onDeleted: () -> Unit
) {
    val context = LocalContext.current
    val data = state.data
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val isFavorite = data.ringtoneId in favoriteIds
    val canDelete = state.ringtone.source == AudioSource.TIKTOK
    val duration = data.duration
    var showAssignDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build()
    }
    val progress = if (duration > 0) data.currentPosition.toFloat() / duration else 0f

    if (showAssignDialog) {
        AssignUsageDialog(
            onDismiss = { showAssignDialog = false },
            onRingtoneClick = {
                if (canWriteSettings(context)) {
                    viewModel.setAsSystemSound(context, RingtoneType.RINGTONE) {
                        showAssignDialog = false
                        showSuccessDialog = true
                    }
                } else {
                    requestWriteSettingsPermission(context)
                }
            },
            onNotifiClick = {
                if (canWriteSettings(context)) {
                    viewModel.setAsSystemSound(context, RingtoneType.NOTIFICATION) {
                        showAssignDialog = false
                        showSuccessDialog = true
                    }
                } else {
                    requestWriteSettingsPermission(context)
                }
            },
            onAlarmClick = {
                if (canWriteSettings(context)) {
                    viewModel.setAsSystemSound(context, RingtoneType.ALARM) {
                        showAssignDialog = false
                        showSuccessDialog = true
                    }
                } else {
                    requestWriteSettingsPermission(context)
                }
            }
        )
    }
    if (showSuccessDialog) {
        SetRingtoneSuccessDialog(onDismiss = { showSuccessDialog = false })
    }
    if (showDeleteDialog) {
        DeleteRingtoneDialog(
            onDismiss = {
                showDeleteDialog = false
            },
            onDelete = {
                showDeleteDialog = false
                viewModel.deleteRingtone(context) {
                    onDeleted()
                }
            }
        )
    }

    LaunchedEffect(data.audioPath) {
        if (data.audioPath.isNotEmpty()) {
            val uri = data.audioPath.toUri()
            val mediaItem = MediaItem.fromUri(uri)
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
        }
    }

    LaunchedEffect(exoPlayer) {
        while (true) {
            viewModel.seekTo(exoPlayer.currentPosition)
            delay(300)
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                viewModel.setPlaying(isPlaying)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    viewModel.setPlaying(false)
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        stringResource(R.string.audio_preview),
                        style = AppTypography.titleLarge.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.W700
                        ),
                        color = ContentDefault
                    )
                },
                navigationIcon = {
                    BackNavigationIconButton(onClick = onBack)
                },
                actions = {
                    if (canDelete) {
                        IconButton(onClick = {
                            showDeleteDialog = true
                        }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_delete),
                                contentDescription = "Delete ringtone",
                                tint = Color.Red
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        },
        containerColor = Color.Black
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(6.dp))

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(R.drawable.bg_audio_preview),
                    contentDescription = null,
                    modifier = Modifier.size(280.dp)
                )
            }
            Spacer(Modifier.height(32.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = data.title, color = ContentDefault,
                        style = AppTypography.bodyMedium.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.W600
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .clickable { viewModel.toggleFavorite() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        painter = painterResource(
                            if (isFavorite) R.drawable.ic_favorite_fullfill
                            else R.drawable.ic_favorite
                        ),
                        contentDescription = null,
                        tint = if (isFavorite) Color.Red else Color.White
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Slider(
                value = progress,
                colors = SliderDefaults.colors(
                    thumbColor = BackgroundBrand,
                    activeTrackColor = BackgroundBrand,
                    inactiveTrackColor = BackgroundNeutral
                ),
                thumb = {
                    Spacer(modifier = Modifier.size(0.dp))
                },
                track = { sliderState ->
                    SliderDefaults.Track(
                        sliderState = sliderState,
                        modifier = Modifier.height(6.dp),
                        colors = SliderDefaults.colors(
                            activeTrackColor = BackgroundBrand,
                            inactiveTrackColor = BackgroundNeutral
                        ),
                        drawStopIndicator = null,
                        drawTick = { _, _ -> }
                    )
                },
                onValueChange = {
                    val newPosition = (it * duration).toLong()
                    exoPlayer.seekTo(newPosition)
                    viewModel.seekTo(newPosition)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    data.currentPosition.formatDurationMillisecond(),
                    color = ContentSubtlest,
                    style = AppTypography.bodySmall
                )
                Text(
                    duration.formatDurationMillisecond(),
                    color = ContentSubtlest,
                    style = AppTypography.bodySmall
                )
            }

            Spacer(Modifier.height(30.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    exoPlayer.seekTo(
                        (exoPlayer.currentPosition - 10000).coerceAtLeast(
                            0
                        )
                    )
                }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_go_backward_10sec),
                        contentDescription = null,
                        tint = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(BackgroundBrand),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = if (data.isPlaying) R.drawable.ic_pause else R.drawable.ic_play
                    IconButton(onClick = {
                        if (exoPlayer.isPlaying) {
                            exoPlayer.pause()
                        } else {
                            if (exoPlayer.playbackState == Player.STATE_ENDED) {
                                exoPlayer.seekTo(0)
                                viewModel.seekTo(0)
                            }
                            exoPlayer.play()
                        }
                    }) {
                        Icon(
                            painter = painterResource(icon),
                            contentDescription = null,
                            tint = Color.Black
                        )
                    }
                }
                IconButton(onClick = {
                    exoPlayer.seekTo(
                        (exoPlayer.currentPosition + 10000).coerceAtMost(
                            duration
                        )
                    )
                }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_go_forward_10sec),
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    if (data.isDownloaded) {
                        showAssignDialog = true
                    } else {
                        viewModel.downloadRingtone(context)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                enabled = !data.isDownloading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BackgroundSecondary
                )
            ) {
                Text(
                    text = if (data.isDownloaded) stringResource(R.string.set_ring_tone) else stringResource(
                        R.string.download_screen
                    ),
                    color = ContentOnSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
