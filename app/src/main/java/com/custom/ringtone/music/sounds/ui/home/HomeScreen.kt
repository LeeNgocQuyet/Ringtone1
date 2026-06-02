package com.custom.ringtone.music.sounds.ui.home

import com.custom.ringtone.music.sounds.ui.theme.*

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshotFlow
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
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.custom.ringtone.music.sounds.R
import com.custom.ringtone.music.sounds.components.RingtoneItemRow
import com.custom.ringtone.music.sounds.domain.Category
import com.custom.ringtone.music.sounds.domain.Ringtone
import com.custom.ringtone.music.sounds.ui.theme.AppTypography
import com.custom.ringtone.music.sounds.util.NetworkMonitor
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    onOpenPlayer: (String) -> Unit,
    onOpenCategory: (String, String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.homeState.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val currentPlayingId by viewModel.currentPlayingId.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val playingAudioUrl by viewModel.playingAudioUrl.collectAsState()

    val context = LocalContext.current
    val player = remember { ExoPlayer.Builder(context).build() }
    val networkMonitor = remember {
        NetworkMonitor(context.applicationContext)
    }
    val isOnline by networkMonitor.isOnline.collectAsState(initial = false)
    LaunchedEffect(isOnline) {
        if (isOnline && uiState is HomeState.Error) {
            viewModel.reloadInternet()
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Black)
    ) {
        when (val state = uiState) {
            HomeState.Idle -> {}
            HomeState.Loading -> {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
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
                    Text(text = displayMessage, color = Color.White)
                }
            }

            is HomeState.Success -> {
                val categories = state.categories
                val selectedIndex = categories.indexOfFirst { it.id == state.selectedCategoryId }
                    .coerceAtLeast(0)
                val pagerState = rememberPagerState(
                    initialPage = selectedIndex,
                    pageCount = { categories.size }
                )
                val scope = rememberCoroutineScope()
                LaunchedEffect(state.selectedCategoryId){
                    viewModel.stopPlayback()
                }
                LaunchedEffect(state.selectedCategoryId) {
                    val index = categories.indexOfFirst { it.id == state.selectedCategoryId }
                    if (index >= 0 && index != pagerState.currentPage) {
                        pagerState.animateScrollToPage(index)
                    }
                }

                LaunchedEffect(pagerState) {
                    snapshotFlow { pagerState.settledPage }
                        .distinctUntilChanged()
                        .collect { page ->
                            categories.getOrNull(page)?.id?.let { categoryId ->
                                if (categoryId != state.selectedCategoryId) {
                                    viewModel.selectCategory(categoryId)
                                }
                            }
                        }
                }

                FeaturedBannerSection(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onOpenCategory = onOpenCategory
                )

                CategoryTabsSection(
                    categories = categories,
                    selectedCategoryId = state.selectedCategoryId,
                    onCategoryClick = { categoryId ->
                        viewModel.selectCategory(categoryId)
                        val index = categories.indexOfFirst { it.id == categoryId }
                        if (index >= 0) {
                            scope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        }
                    }
                )

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    beyondViewportPageCount = 1
                ) { page ->
                    val categoryId = categories[page].id
                    HomeCategoryPage(
                        categoryId = categoryId,
                        viewModel = viewModel,
                        favoriteIds = favoriteIds,
                        currentPlayingId = currentPlayingId,
                        isPlaying = isPlaying,
                        onOpenPlayer = onOpenPlayer
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeCategoryPage(
    categoryId: Int,
    viewModel: HomeViewModel,
    favoriteIds: Set<String>,
    currentPlayingId: String?,
    isPlaying: Boolean,
    onOpenPlayer: (String) -> Unit
) {
    val pagingItems = viewModel.ringtonesForCategory(categoryId).collectAsLazyPagingItems()
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(16.dp)) }

        homePagingSection(
            items = pagingItems,
            keyPrefix = "home-$categoryId",
            favoriteIds = favoriteIds,
            currentPlayingId = currentPlayingId,
            isPlaying = isPlaying,
            onPlayClick = viewModel::togglePlaying,
            onSetClick = onOpenPlayer,
            onFavorite = viewModel::toggleFavorite
        )
    }
}

private fun LazyListScope.homePagingSection(
    items: LazyPagingItems<Ringtone>,
    keyPrefix: String,
    favoriteIds: Set<String>,
    currentPlayingId: String?,
    isPlaying: Boolean,
    onPlayClick: (Ringtone) -> Unit,
    onSetClick: (String) -> Unit,
    onFavorite: (Ringtone) -> Unit,
) {
    when (val refresh = items.loadState.refresh) {
        is LoadState.Loading -> {
            item(key = "$keyPrefix-loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = BackgroundBrand)
                }
            }
        }

        is LoadState.Error -> {
            item(key = "$keyPrefix-error") {
                Text(
                    text = refresh.error.message ?: stringResource(R.string.unknown_error),
                    modifier = Modifier.padding(top = 24.dp),
                    style = AppTypography.bodyMedium.copy(color = ContentError)
                )
            }
        }

        is LoadState.NotLoading -> {
            items(
                count = items.itemCount,
                key = { index -> "$keyPrefix-${items[index]?.id ?: index}" }
            ) { index ->
                val ringtone = items[index] ?: return@items
                RingtoneItemRow(
                    ringtone = ringtone,
                    onPlayClick = { onPlayClick(ringtone) },
                    isPlaying = isPlaying && currentPlayingId == ringtone.id,
                    onSetClick = { onSetClick(ringtone.id) },
                    onFavorite = { onFavorite(ringtone) },
                    isFavorite = ringtone.id in favoriteIds
                )
            }

            if (items.loadState.append is LoadState.Loading) {
                item(key = "$keyPrefix-append") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            color = BackgroundBrand
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FeaturedBannerSection(
    modifier: Modifier = Modifier,
    onOpenCategory: (String, String) -> Unit = { _, _ -> }
) {
    val playLabel = stringResource(R.string.play)
    val topRingtonesLabel = stringResource(R.string.top_ringtones)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(168.dp)
            .clickable(
                onClickLabel = playLabel,
                role = Role.Button
            ) {
                onOpenCategory("", topRingtonesLabel)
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
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            val isSelected = category.id == selectedCategoryId

            Surface(
                shape = RoundedCornerShape(50),
                color = if (isSelected) BackgroundBrand else Accent,
                onClick = { onCategoryClick(category.id) }
            ) {
                Text(
                    text = category.name,
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    ),
                    style = AppTypography.labelMedium.copy(
                        color = if (isSelected) ContentOnBrand else ContentSubtlest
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
