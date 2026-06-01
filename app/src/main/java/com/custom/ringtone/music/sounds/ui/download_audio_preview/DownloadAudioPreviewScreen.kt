package com.custom.ringtone.music.sounds.ui.download_audio_preview

import com.custom.ringtone.music.sounds.ui.theme.*

import java.io.File
import android.net.Uri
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
import androidx.core.net.toUri
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay

import com.custom.ringtone.music.sounds.R
import com.custom.ringtone.music.sounds.components.AssignUsageDialog
import com.custom.ringtone.music.sounds.components.BackNavigationIconButton
import com.custom.ringtone.music.sounds.components.SetRingtoneSuccessDialog
import com.custom.ringtone.music.sounds.ui.theme.AppTypography
import com.custom.ringtone.music.sounds.util.RingtoneType
import com.custom.ringtone.music.sounds.util.canWriteSettings
import com.custom.ringtone.music.sounds.util.formatDurationMillisecond
import com.custom.ringtone.music.sounds.util.requestWriteSettingsPermission


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadAudioPreviewScreen(
    ringtoneId: String,
    onBack: () -> Unit
) {
    val viewModel: DownloadAudioPreviewScreenViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val isFavorite = ringtoneId in favoriteIds

    val duration = uiState.duration

    var showAssignDialog by remember {
        mutableStateOf(false)
    }
    var showSuccessDialog by remember {
        mutableStateOf(false) }

    val progress =
        if (duration > 0)
            uiState.currentPosition.toFloat() / duration
        else 0f
    val context = LocalContext.current

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build()
    }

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
        SetRingtoneSuccessDialog(
            onDismiss = { showSuccessDialog = false }
        )
    }

    LaunchedEffect(ringtoneId) {
        viewModel.load(ringtoneId)
    }
    
    LaunchedEffect(uiState.audioPath) {
        if (uiState.audioPath.isNotEmpty()) {
            val uri = if (uiState.audioPath.startsWith("http")) {
                uiState.audioPath.toUri()
            } else {
                Uri.fromFile(File(uiState.audioPath))
            }
            
            val mediaItem = MediaItem.fromUri(uri)
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
        }
    }
    
    LaunchedEffect(exoPlayer) {
        while (true) {
            viewModel.seekTo(
                exoPlayer.currentPosition
            )
            delay(300)
        }
    }
    
    DisposableEffect(exoPlayer) {
        val listener =
            object : Player.Listener {
                override fun onIsPlayingChanged(
                    isPlaying: Boolean
                ) {
                    viewModel.setPlaying(isPlaying)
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
                        color = ContentDefault,
                    )
                },
                navigationIcon = {
                    BackNavigationIconButton(onClick = onBack)
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black
                )
            )
        },
        containerColor = Color.Black
    ) { padding ->

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = BackgroundBrand)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
            ) {

                Spacer(Modifier.height(20.dp))

                // DISC IMAGE
                Box(
                    modifier = Modifier
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.bg_audio_preview),
                        contentDescription = null,
                        modifier = Modifier.size(280.dp)
                    )
                }

                Spacer(Modifier.height(32.dp))

                // TITLE + HEART
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.title,
                            style = AppTypography.bodyMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.W600
                            ),
                            color = ContentDefault
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable { viewModel.toggleFavorite(ringtoneId) },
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

                // PROGRESS BAR
                Slider(
                    value = progress,
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        thumbColor = BackgroundBrand,
                        activeTrackColor = BackgroundBrand,
                        inactiveTrackColor = BackgroundNeutral,

                        disabledThumbColor = BackgroundBrand,
                        disabledActiveTrackColor = BackgroundBrand,
                        disabledInactiveTrackColor = BackgroundNeutral,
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
                    enabled = true,
                    onValueChange = {
                        val newPosition = (it * duration).toLong()
                        exoPlayer.seekTo(newPosition)
                        viewModel.seekTo(newPosition)
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                // TIME
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        uiState.currentPosition.formatDurationMillisecond(),
                        style = AppTypography.bodySmall.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 16.sp,
                        ),
                        color = ContentSubtlest
                    )
                    Text(
                        duration.formatDurationMillisecond(),
                        style = AppTypography.bodySmall.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 16.sp,
                        ),
                        color = ContentSubtlest
                    )
                }

                Spacer(Modifier.height(30.dp))

                // 🔥 CONTROLS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    IconButton(onClick = {
                        val newPosition =
                            (exoPlayer.currentPosition - 10_000L)
                                .coerceAtLeast(0L)
                        exoPlayer.seekTo(newPosition)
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
                        val icon = if (uiState.isPlaying) R.drawable.ic_pause else R.drawable.ic_play
                        IconButton(onClick = {
                            if (exoPlayer.isPlaying) {
                                exoPlayer.pause()
                            } else {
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
                        val newPosition =
                            (exoPlayer.currentPosition + 10_000L)
                                .coerceAtMost(duration)
                        exoPlayer.seekTo(newPosition)
                    }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_go_forward_10sec),
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                // 🔥 BUTTON
                Button(
                    onClick = {
                        showAssignDialog = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BackgroundSecondary,
                    )
                ) {
                    Text(
                        stringResource(R.string.set_ring_tone),
                        color = ContentOnSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
