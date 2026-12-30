package com.metrolist.android.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import dev.chrisbanes.haze.hazeSource
import com.metrolist.shared.ui.components.MokaGlassMotion
import com.metrolist.shared.ui.components.mokaGlass
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import com.metrolist.shared.ui.components.LocalMokaHaze
import com.metrolist.shared.ui.theme.MokaTokens
import com.metrolist.shared.ui.components.MokaGlassDiagnostics
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import com.metrolist.android.ui.component.AdaptiveModalBottomSheet
import com.metrolist.android.ui.onda.Onda
import com.metrolist.android.ui.onda.OndaMenuTile
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.filter_library
import com.metrolist.shared.generated.resources.home
import com.metrolist.shared.generated.resources.listen_together
import com.metrolist.shared.generated.resources.menu_history
import com.metrolist.shared.generated.resources.mysterious_fourth_tab
import com.metrolist.shared.generated.resources.search
import com.metrolist.shared.generated.resources.settings
import com.metrolist.shared.generated.resources.statistics
import com.metrolist.shared.ui.LocalIsTv
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.navigation.AdaptiveLayout
import com.metrolist.shared.ui.navigation.LocalUseDesktopUi
import com.metrolist.shared.ui.navigation.NavigationState
import com.metrolist.shared.ui.navigation.Navigator
import com.metrolist.shared.ui.navigation.Screen
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.material3.IconButton
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.ui.components.images.AsyncImage

val Screen.labelRes: StringResource?
    get() =
        when (this) {
            Screen.Home -> Res.string.home
            Screen.Library -> Res.string.filter_library
            Screen.Search -> Res.string.search
            Screen.EasterEgg -> Res.string.mysterious_fourth_tab
            Screen.Settings -> Res.string.settings
            Screen.History -> Res.string.menu_history
            Screen.Statistics -> Res.string.statistics
            Screen.ListenTogether -> Res.string.listen_together
            else -> null
        }

val Screen.icon: ImageVector?
    get() =
        when (this) {
            Screen.Home -> MetrolistIcons.Outlined.Home
            Screen.Library -> MetrolistIcons.Outlined.LibraryMusic
            Screen.Search -> MetrolistIcons.Outlined.Search
            Screen.Settings -> MetrolistIcons.Outlined.Settings
            Screen.History -> MetrolistIcons.Outlined.History
            Screen.Statistics -> MetrolistIcons.Outlined.SsidChart
            Screen.ListenTogether -> MetrolistIcons.Outlined.Group
            Screen.Downloads -> MetrolistIcons.Outlined.Download
            else -> null
        }

val Screen.iconFilled: ImageVector?
    get() =
        when (this) {
            Screen.Home -> MetrolistIcons.Filled.Home
            Screen.Library -> MetrolistIcons.Filled.LibraryMusic
            Screen.Search -> MetrolistIcons.Filled.Search
            Screen.EasterEgg -> MetrolistIcons.Filled.QuestionMark
            Screen.Settings -> MetrolistIcons.Filled.Settings
            Screen.History -> MetrolistIcons.Filled.History
            Screen.Statistics -> MetrolistIcons.Filled.SsidChart
            Screen.ListenTogether -> MetrolistIcons.Outlined.Group
            else -> null
        }

/** The four MOKA tabs, in the order the design shows them. Downloads is not one of them: it is
 * a section inside Library, and the long press on Library opens the rest of the app. */
internal enum class OndaTab(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
) {
    Home("Home", MetrolistIcons.Outlined.Home, MetrolistIcons.Filled.Home),
    Explore("Explore", MetrolistIcons.Outlined.GridView, MetrolistIcons.Filled.GridView),
    Library("Library", MetrolistIcons.Outlined.LibraryMusic, MetrolistIcons.Filled.LibraryMusic),
    Search("Search", MetrolistIcons.Outlined.Search, MetrolistIcons.Filled.Search),
}

