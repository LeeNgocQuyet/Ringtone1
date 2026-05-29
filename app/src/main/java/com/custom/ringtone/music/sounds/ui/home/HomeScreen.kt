package com.custom.ringtone.music.sounds.ui.home

import com.custom.ringtone.music.sounds.ui.theme.*

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.custom.ringtone.music.sounds.R
import com.custom.ringtone.music.sounds.components.RingtoneItemRow
import com.custom.ringtone.music.sounds.domain.Category
import com.custom.ringtone.music.sounds.ui.theme.AppTypography

@Composable
fun HomeScreen(
    onOpenPlayer: (String) -> Unit,
    onOpenCategory: (String, String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {

    val uiState by viewModel.homeState.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val listState = rememberLazyListState()
    val pagingItems = viewModel.ringtones.collectAsLazyPagingItems()

    val context = LocalContext.current
    val currentPlayingId by viewModel.currentPlayingId.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val player = remember {
        ExoPlayer.Builder(context).build()
    }


    DisposableEffect(Unit) {
        onDispose {
            player.release()
        }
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
    LaunchedEffect(currentPlayingId, isPlaying) {
        val ringtone = pagingItems.itemSnapshotList.items
            .find { it.id == currentPlayingId }

        val url = ringtone?.audioPath ?: return@LaunchedEffect

        if (isPlaying) {

            player.setMediaItem(
                MediaItem.fromUri(url)
            )

            player.prepare()
            player.play()

        } else {

            player.pause()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
    ) {
        when (val state = uiState) {
            HomeState.Idle -> {}
            HomeState.Loading -> {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            is HomeState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    val displayMessage = when (val msg = state.message) {
                        is Int -> stringResource(id = msg)
                        is String -> msg
                        else -> msg.toString()
                    }
                    Text(
                        text = displayMessage,
                        color = Color.White
                    )
                }
            }

            is HomeState.Success -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {

                    item {
                        FeaturedBannerSection(
                            onOpenCategory = onOpenCategory
                        )
                    }

                    stickyHeader {
                        CategoryTabsSection(
                            categories = state.categories,
                            selectedCategoryId = state.selectedCategoryId,
                            onCategoryClick = {
                                viewModel.selectCategory(it)
                            }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    if (pagingItems.loadState.refresh is LoadState.Loading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    } else {
                        items(
                            count = pagingItems.itemCount,
                            key = { index ->
                                pagingItems[index]?.id ?: index
                            }
                        ) { index ->
                            val ringtone = pagingItems[index] ?: return@items
                            val isFavorite = ringtone.id in favoriteIds

                            RingtoneItemRow(
                                ringtone = ringtone,
                                onPlayClick = {
                                    viewModel.togglePlaying(
                                        ringtone.id
                                    )
                                },
                                isPlaying =
                                    currentPlayingId == ringtone.id
                                            && isPlaying,
                                onSetClick = {
                                    onOpenPlayer(ringtone.id)
                                },
                                onFavorite = {
                                    viewModel.toggleFavorite(
                                        ringtone)
                                },
                                isFavorite = isFavorite
                            )
                        }
                    }
                    if (pagingItems.loadState.append is LoadState.Loading) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FeaturedBannerSection(
    onOpenCategory: (String,String) -> Unit = {_,_ -> }
) {
    val playLabel = stringResource(R.string.play)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
            .clickable(
                onClickLabel = playLabel,
                role = Role.Button
            ) {
                onOpenCategory("9","Trending")
            }
    ) {
        Image(
            painter = painterResource(R.drawable.bg_home),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.62f)
                .padding(
                    start = 24.dp,
                    top = 20.dp,
                    bottom = 18.dp
                ),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = stringResource(R.string.top_ringtones),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = AppTypography.headlineMedium.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.W700,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFFFFFFF),
                                Color(0xFFD6BEFF)
                            )
                        )
                    )
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stringResource(R.string.home_description),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = AppTypography.labelLarge.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.W600,
                        color = Color(0xFFD6BEFF)
                    )
                )
            }

            Surface(
                modifier = Modifier.height(44.dp),
                color = BackgroundSecondary,
                shape = RoundedCornerShape(100.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_home_play),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = playLabel,
                        style = AppTypography.labelLarge.copy(
                            color = ContentOnBrand,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.W600
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryTabsSection(
    categories: List<Category>,
    selectedCategoryId: Int?,
    onCategoryClick: (Int?) -> Unit
) {

    LazyRow(
        modifier = Modifier.background(Color.Black),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        items(categories) { category ->

            val isSelected = category.id == selectedCategoryId

            Surface(
                shape = RoundedCornerShape(50),
                color = if (isSelected) {
                    BackgroundBrand
                } else {
                    Accent
                },
                onClick = {
                    onCategoryClick(category.id)
                }
            ) {

                Text(
                    text = category.name,
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    ),
                    style = AppTypography.labelMedium.copy(
                        color = if (isSelected) {
                            ContentOnBrand
                        } else {
                            ContentSubtlest
                        }
                    )
                )
            }
        }
    }
}
@Preview
@Composable
fun FeaturedBannerSectionPreview() {
    FeaturedBannerSection()
}
