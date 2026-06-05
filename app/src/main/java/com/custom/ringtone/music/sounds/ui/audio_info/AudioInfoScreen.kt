package com.custom.ringtone.music.sounds.ui.audio_info

import com.custom.ringtone.music.sounds.ui.theme.*

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.custom.ringtone.music.sounds.R
import com.custom.ringtone.music.sounds.components.BackNavigationIconButton
import com.custom.ringtone.music.sounds.data.remote.dto.TikTokData
import com.custom.ringtone.music.sounds.ui.theme.AppTypography
import com.custom.ringtone.music.sounds.util.formatDurationSecond
import com.custom.ringtone.music.sounds.util.formatSize

@androidx.annotation.OptIn(UnstableApi::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioInfoScreen(
    data: TikTokData,
    onBack: () -> Unit,
    onStartDownload: (TikTokData) -> Unit,
) {
    val viewModel: AudioInfoScreenViewModel = hiltViewModel()
    val context = LocalContext.current

    val player = remember { ExoPlayer.Builder(context).build() }

    Log.d("AudioInfoScreen", "Player: $player")

    DisposableEffect(Unit) {
        onDispose {
            player.release()
        }
    }

    LaunchedEffect(data) {
        val url = data.play ?: data.wmPlay ?: data.hdPlay
        Log.d("AudioInfoScreen", "URL: $url")
        url?.let {
            player.setMediaItem(MediaItem.fromUri(it))
            player.prepare()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.audio_info_title),
                        style = AppTypography.titleMedium.copy(
                            fontSize = 18.sp
                        ),
                        color = ContentDefault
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.75f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.DarkGray),
                contentAlignment = Alignment.Center
            ) {

                AndroidView(
                    modifier = Modifier.fillMaxWidth(),
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            this.player = player
                            useController = false
                        }
                    },
                    update = { playerView ->
                        playerView.player = player
                    },
                    onRelease = { playerView ->
                        playerView.player = null
                    }
                )


                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable {
                            viewModel.togglePlay(
                                player.isPlaying,
                                onPlay = { player.play() },
                                onPause = { player.pause() }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (!viewModel.isPlaying.value) {
                        IconButton(
                            onClick = {
                                viewModel.togglePlay(
                                    player.isPlaying,
                                    onPlay = { player.play() },
                                    onPause = { player.pause() }
                                )
                            },
                            modifier = Modifier
                                .size(64.dp)
                                .background(
                                    Color.Black.copy(alpha = 0.5f),
                                    CircleShape
                                )
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_play),
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(40.dp))
            data.author?.nickname?.let {
                Text(
                    text = it,
                    style = AppTypography.headlineMedium.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.W600
                    ),
                    color = ContentDefault,
                )
            }
            data.title?.let {
                Text(
                    text = it,
                    style = AppTypography.bodyLarge.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.W500
                    ),
                    color = ContentSubtlest,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = (data.musicInfo?.duration)?.formatDurationSecond() ?: "",
                    style = AppTypography.bodySmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.W500
                    ),
                    color = ContentSubtlest,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = data.size?.formatSize() ?: "",
                    style = AppTypography.bodySmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.W500
                    ),
                    color = ContentSubtlest,
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { onStartDownload(data) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BackgroundSecondary,
                    contentColor = Color.Black
                )
            ) {
                Text(
                    text = stringResource(R.string.download_screen),
                    style = AppTypography.labelMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.W600
                    ),
                    color = Black
                )
            }
        }
    }
}