private fun ondaTabFor(route: Screen?): OndaTab? =
    when (route) {
        Screen.Home -> OndaTab.Home
        Screen.Search -> OndaTab.Search
        Screen.Library -> OndaTab.Library
        // Only the Explore tab highlights Explore; a browse page opened from anywhere else is a
        // detail screen and must not claim the tab.
        Screen.Explore -> OndaTab.Explore
        else -> null
    }

/** Tall enough to cover the pill, the 8dp gap, the bar and the gesture area in one fade. */
private val ScrimHeight = 190.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetrolistNavigationScaffold(
    navigator: Navigator,
    navigationState: NavigationState,
    adaptiveLayout: AdaptiveLayout,
    navigationSuiteType: NavigationSuiteType,
    navigationVisible: Boolean,
    navigationCollapsed: Boolean = false,
    onNavigationCollapsedChange: (Boolean) -> Unit = {},
    onMiniPlayerClick: () -> Unit = {},
    containerColor: Color,
    onSearchLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    floatingNavigation: Boolean = false,
    onFloatingNavigationOccupiedHeightChanged: (Dp) -> Unit = {},
    selectedItemFocusRequester: androidx.compose.ui.focus.FocusRequester = androidx.compose.ui.focus.FocusRequester.Default,
    bottomExitFocusRequester: androidx.compose.ui.focus.FocusRequester = androidx.compose.ui.focus.FocusRequester.Default,
    contentFocusRequester: androidx.compose.ui.focus.FocusRequester = androidx.compose.ui.focus.FocusRequester.Default,
    onScrollToTop: (Screen) -> Unit = {},
    content: @Composable () -> Unit,
) {
    val isTv = LocalIsTv.current
    val useDesktopUi = LocalUseDesktopUi.current
    var showMenu by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    // A plain holder, not Compose state. This is written on every scroll delta, and a state write
    // here would recompose the scaffold, the bar and the page chrome on every frame of a scroll.
    val scrollAccum = remember { FloatArray(1) }
    // While a scroll is in flight the glass stops recomputing its blur; this is the flag it reads.
    // Only the two edges of a gesture touch Compose state, never the deltas themselves.
    var scrollInFlight by remember { mutableStateOf(false) }
    LaunchedEffect(scrollInFlight) {
        MokaGlassMotion.scrolling = scrollInFlight
        if (scrollInFlight) {
            kotlinx.coroutines.delay(180)
            scrollInFlight = false
        }
    }
    // Vertical deltas only: a horizontal carousel or a seekbar drag moves no y here, so neither can
    // collapse the bar. 24dp down collapses, 16dp up expands, and the accumulator resets whenever
    // the direction flips, which is the hysteresis that keeps it from flickering.
    val collapseConnection =
        remember(navigationCollapsed) {
            object : NestedScrollConnection {
                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    val dy = consumed.y
                    if (dy == 0f) return Offset.Zero
                    if (!scrollInFlight) scrollInFlight = true
                    // Negative y is the content moving up under the finger, which is the reader
                    // going down the list: that shrinks the bar. Positive y is going back up, and
                    // that brings it back.
                    val scrollingDown = dy < 0f
                    if ((scrollingDown && scrollAccum[0] > 0f) || (!scrollingDown && scrollAccum[0] < 0f)) {
                        scrollAccum[0] = 0f
                    }
                    scrollAccum[0] += dy
                    val threshold = with(density) { (if (scrollingDown) 24.dp else 16.dp).toPx() }
                    if (scrollingDown && !navigationCollapsed && -scrollAccum[0] > threshold) {
                        scrollAccum[0] = 0f
                        onNavigationCollapsedChange(true)
                    } else if (!scrollingDown && navigationCollapsed && scrollAccum[0] > threshold) {
                        scrollAccum[0] = 0f
                        onNavigationCollapsedChange(false)
                    }
                    return Offset.Zero
                }
            }
        }

    val selected =
        ondaTabFor(navigationState.currentRoute)
            ?: ondaTabFor(navigationState.topLevelRoute)

    val bar: @Composable (Modifier) -> Unit = { barModifier ->
        OndaBottomBar(
            selected = selected,
            onSelect = { tab ->
                when (tab) {
                    OndaTab.Home -> navigator.navigate(Screen.Home)
                    OndaTab.Explore -> navigator.navigate(Screen.Explore)
                    OndaTab.Library -> navigator.navigate(Screen.Library)
                    OndaTab.Search -> navigator.navigate(Screen.Search)
                }
            },
            onLongPressLibrary = { showMenu = true },
            modifier = barModifier,
            floating = floatingNavigation,
            onOccupiedHeightChanged = onFloatingNavigationOccupiedHeightChanged,
            collapsed = navigationCollapsed,
            onSearchClick = { navigator.navigate(Screen.Search) },
            onExpandRequest = { onNavigationCollapsedChange(false) },
            onMiniPlayerClick = onMiniPlayerClick,
        )
    }
    val showBar = !useDesktopUi && !isTv && navigationVisible
    if (floatingNavigation) {
        // Floating: the page runs to the bottom edge and scrolls under the capsule, so the bar is
        // drawn over the content rather than taking a slot beneath it.
        // The page colour is a token, not a literal: this container is the background of
        // every tab screen, so a hardcoded black here kept Home, Library and Search on Pure Black
        // while Discover followed the theme.
        Box(modifier.fillMaxSize().background(MokaTokens.colors.background)) {
            // The page is the blur source, and the bar and the pill are its siblings: Haze can only
            // sample content that is not inside the node it is applied to.
            val haze = LocalMokaHaze.current
            var loggedSource by remember { mutableStateOf(false) }
            // hazeSource comes before the background: the capture has to contain the page's own
            // black, otherwise the gaps between items capture nothing and the blur leaves holes
            // that the sharp content behind shows straight through.
            Box(
                Modifier
                    .fillMaxSize()
                    .nestedScroll(collapseConnection)
                    .then(if (haze != null) Modifier.hazeSource(haze) else Modifier)
                    .background(MokaTokens.colors.background)
                    .onSizeChanged { size ->
                        MokaGlassDiagnostics.sourceSize = "${size.width}x${size.height}"
                        if (!loggedSource && size.width > 0 && size.height > 0) {
                            loggedSource = true
                            println("MokaGlass source=${size.width}x${size.height} state=${haze != null}")
                        }
                    },
            ) {
                content()
            }
            // One ramp from clear to the page colour across the pill, the gap and the bar. In Light
            // there is no scrim at all: the glass tint is the floor that keeps the text readable, so
            // the content stays visible through the bars as he asked.
            if (!MokaTokens.colors.light) Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(ScrimHeight)
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.35f to MokaTokens.colors.background.copy(alpha = 0.30f),
                            0.60f to MokaTokens.colors.background.copy(alpha = 0.62f),
                            0.85f to MokaTokens.colors.background.copy(alpha = 0.86f),
                            1f to MokaTokens.colors.background.copy(alpha = 0.92f),
                        ),
                    ),
            )
            // Status bar scrim: the top of the page scrolls under the clock and the icons, so it
            // always gets a scrim, fading to the page colour. Light keeps this one (content must
            // not collide with the status bar) and drops only the bottom one.
            val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(statusTop + 24.dp)
                    .background(
                        Brush.verticalGradient(
                            0f to MokaTokens.colors.background.copy(alpha = 0.92f),
                            0.55f to MokaTokens.colors.background.copy(alpha = 0.55f),
                            1f to Color.Transparent,
                        ),
                    ),
            )
            if (showBar) bar(Modifier.align(Alignment.BottomCenter))
        }
    } else {
        Column(modifier.fillMaxSize().background(Onda.Background)) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                content()
            }
            if (showBar) bar(Modifier)
        }
    }

    if (showMenu) {
        OndaMenuSheet(
            onDismiss = { showMenu = false },
            onNavigate = { screen ->
                showMenu = false
                navigator.navigate(screen)
            },
        )
    }
}

