package com.custom.ringtone.music.sounds.ui.download_history

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.custom.ringtone.music.sounds.R
import com.custom.ringtone.music.sounds.components.BackNavigationIconButton
import com.custom.ringtone.music.sounds.components.RingtoneItemRow
import com.custom.ringtone.music.sounds.ui.theme.AppTypography
import com.custom.ringtone.music.sounds.ui.theme.Black
import com.custom.ringtone.music.sounds.ui.theme.ContentDefault
import com.custom.ringtone.music.sounds.ui.theme.ContentSubtlest


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadHistoryScreen(
    viewModel: DownloadHistoryScreenViewModel = hiltViewModel(),
    onOpenPlayer: (String) -> Unit,
    onBack: () -> Unit,
) {
    val downloadHistoryState by viewModel.downloadHistoryState.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val currentPlayingId by viewModel.currentPlayingId.collectAsState()
    val playingAudioUrl by viewModel.playingAudioUrl.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()

    val context = LocalContext.current
    val player = remember {
        ExoPlayer.Builder(context).build()
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    viewModel.onPlaybackCompleted()
                }
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    LaunchedEffect(playingAudioUrl) {
        val url = playingAudioUrl

        if (url.isNullOrBlank()) {
            player.stop()
            player.clearMediaItems()
        } else {
            player.setMediaItem(MediaItem.fromUri(url))
            player.prepare()
        }
    }

    LaunchedEffect(isPlaying, playingAudioUrl) {
        if (playingAudioUrl.isNullOrBlank()) return@LaunchedEffect

        if (isPlaying) {
            player.play()
        } else {
            player.pause()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.download_history),
                        style = AppTypography.titleMedium.copy(fontSize = 18.sp),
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
                .background(Black)
        ) {
            when (val state = downloadHistoryState) {
                DownloadHistoryState.Idle,
                DownloadHistoryState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is DownloadHistoryState.Error -> {
                    val message = when (val error = state.message) {
                        is Int -> stringResource(error)
                        else -> error.toString()
                    }
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = message,
                            color = Color.White
                        )
                    }
                }

                is DownloadHistoryState.Success -> {
                    if (state.downloads.isEmpty()) {
                        DownloadHistoryEmptyState()
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp)
                        ) {
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                            }

                            items(
                                items = state.downloads,
                                key = { it.id }
                            ) { ringtone ->
                                RingtoneItemRow(
                                    ringtone = ringtone,
                                    onPlayClick = { viewModel.togglePlaying(ringtone) },
                                    isPlaying = currentPlayingId == ringtone.id && isPlaying,
                                    onSetClick = { onOpenPlayer(ringtone.id) },
                                    onFavorite = { viewModel.toggleFavorite(ringtone) },
                                    isFavorite = ringtone.id in favoriteIds
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadHistoryEmptyState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.bg_empty),
            contentDescription = null,
            modifier = Modifier.size(132.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.empty_title),
            style = AppTypography.headlineMedium.copy(
                color = ContentDefault,
                fontSize = 24.sp,
                fontWeight = FontWeight.W600
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.download_tab_description),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            textAlign = TextAlign.Center,
            style = AppTypography.bodyLarge.copy(
                color = ContentSubtlest,
                fontSize = 16.sp,
                fontWeight = FontWeight.W500
            )
        )
    }
}
