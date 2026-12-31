/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.android.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.systemBars
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metrolist.android.LocalMiniPlayerBottomInset
import com.metrolist.android.ui.component.FloatingActionClearance
import com.metrolist.android.LocalStartupPresentation
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.ui.component.AdaptiveModalBottomSheet
import com.metrolist.android.ui.component.tabContentTopPadding
import com.metrolist.android.ui.components.ErrorBox
import com.metrolist.android.ui.components.handleItemClick
import com.metrolist.android.ui.utils.playSong
import androidx.compose.foundation.layout.BoxWithConstraints
import com.metrolist.android.ui.moka.MokaHomeScreen
import com.metrolist.shared.utils.Logger
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.ui.screens.HomeShelfHeaderAction
import com.metrolist.shared.ui.screens.HomeShelfStyle
import com.metrolist.android.ui.moka.MokaShelf
import com.metrolist.android.ui.moka.MokaShelfItem
import com.metrolist.android.ui.moka.MokaShelfStyle
import com.metrolist.android.ui.onda.OndaGreeting
import com.metrolist.android.ui.onda.OndaHeroCard
import com.metrolist.android.ui.onda.OndaSectionHeader
import com.metrolist.android.ui.onda.OndaTrackRow
import com.metrolist.android.ui.onda.formatOndaDuration
import com.metrolist.android.viewmodels.HomeViewModel
import com.metrolist.shared.auth.AuthManager
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.error_occurred
import com.metrolist.shared.generated.resources.home_load_failed
import com.metrolist.shared.generated.resources.home_offline_empty
import com.metrolist.shared.generated.resources.no_playable_items
import com.metrolist.shared.generated.resources.pin_to_speed_dial
import com.metrolist.shared.generated.resources.player_not_ready
import com.metrolist.shared.generated.resources.recognize_music
import com.metrolist.shared.generated.resources.refresh
import com.metrolist.shared.generated.resources.refreshing
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.try_again
import com.metrolist.shared.generated.resources.unpin_from_speed_dial
import com.metrolist.shared.model.BrowseItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.isAvailableOffline
import com.metrolist.shared.settings.LibraryFilterType
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.components.ChipShelf
import com.metrolist.shared.ui.components.HomeLoadingPlaceholder
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.components.RefreshIndicator
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.localizedYouTubeRequestError
import com.metrolist.shared.ui.navigation.LocalRootContentActive
import com.metrolist.shared.ui.screens.HomeContent
import com.metrolist.shared.ui.screens.HomeShelf
import com.metrolist.shared.ui.screens.homeContentText
import com.metrolist.shared.ui.tv.RequestTvFocus
import com.metrolist.shared.ui.tv.tvFocusHighlight
import com.metrolist.shared.ui.wrapped.WrappedHomeCard
import com.metrolist.shared.youtube.playback.PlaybackNetworkStateStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
fun HomeScreen(
    onNavigateToAlbum: (String) -> Unit = {},
    onNavigateToArtist: (String) -> Unit = {},
    onNavigateToPlaylist: (String, String?) -> Unit = { _, _ -> },
    onNavigateToPodcast: (String) -> Unit = {},
    onNavigateToRecognition: () -> Unit = {},
    onNavigateToWrapped: () -> Unit = {},
    onNavigateToBrowse: (String, String?, String) -> Unit = { _, _, _ -> },
    onNavigateToVideoBrowse: (String, String?, String) -> Unit = onNavigateToBrowse,
    onNavigateToHomeSection: (HomeShelf) -> Unit = {},
    onNavigateToLibrary: (LibraryFilterType?) -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToSearch: () -> Unit = {},
    onListenTogether: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    floatingActionsBottomInset: State<Dp>,
    scrollToTopEvents: Flow<Long> = emptyFlow(),
    viewModel: HomeViewModel = koinViewModel<HomeViewModel>(),
) {
    val playerNotReadyText = stringResource(Res.string.player_not_ready)
    val noPlayableItemsText = stringResource(Res.string.no_playable_items)
    val shuffleText = stringResource(Res.string.shuffle)

    val rootActive = LocalRootContentActive.current
    val context = LocalContext.current
    val uiState by viewModel.shared.uiState.collectAsStateWithLifecycle()
    val startupPresentation = LocalStartupPresentation.current
    SideEffect { startupPresentation?.homeCacheReady = !uiState.isRestoringCache }
    val playerConnection = LocalPlayerConnection.current
    val currentSong = playerConnection?.currentSong?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(null) }
    val isPlaying = playerConnection?.isPlaying?.collectAsStateWithLifecycle() ?: remember { mutableStateOf(false) }
    val database: MusicDatabase = koinInject()
    val scope = rememberCoroutineScope()
    val networkState by PlaybackNetworkStateStore.state.collectAsStateWithLifecycle()
    val cachedSongIds by remember(database) {
        database
            .dao()
            .cachedAudioIds()
            .map { it.toSet() }
            .distinctUntilChanged()
    }.collectAsStateWithLifecycle(initialValue = emptySet())
    val isOffline = !networkState.connected
    val isHomeItemEnabled: (YTItem) -> Boolean = { item ->
        !isOffline || item.isAvailableOffline(cachedSongIds)
    }

    val listState = rememberLazyListState()

    var lastScrollToTopEvent by rememberSaveable { mutableLongStateOf(-1L) }
    LaunchedEffect(scrollToTopEvents) {
        scrollToTopEvents.collect { event ->
            if (event != lastScrollToTopEvent) {
                lastScrollToTopEvent = event
                listState.animateScrollToItem(0)
            }
        }
    }

    var selectedMenuItem by remember { mutableStateOf<YTItem?>(null) }
    var showSpeedDialSurpriseMenu by remember { mutableStateOf(false) }
    val authManager = remember { AuthManager() }
    var isRefreshing by remember { mutableStateOf(false) }
    val showTopRefreshIndicator = isRefreshing || uiState.isRefreshing
    val isTv = LocalIsTv.current
    var showFloatingActions by remember { mutableStateOf(true) }
    val fabNestedScrollConnection =
        remember {
            object : NestedScrollConnection {
                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (source == NestedScrollSource.UserInput) {
                        when {
                            available.y < -1f -> showFloatingActions = false
                            available.y > 1f -> showFloatingActions = true
                        }
                    }
                    return Offset.Zero
                }
            }
        }

    val selectedChip = uiState.selectedChip

    val miniPlayerInset = LocalMiniPlayerBottomInset.current
    val enablePullToRefresh = !isTv
    val topPadding = tabContentTopPadding()
    // MOKA: Home draws no top app bar, so the 64dp that tabContentTopPadding reserves for one
    // is a dead band under the status bar. The MOKA screen needs the status bar and nothing more;
    // its own header carries the 12dp below it.
    val mokaTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    val initialTvFocusRequester = remember { FocusRequester() }
    RequestTvFocus(initialTvFocusRequester, enabled = rootActive && !showTopRefreshIndicator)

    fun shuffleHomeContent() {
        if (playerConnection == null) {
            Toast.makeText(context, playerNotReadyText, Toast.LENGTH_SHORT).show()
            return
        }
        val songs = uiState.loadedHomeSongs().filter(isHomeItemEnabled)
        if (songs.isEmpty()) {
            Toast.makeText(context, noPlayableItemsText, Toast.LENGTH_SHORT).show()
            return
        }
        playerConnection.shuffleQueue(
            songs,
            queueTitle = shuffleText,
        )
    }

    val homeContent: @Composable () -> Unit = {
        val sharedText = homeContentText()
        val onHomeItemClick: (YTItem) -> Unit = { item ->
            handleItemClick(
                item,
                onNavigateToAlbum,
                onNavigateToArtist,
                onNavigateToPlaylist,
                onNavigateToPodcast,
                playerConnection,
                scope,
                onNavigateToBrowse,
                startVideo = false,
            )
        }
        val showFallback =
            uiState.showLoadingPlaceholder ||
                (!isOffline && uiState.error != null) ||
                (isOffline && uiState.hasNoHomeContent())
        if (showFallback) {
            HomeContent(
                uiState = uiState,
                shelfCache = viewModel.shared.shelfCache,
                onLoadMore = viewModel.shared::loadMoreSections,
                text = sharedText,
                onVideoItemClick = { item ->
                    when (item) {
                        is SongItem -> playSong(item, playerConnection, scope)
                        is BrowseItem -> onNavigateToVideoBrowse(item.id, item.params, item.title)
                        else -> Unit
                    }
                },
                onItemClick = onHomeItemClick,
                onSpeedDialItemClick = { item ->
                    if (item is SongItem) {
                        playerConnection?.startRadio(item)
                    } else {
                        onHomeItemClick(item)
                    }
                },
                onItemLongClick = { selectedMenuItem = it },
                onShuffleSongs = { songs -> playerConnection?.shuffleQueue(songs, queueTitle = sharedText.shuffle) },
                onPlaySongs = { songs -> playerConnection?.playQueue(songs, queueTitle = sharedText.quickPicks) },
                onLibraryClick = onNavigateToLibrary,
                onLocalShelfClick = onNavigateToHomeSection,
                onArtistClick = { artistId -> onNavigateToArtist(artistId) },
                onPlayAlbum = { album ->
                    playerConnection?.playAlbum(album.id, album.title)
                },
                isItemEnabled = isHomeItemEnabled,
                onShowSurpriseMenu = { showSpeedDialSurpriseMenu = true },
                currentSongId = remember(currentSong) { derivedStateOf { currentSong.value?.id } },
                isPlaying = isPlaying,
                speedDialSurpriseAtEndOfFirstPage = true,
                listState = listState,
                contentPadding =
                    PaddingValues(
                        top = topPadding,
                        bottom = miniPlayerInset + 16.dp,
                    ),
                modifier =
                    Modifier
                        .fillMaxSize()
                        .onGloballyPositioned {
                            startupPresentation?.homeLaidOut = true
                        }.focusGroup()
                        .focusRestorer(),
                header = { horizontalShelves ->
                    if (isTv) {
                        item(key = "tv_refresh") {
                            Button(
                                onClick = {
                                    isRefreshing = true
                                    viewModel.shared.refresh { isRefreshing = false }
                                },
                                enabled = rootActive && !showTopRefreshIndicator,
                                modifier =
                                    Modifier
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                        .focusRequester(initialTvFocusRequester)
                                        .tvFocusHighlight(),
                                shapes = ButtonDefaults.shapes(),
                            ) {
                                Text(stringResource(if (showTopRefreshIndicator) Res.string.refreshing else Res.string.refresh))
                            }
                        }
                    }
                    when {
                        uiState.showLoadingPlaceholder -> {
                            item(key = "home_loading") {
                                HomeLoadingPlaceholder(horizontalShelves = horizontalShelves)
                            }
                        }

                        isOffline && uiState.hasNoHomeContent() -> {
                            item(key = "home_offline") {
                                Text(stringResource(Res.string.home_offline_empty), modifier = Modifier.padding(24.dp))
                            }
                        }

                        !isOffline && uiState.error != null -> {
                            item {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                ) {
                                    Text(stringResource(Res.string.error_occurred))
                                    ErrorBox(
                                        uiState.error?.localizedYouTubeRequestError(Res.string.home_load_failed)
                                            ?: stringResource(Res.string.home_load_failed),
                                    )
                                    TextButton(onClick = { viewModel.shared.refresh {} }, shapes = ButtonDefaults.shapes()) {
                                        Text(stringResource(Res.string.try_again))
                                    }
                                }
                            }
                        }

                        else -> {
                            item(key = "wrapped_card") {
                                WrappedHomeCard(
                                    onClick = onNavigateToWrapped,
                                    onDismissed = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() },
                                )
                            }
                        }
                    }
                },
            )
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                // MOKA: building the shelves is real work, so it runs when its inputs change and
                // not on every recomposition. The same goes for the id map and the shelf items,
                // which used to be rebuilt whenever the player emitted a new song or play state.
                val mokaShelves =
                    remember(uiState, sharedText, maxWidth) {
                        viewModel.shared.shelfCache.build(state = uiState, text = sharedText, pageWidth = maxWidth)
                    }
                val itemsById = remember(mokaShelves) { mokaShelves.flatMap { it.items }.associateBy { it.id } }
                val currentSongIdNow = currentSong.value?.id
                val isPlayingNow = isPlaying.value
                val mokaShelfItems =
                    remember(mokaShelves, currentSongIdNow, isPlayingNow) {
                        mokaShelves.mapNotNull { it.toMokaShelf(currentSongIdNow, isPlayingNow) }
                    }
                Logger.w("HomeShelves", "moka shelves=${mokaShelves.size} drawn=${mokaShelfItems.size}")
                // The feed is a LazyColumn now, so the lead is measured from the lazy layout: how
                // much content is left below the viewport, in pixels, estimated from the items on
                // screen. The item count at the last ask is the latch, so it can never ask twice for
                // the same state, it asks again as soon as a page has actually arrived, and it asks
                // when the feed is too short to scroll at all, which the old maxValue gate refused.
                var itemsAtLastAsk by remember { mutableStateOf(-1) }
                LaunchedEffect(listState) {
                    snapshotFlow {
                        val info = listState.layoutInfo
                        val last = info.visibleItemsInfo.lastOrNull()
                        if (last == null) {
                            Int.MAX_VALUE to info.totalItemsCount
                        } else {
                            val visible = info.visibleItemsInfo
                            val average = (visible.sumOf { it.size } / visible.size).coerceAtLeast(1)
                            val below = (info.totalItemsCount - last.index - 1).coerceAtLeast(0) * average
                            ((info.viewportEndOffset - (last.offset + last.size)).coerceAtLeast(0) + below) to
                                info.totalItemsCount
                        }
                    }.collect { (remaining, count) ->
                        if (remaining <= 2400 && count != itemsAtLastAsk) {
                            itemsAtLastAsk = count
                            viewModel.shared.loadMoreSections()
                        }
                    }
                }
                // What the list actually holds versus what is on screen, on every layout change.
                // This is the number that decides whether the feed is short or merely not drawn.
                LaunchedEffect(listState) {
                    // The app requests no frame rate anywhere, so the panel runs at whatever mode the
                    // system gave the window. Log that once, then beside every layout change, so the
                    // scroll burst carries both the frame budget and the rate it is being missed at.
                    val display =
                        runCatching {
                            (context.getSystemService(android.content.Context.WINDOW_SERVICE) as android.view.WindowManager)
                                .defaultDisplay
                        }.getOrNull()
                    val hz = display?.refreshRate ?: 0f
                    if (display != null) {
                        val modes =
                            display.supportedModes.joinToString(",") {
                                "${it.physicalWidth}x${it.physicalHeight}@${it.refreshRate}"
                            }
                        Logger.w(
                            "HomeShelves",
                            "display hz=$hz mode=${display.mode.refreshRate} budgetMs=${(1000.0 / hz)} modes=$modes",
                        )
                    }
                    val startedAt = System.currentTimeMillis()
                    snapshotFlow {
                        val info = listState.layoutInfo
                        Triple(
                            info.totalItemsCount,
                            info.visibleItemsInfo.firstOrNull()?.index ?: -1,
                            info.visibleItemsInfo.lastOrNull()?.index ?: -1,
                        )
                    }.collect { (total, first, last) ->
                        Logger.w(
                            "HomeShelves",
                            "list items=$total first=$first last=$last hz=$hz t=${System.currentTimeMillis() - startedAt}ms",
                        )
                    }
                }
                MokaHomeScreen(
                    shelves = mokaShelfItems,
                    listState = listState,
                    // The top inset and the space under the floating bar live in the list's own
                    // padding now, so they scroll away exactly as the container padding did.
                    contentPadding =
                        PaddingValues(
                            top = mokaTopPadding,
                            bottom = floatingActionsBottomInset.value + FloatingActionClearance + miniPlayerInset + 16.dp,
                        ),
                    onHistoryClick = onNavigateToHistory,
                    onSearchClick = onNavigateToSearch,
                    onListenTogetherClick = onListenTogether,
                    onAccountClick = onAccountClick,
                    onItemClick = { id ->
                        itemsById[id]?.let { item ->
                            if (isHomeItemEnabled(item)) onHomeItemClick(item)
                        }
                    },
                    onItemLongClick = { id -> itemsById[id]?.let { selectedMenuItem = it } },
                    onSeeAll = { key ->
                        val shelf = mokaShelves.firstOrNull { it.key == key }
                        if (shelf != null) {
                            when (shelf.headerAction) {
                                HomeShelfHeaderAction.SHUFFLE -> {
                                    val songs = shelf.items.filterIsInstance<SongItem>()
                                    if (songs.isNotEmpty()) playerConnection?.shuffleQueue(songs, queueTitle = shelf.title)
                                }
                                HomeShelfHeaderAction.PLAY_ALL -> {
                                    val songs = shelf.items.filterIsInstance<SongItem>()
                                    if (songs.isNotEmpty()) playerConnection?.playQueue(songs, queueTitle = shelf.title)
                                }
                                else -> onNavigateToHomeSection(shelf)
                            }
                        }
                    },
                )
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize().nestedScroll(fabNestedScrollConnection),
    ) {
        if (enablePullToRefresh) {
            val pullToRefreshState = rememberPullToRefreshState()
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = {
                    isRefreshing = true
                    viewModel.shared.refresh { isRefreshing = false }
                },
                state = pullToRefreshState,
                indicator = {
                    RefreshIndicator(
                        state = pullToRefreshState,
                        isRefreshing = isRefreshing,
                        modifier =
                            Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = topPadding),
                    )
                },
                modifier = Modifier.fillMaxSize(),
            ) {
                homeContent()
            }
        } else {
            homeContent()
        }

        // Status bar scrim: invisible on the first screen, fades in once the list has scrolled, so
        // text never collides with the clock and the icons. Opaque at the top edge, clear below.
        val hasScrolled by remember {
            derivedStateOf {
                listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 8
            }
        }
        val topScrimAlpha by animateFloatAsState(
            targetValue = if (hasScrolled) 1f else 0f,
            animationSpec = tween(durationMillis = 180),
            label = "topScrimAlpha",
        )
        if (topScrimAlpha > 0.01f) {
            val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            Box(
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(statusBarHeight + 24.dp)
                        .drawBehind {
                            drawRect(
                                brush =
                                    Brush.verticalGradient(
                                        0f to Color.Black.copy(alpha = topScrimAlpha),
                                        0.72f to Color.Black.copy(alpha = topScrimAlpha * 0.85f),
                                        1f to Color.Transparent,
                                    ),
                            )
                        },
            )
        }
    }

    HomeItemMenu(
        selectedItem = selectedMenuItem,
        onDismiss = { selectedMenuItem = null },
        onNavigateToAlbum = onNavigateToAlbum,
        onNavigateToArtist = onNavigateToArtist,
        onNavigateToPodcast = onNavigateToPodcast,
        onSongMetadataUpdated = viewModel.shared::updateSongMetadata,
        active = rootActive,
    )

    PopupVisibility(visible = rootActive && showSpeedDialSurpriseMenu) {
        HomeSpeedDialSurpriseMenu(
            isPinned = uiState.speedDialSurprisePinned,
            onDismiss = { showSpeedDialSurpriseMenu = false },
            onSetPinned = viewModel.shared::setSpeedDialSurprisePinned,
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun HomeSpeedDialSurpriseMenu(
    isPinned: Boolean,
    onDismiss: () -> Unit,
    onSetPinned: (Boolean) -> Unit,
) {
    AdaptiveModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(
                text = stringResource(Res.string.shuffle),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
            ListItem(
                leadingContent = {
                    Icon(
                        if (isPinned) MetrolistIcons.Outlined.KeepOff else MetrolistIcons.Filled.PushPin,
                        contentDescription = null,
                    )
                },
                modifier =
                    Modifier.clickable {
                        onSetPinned(!isPinned)
                        onDismiss()
                    },
            ) {
                Text(stringResource(if (isPinned) Res.string.unpin_from_speed_dial else Res.string.pin_to_speed_dial))
            }
        }
    }
}

private fun HomeShelf.toMokaShelf(
    currentSongId: String?,
    isPlaying: Boolean,
): MokaShelf? {
    val usable = items.filter { it.thumbnail != null }
    if (usable.isEmpty()) {
        Logger.w("HomeShelves", "moka dropped '$title': no items with a thumbnail")
        return null
    }
    val shelfStyle =
        when (style) {
            HomeShelfStyle.SPEED_DIAL, HomeShelfStyle.MOOD_AND_GENRES -> {
                Logger.w("HomeShelves", "moka dropped '$title': style $style is not drawn on Home")
                return null
            }
            HomeShelfStyle.SONG_LIST -> MokaShelfStyle.ROWS
            else -> MokaShelfStyle.COVERS
        }
    return MokaShelf(
        key = key,
        title = headerTitle ?: title,
        style = shelfStyle,
        actionLabel =
            when (headerAction) {
                HomeShelfHeaderAction.SHUFFLE -> "Shuffle"
                HomeShelfHeaderAction.PLAY_ALL -> "Play all"
                else -> "See All"
            },
        items =
            usable.take(12).map { item ->
                MokaShelfItem(
                    id = item.id,
                    title = item.title,
                    subtitle =
                        when (item) {
                            is SongItem -> item.artists.joinToString(", ") { it.name }
                            is AlbumItem -> item.artists.joinToString(", ") { it.name }
                            is PlaylistItem -> listOfNotNull(item.author, item.songCount).joinToString(" \u00b7 ")
                            else -> ""
                        },
                    artwork = item.thumbnail,
                    isPlaying = isPlaying && item.id == currentSongId,
                )
            },
    )
}