/** The capsule's floor height and the padding inside it; the bar grows past them with the font. */
internal val OndaBottomBarCapsuleHeight = 45.dp
private val OndaBottomBarInnerPadding = 8.dp

// No air above the capsule: the gap to the pill is the inset chain's 8dp and nothing else. The 6dp
// that used to sit here was one of the two reasons the measured gap was 17.3dp.
private val OndaBottomBarTopPadding = 0.dp
private val OndaBottomBarBottomPadding = 16.dp

/** Everything the bar occupies above the system navigation inset, for content padding. */
internal val OndaBottomBarOccupiedHeight =
    OndaBottomBarTopPadding + OndaBottomBarCapsuleHeight + OndaBottomBarInnerPadding * 2 + OndaBottomBarBottomPadding

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun OndaBottomBar(
    selected: OndaTab?,
    onSelect: (OndaTab) -> Unit,
    onLongPressLibrary: () -> Unit = {},
    modifier: Modifier = Modifier,
    floating: Boolean = false,
    onOccupiedHeightChanged: (Dp) -> Unit = {},
    collapsed: Boolean = false,
    onSearchClick: () -> Unit = {},
    onExpandRequest: () -> Unit = {},
    onMiniPlayerClick: () -> Unit = {},
) {
    // One animated transition between the two shapes, not a swap: AnimatedContent cross-fades the
    // two rows on the same spring and SizeTransform animates the bar's own height between them, so
    // nothing cuts and the row is not re-measured by a branch mid-transition.
    // The scaffold hands this bar a modifier that carries its alignment. That modifier has to stay on
    // the outermost node: inside AnimatedContent it was applied to the branch content, which left the
    // whole bar top-aligned over the page. The Box holds the position, the animation happens inside.
    Box(modifier = modifier.fillMaxWidth()) {
    AnimatedContent(
        targetState = collapsed,
        transitionSpec = {
            val mokaSpring = spring<Float>(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)
            (fadeIn(mokaSpring) togetherWith fadeOut(mokaSpring))
                .using(
                    SizeTransform(clip = false) { _, _ ->
                        spring(dampingRatio = 0.9f, stiffness = Spring.StiffnessMediumLow)
                    },
                )
        },
        label = "mokaBarState",
    ) { isCollapsed ->
        if (isCollapsed) {
        // Minimized: the selected tab becomes a circle, the mini player sits inline beside it, and
        // Search stays reachable on the opposite side. Same player, same connection, one extra
        // surface reading it.
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                    .padding(horizontal = 12.dp)
                    .padding(top = OndaBottomBarTopPadding, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val current = selected ?: OndaTab.Home
            Box(
                modifier =
                    Modifier
                        .size(56.dp)
                        .mokaGlass(CircleShape)
                        .clickable(onClick = onExpandRequest)
                        // Long press, then drag sideways, steps to the next or previous tab. It only
                        // writes the same selection the bar already writes, so nothing else moves.
                        .pointerInput(selected) {
                            var travelled = 0f
                            detectDragGesturesAfterLongPress(
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    travelled += dragAmount.x
                                },
                                onDragEnd = {
                                    val step = 48.dp.toPx()
                                    val tabsNow = OndaTab.entries
                                    val index = tabsNow.indexOf(current)
                                    if (travelled < -step && index in 0 until tabsNow.lastIndex) {
                                        onSelect(tabsNow[index + 1])
                                    } else if (travelled > step && index > 0) {
                                        onSelect(tabsNow[index - 1])
                                    }
                                    travelled = 0f
                                },
                                onDragCancel = { travelled = 0f },
                            )
                        },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = current.selectedIcon,
                    contentDescription = current.label,
                    tint = MokaTokens.colors.accent,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(8.dp))
            CollapsedMiniPlayer(onExpand = onMiniPlayerClick, modifier = Modifier.weight(1f).height(56.dp))
            Spacer(Modifier.width(8.dp))
            Box(
                modifier =
                    Modifier
                        .size(56.dp)
                        .mokaGlass(CircleShape)
                        .clickable(onClick = onSearchClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = MetrolistIcons.Outlined.Search,
                    contentDescription = "Search",
                    tint = MokaTokens.colors.accent,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        } else {
    // Floating: 16dp of air at each side so the page shows beside the capsule, 10dp under it, and
    // the strip itself paints nothing, so the page also shows under it.
    val horizontalAir = if (floating) 16.dp else 12.dp
    val bottomAir = if (floating) 10.dp else OndaBottomBarBottomPadding
    val systemBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // The capsule grows with the system font, so its real height is measured rather than assumed.
    // The old formula used the 45dp floor plus 16dp of inner padding, which over-reserved ~3.5dp and
    // pushed the pill that much further up: the other half of the 17.3dp.
    var capsuleHeightPx by remember { mutableStateOf(0) }
    val measuredCapsule = with(LocalDensity.current) { capsuleHeightPx.toDp() }
    LaunchedEffect(floating, systemBottom, measuredCapsule) {
        if (floating) {
            onOccupiedHeightChanged(OndaBottomBarTopPadding + measuredCapsule + bottomAir + systemBottom)
        }
    }
    // The gap is the one number that settles the spacing question, so it goes to the log, not the UI.
    // Density is read here, in composition: LocalDensity.current inside the effect is a composable call.
    val densityNow = LocalDensity.current.density
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1500)
        val pill = MokaGlassDiagnostics.pillBounds
        val bar = MokaGlassDiagnostics.barBounds
        if (!pill.isEmpty && !bar.isEmpty) {
            val density = densityNow
            val gapDp = (bar.top - pill.bottom) / density
            println("MokaGlass gap=%.1fdp pillBottom=%d barTop=%d density=%.3f".format(gapDp, pill.bottom.toInt(), bar.top.toInt(), density))
        }
    }
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .then(if (floating) Modifier else Modifier.background(Onda.Background))
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                .padding(horizontal = horizontalAir)
                .padding(top = OndaBottomBarTopPadding, bottom = bottomAir),
    ) {
        // Dark glass capsule: the mini player's own treatment, one hairline, no bar line.
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    // Grows with the system font instead of clipping it; 45dp is the floor.
                    .heightIn(min = OndaBottomBarCapsuleHeight)
                    // The capsule is glass over the page, and reports its bounds for the overlay.
                    .mokaGlass(RoundedCornerShape(22.5.dp))
                    .onSizeChanged { capsuleHeightPx = it.height }
                    .onGloballyPositioned { MokaGlassDiagnostics.barBounds = it.boundsInRoot() }
                    .padding(vertical = OndaBottomBarInnerPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val lightBar = MokaTokens.colors.light
            val tabs = OndaTab.entries
            val selectedIndex = tabs.indexOf(selected)
            val density = LocalDensity.current
            var barWidthPx by remember { mutableStateOf(0) }
            var barHeightPx by remember { mutableStateOf(0) }
            val slotPx = if (barWidthPx > 0) barWidthPx / tabs.size else 0
            val edgePx = with(density) { 3.dp.roundToPx() }
            // Light only: one translucent capsule behind the tabs, and it travels to the selected
            // tab on a spring instead of appearing there. Its geometry comes from the bar's own
            // measured width, so it stays right at any font scale. Pure Black and Dark keep the
            // plain white/55% treatment they were approved with.
            val pillOffsetPx by animateIntAsState(
                targetValue = (if (selectedIndex >= 0) selectedIndex else 0) * slotPx,
                animationSpec = spring(dampingRatio = 0.88f, stiffness = Spring.StiffnessMediumLow),
                label = "mokaPillOffset",
            )
            Box(modifier = Modifier.fillMaxWidth().onSizeChanged { barWidthPx = it.width }) {
                if (lightBar && selectedIndex >= 0 && slotPx > edgePx * 2 && barHeightPx > edgePx * 2) {
                    Box(
                        modifier =
                            Modifier
                                .offset { IntOffset(pillOffsetPx + edgePx, edgePx) }
                                .size(
                                    width = with(density) { (slotPx - edgePx * 2).toDp() },
                                    height = with(density) { (barHeightPx - edgePx * 2).toDp() },
                                )
                                .clip(CircleShape)
                                .background(MokaTokens.colors.text.copy(alpha = 0.07f)),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().onSizeChanged { barHeightPx = it.height },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tabs.forEach { tab ->
                        val isSelected = tab == selected
                        val tint =
                            when {
                                !isSelected -> MokaTokens.colors.text.copy(alpha = 0.55f)
                                lightBar -> MokaTokens.colors.accent
                                else -> MokaTokens.colors.text
                            }
                        Column(
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .combinedClickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        // No ripple: it reads as a shadow flashing across the capsule
                                        // the moment a tab is tapped. The capsule is the feedback.
                                        indication = null,
                                        onClick = { onSelect(tab) },
                                        onLongClick = if (tab == OndaTab.Library) onLongPressLibrary else null,
                                    ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            if (lightBar && isSelected) {
                                // Selected: the label sits inside the capsule with the icon, both in
                                // the accent colour.
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = tab.selectedIcon,
                                        contentDescription = tab.label,
                                        tint = tint,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = tab.label,
                                        color = tint,
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.icon,
                                    contentDescription = tab.label,
                                    tint = tint,
                                    modifier = Modifier.size(19.dp),
                                )
                                Spacer(Modifier.height(2.5.dp))
                                Text(
                                    text = tab.label,
                                    color = tint,
                                    fontSize = 10.sp,
                                    lineHeight = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    letterSpacing = 0.2.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
        }
    }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OndaMenuSheet(
    onDismiss: () -> Unit,
    onNavigate: (Screen) -> Unit,
) {
    AdaptiveModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Menu",
                    color = Onda.Text,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.6).sp,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "Close",
                    color = Onda.Muted,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable(onClick = onDismiss),
                )
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OndaMenuTile(
                    icon = MetrolistIcons.Outlined.GridView,
                    label = "Browse",
                    onClick = { onNavigate(Screen.Explore) },
                    modifier = Modifier.weight(1f),
                )
                OndaMenuTile(
                    icon = MetrolistIcons.Outlined.History,
                    label = "Recently played",
                    onClick = { onNavigate(Screen.History) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OndaMenuTile(
                    icon = MetrolistIcons.Outlined.FavoriteBorder,
                    label = "Favorites",
                    onClick = { onNavigate(Screen.Library) },
                    modifier = Modifier.weight(1f),
                )
                OndaMenuTile(
                    icon = MetrolistIcons.Outlined.Download,
                    label = "Downloads",
                    onClick = { onNavigate(Screen.Downloads) },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OndaMenuTile(
                    icon = MetrolistIcons.Outlined.SsidChart,
                    label = "Listening stats",
                    onClick = { onNavigate(Screen.Statistics) },
                    modifier = Modifier.weight(1f),
                )
                OndaMenuTile(
                    icon = MetrolistIcons.Outlined.Settings,
                    label = "Settings",
                    onClick = { onNavigate(Screen.Settings) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * The mini player as it appears while the bar is minimized: artwork, title, artist and one control.
 * It reads the same LocalPlayerConnection the sheet uses and never constructs anything, so there is
 * still exactly one player and one queue behind both surfaces.
 */
@Composable
private fun CollapsedMiniPlayer(onExpand: () -> Unit, modifier: Modifier = Modifier) {
    val connection = LocalPlayerConnection.current
    val song by connection?.currentSong?.collectAsState() ?: remember { mutableStateOf<SongItem?>(null) }
    val isPlaying by connection?.isPlaying?.collectAsState() ?: remember { mutableStateOf(false) }
    Row(
        modifier =
            modifier
                .mokaGlass(RoundedCornerShape(28.dp))
                // The surface has to take the tap itself: without this the bar paints over the
                // page but the touch falls through to whatever is underneath.
                .clickable(onClick = onExpand)
                .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val current = song
        if (current == null) {
            Spacer(Modifier.weight(1f))
        } else {
            AsyncImage(
                url = current.thumbnail,
                contentDescription = null,
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = current.title,
                    color = MokaTokens.colors.text,
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = current.artists.firstOrNull()?.name.orEmpty(),
                    color = MokaTokens.colors.textMuted,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = { connection?.togglePlayPause() }, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = if (isPlaying) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = MokaTokens.colors.accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(onClick = { connection?.skipToNext() }, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = MetrolistIcons.Rounded.SkipNext,
                    contentDescription = "Next",
                    tint = MokaTokens.colors.accent,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}
