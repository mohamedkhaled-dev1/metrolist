#!/usr/bin/env python3
"""Applies the Onda chrome patch to files that are too large to edit comfortably in the GitHub web editor.

Runs in the build and render workflows before Gradle. Idempotent: every patched file carries an
ONDA_CHROME_PATCH marker or the change is already present, so a second run is a no-op.
"""
import os
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
APP = ROOT / "androidApp/src/main/kotlin/com/metrolist/android/ui/MetrolistApp.kt"
PLAYER = ROOT / "shared/src/commonMain/kotlin/com/metrolist/shared/ui/player/PlayerScreen.kt"
GRADLE = ROOT / "androidApp/build.gradle.kts"

MARK = "ONDA_CHROME_PATCH"

OLD = '''    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleLargeEmphasized,
        )
        if (showWarning) {'''

NEW = '''    Row(verticalAlignment = Alignment.CenterVertically) {
        // ONDA_CHROME_PATCH: the Onda wordmark, a three-bar mark then the name.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(end = 10.dp),
        ) {
            listOf(15.dp, 10.dp, 19.dp).forEach { barHeight ->
                Box(
                    Modifier
                        .size(width = 3.dp, height = barHeight)
                        .clip(CircleShape)
                        .background(com.metrolist.android.ui.onda.Onda.Accent),
                )
            }
        }
        Text(
            text = "MOKA",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleLargeEmphasized,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.4).sp,
        )
        if (showWarning) {'''

UPDATE_OLD = """        val hasPendingUpdate =
            when (val state = appUpdateState) {"""

UPDATE_NEW = """        // ONDA_CHROME_PATCH: the debug build never advertises or installs an update.
        val hasPendingUpdate: Boolean =
            false && when (val state = appUpdateState) {"""

PLAYER_OLD = "    val playerType = Settings.shared.playerType"
PLAYER_NEW = """    // ONDA_CHROME_PATCH: the Onda transport is the one the player renders.
    val playerType = PlayerType.VINTAGE"""

PLAYER_BG_OLD = "    val playerBackground = Settings.shared.playerBackgroundStyle"
PLAYER_BG_NEW = """    // ONDA_CHROME_PATCH: blurred, darkened artwork backdrop, as the reference shows.
    val playerBackground = PlayerBackgroundStyle.BLURRED_ARTWORK"""

TITLE_OLD = """                                                contentAlignment = Alignment.CenterStart,
                                                label = "titleAnimation","""
TITLE_NEW = """                                                contentAlignment = Alignment.Center,
                                                label = "titleAnimation","""

TITLE_COL_OLD = """                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {"""
TITLE_COL_NEW = """                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {"""

GRADLE_ANCHOR = "    testImplementation(libs.kotlinx.coroutines.test)"
GRADLE_LINES = [
    '    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.26.0")',
    '    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.26.0")',
    '    testImplementation("androidx.compose.ui:ui-test-junit4:1.14.0-alpha02")',
    '    testImplementation("androidx.compose.ui:ui-test-manifest:1.14.0-alpha02")',
    '    debugImplementation("androidx.compose.ui:ui-test-manifest:1.14.0-alpha02")',
]


def apply_pairs(src, pairs):
    changed = False
    for old, new, label in pairs:
        if old in src:
            src = src.replace(old, new, 1)
            changed = True
            print("patched: " + label)
        else:
            print("already applied or anchor missing: " + label)
    return src, changed


def patch_app():
    if not APP.exists():
        print("MetrolistApp.kt missing")
        return
    src = APP.read_text()
    src, changed = apply_pairs(
        src,
        [
            (OLD, NEW, "top bar wordmark"),
            (UPDATE_OLD, UPDATE_NEW, "update badge off"),
        ],
    )
    if changed:
        APP.write_text(src)


def patch_player():
    # Retired 26 Dec 2026: the player is authored in the repository now. This patch used to
    # strip and re-insert the Onda surface block on every build, which silently reverted hand
    # edits to PlayerScreen.kt (builds 80 and 81 both did). Nothing calls it any more.
    return
    if not PLAYER.exists():
        print("PlayerScreen.kt missing")
        return
    src = PLAYER.read_text()
    # Strip every previously inserted copy of the swap, line by line, so it lands exactly
    # once no matter which variant an earlier run committed back to the branch.
    marker_text = "// ONDA_CHROME_PATCH: the visible player is the Onda surface."
    lines = src.split("\n")
    kept = []
    index = 0
    stripped = 0
    while index < len(lines):
        if marker_text in lines[index]:
            cursor = index
            while (
                cursor < len(lines)
                and cursor < index + 80
                and lines[cursor].strip() != "return"
            ):
                cursor += 1
            index = cursor + 1
            stripped += 1
            continue
        kept.append(lines[index])
        index += 1
    src = "\n".join(kept)
    print("stripped previous Onda player copies: %d" % stripped)
    src, changed = apply_pairs(
        src,
        [
            (PLAYER_OLD, PLAYER_NEW, "player pinned to the Onda transport"),
            (PLAYER_BG_OLD, PLAYER_BG_NEW, "blurred artwork backdrop"),
            (TITLE_OLD, TITLE_NEW, "centred title animation"),
            (TITLE_COL_OLD, TITLE_COL_NEW, "centred title column"),
            # ONDA_STOCK_SURFACE=1 builds the stock player instead of the Onda surface, so a
            # bisect can tell whether the rebuilt player is what a device refuses.
            (PLAYER_SWAP_OLD, PLAYER_SWAP_NEW, "player surface swapped to the Onda one")
            if os.environ.get("ONDA_STOCK_SURFACE") != "1"
            else ("", "", "player surface left stock (ONDA_STOCK_SURFACE=1)"),
        ],
    )
    if changed or stripped:
        PLAYER.write_text(src)


PLAYER_SWAP_OLD = """    val isPlaying =
        uiState.isPlaying ||
            (wantsPlayback && !castState.isConnected && (isPlaybackLoading || playbackResource == null))"""

PLAYER_SWAP_NEW = """    val isPlaying =
        uiState.isPlaying ||
            (wantsPlayback && !castState.isConnected && (isPlaybackLoading || playbackResource == null))

    // ONDA_CHROME_PATCH: the visible player is the Onda surface.
    val ondaPosition by viewModel.currentPosition.collectAsState()
    OndaPlayerSurface(
        state =
            OndaPlayerState(
                title = currentSong?.title ?: "",
                artist = currentSong?.artists?.joinToString(", ") { it.name } ?: "",
                album = currentSong?.album,
                artworkUrl = currentSong?.displayThumbnail,
                isPlaying = isPlaying,
                isFavorite = isLiked,
                progress = if (duration > 0L) ondaPosition.toFloat() / duration.toFloat() else 0f,
                positionText = ondaTimeText(ondaPosition),
                durationText = ondaTimeText(duration),
                queue =
                    uiState.queueItems.mapIndexed { index, item ->
                        OndaQueueRow(
                            title = item.title,
                            artist = item.artists,
                            isCurrent = index == uiState.currentQueueIndex,
                        )
                    },
            ),
        onShowLyrics = { viewModel.setLyricsVisible(true) },
        onBack = onClose,
        onPlayPause = { viewModel.togglePlayPause() },
        onPrevious = { viewModel.previous() },
        onNext = { viewModel.next() },
        onSeek = { fraction -> viewModel.seekTo(fraction, duration, currentSong?.id) },
        onFavorite = { toggleDisplayedLike() },
        onShuffle = {},
        onRepeat = {},
        modifier = modifier,
    )
    return"""

GRADLE_TESTOPTS_ANCHOR = "    ndkVersion = libs.versions.androidNdk.get()"
GRADLE_TESTOPTS = """    ndkVersion = libs.versions.androidNdk.get()

    // Robolectric needs the merged manifest and resources to host the render tests.
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }"""


MINI = ROOT / "androidApp/src/main/kotlin/com/metrolist/android/ui/components/MiniPlayer.kt"

MINI_PAIRS = [
    (
        "        VintageMiniPlayerContent(\n            modifier = modifier,\n            metadataModifier = metadataModifier,\n",
        "        VintageMiniPlayerContent(\n            modifier = modifier,\n            progress = progress,\n            metadataModifier = metadataModifier,\n",
    ),
    (
        "    showVideo: Boolean,\n) {\n    Row(\n        verticalAlignment = Alignment.CenterVertically,\n        modifier =\n            modifier\n                .fillMaxSize()\n                .padding(horizontal = 10.dp),\n    ) {\n",
        "    showVideo: Boolean,\n    progress: () -> Float = { 0f },\n) {\n    Row(\n        verticalAlignment = Alignment.CenterVertically,\n        modifier =\n            modifier\n                .fillMaxSize()\n                .ondaMiniProgress(progress)\n                .padding(horizontal = 14.dp),\n    ) {\n",
    ),
    (
        "                Modifier\n                    .size(44.dp)\n                    .clip(RoundedCornerShape(8.dp)),\n",
        "                Modifier\n                    .size(56.dp)\n                    .clip(RoundedCornerShape(6.dp)),\n",
    ),
    (
        "            colors =\n                IconButtonDefaults.iconButtonColors(\n                    containerColor = MaterialTheme.colorScheme.secondaryContainer,\n                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,\n                ),\n            modifier = Modifier.testTag(\"mini_player_skip_next\")",
        "            colors =\n                IconButtonDefaults.iconButtonColors(\n                    containerColor = Color.Transparent,\n                    contentColor = Color.White,\n                ),\n            modifier = Modifier.testTag(\"mini_player_skip_next\")",
    ),
]

MINI_TAIL = """

private val OndaMiniAccent = Color(0xFFFFFFFF)
private val OndaMiniTrack = Color(0x3DFFFFFF)

private fun Modifier.ondaMiniProgress(progress: () -> Float): Modifier =
    drawBehind {
        val fraction = progress().coerceIn(0f, 1f)
        val barHeight = 2.dp.toPx()
        drawRect(color = OndaMiniTrack, size = Size(size.width, barHeight))
        if (fraction > 0f) {
            drawRect(color = OndaMiniAccent, size = Size(size.width * fraction, barHeight))
        }
    }
"""


def patch_miniplayer():
    if not MINI.exists():
        print("MiniPlayer.kt missing")
        return
    src = MINI.read_text()
    changed = False
    for old, new in MINI_PAIRS:
        label = old.strip().splitlines()[0][:48]
        if old in src:
            src = src.replace(old, new, 1)
            changed = True
            print("mini player patched: " + label)
        else:
            print("mini player anchor missing: " + label)
    if "private fun Modifier.ondaMiniProgress" not in src:
        src = src.rstrip() + MINI_TAIL
        changed = True
        print("mini player progress bar helper added")
    if changed:
        MINI.write_text(src)


SEARCH = ROOT / "shared/src/commonMain/kotlin/com/metrolist/shared/ui/screens/SearchScreen.kt"

SEARCH_PAIRS = [
    (
        "                if (showSearchBar) {\n                    Box(\n                        modifier = Modifier.fillMaxWidth().padding(end = searchBarEndPadding),\n",
        "                if (showSearchBar) {\n                    // ONDA_CHROME_PATCH: the search page leads with the big Onda page title.\n                    Text(\n                        text = \"Search\",\n                        color = if (MokaTokens.colors.light) MokaTokens.colors.text else Color.White,\n                        fontSize = 34.sp,\n                        lineHeight = 40.sp,\n                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,\n                        letterSpacing = (-1).sp,\n                        modifier =\n                            Modifier\n                                .fillMaxWidth()\n                                .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 14.dp),\n                    )\n                    Box(\n                        modifier = Modifier.fillMaxWidth().padding(end = searchBarEndPadding),\n",
    ),
    (
        "                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,\n",
        "                    containerColor = Color(0xFF0C0C0D),\n",
    ),
    (
        "                shape = SearchBarDefaults.inputFieldShape,\n                content = {\n",
        "                shape = SearchBarDefaults.inputFieldShape,\n                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF1E1E20)),\n                content = {\n",
    ),
]


def patch_search():
    if not SEARCH.exists():
        print("SearchScreen.kt missing")
        return
    src = SEARCH.read_text()
    changed = False
    for old, new in SEARCH_PAIRS:
        label = old.strip().splitlines()[0][:48]
        if old in src:
            src = src.replace(old, new, 1)
            changed = True
            print("search patched: " + label)
        else:
            print("search anchor missing: " + label)
    if changed:
        SEARCH.write_text(src)


SEARCH_RECENT_PAIRS = [
    (
        ".background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(16.dp))\n                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),",
        ".background(if (MokaTokens.colors.light) MokaTokens.colors.chip else Color(0xFF0C0C0D), RoundedCornerShape(14.dp))\n                    .border(1.dp, if (MokaTokens.colors.light) MokaTokens.colors.hairline else Color(0xFF1E1E20), RoundedCornerShape(14.dp)),",
    ),
    (
        "            Column(modifier = Modifier.padding(vertical = 4.dp)) {\n                history.forEach { historyItem ->",
        "            Column(modifier = Modifier.padding(vertical = 4.dp)) {\n                // ONDA_CHROME_PATCH: the recent searches list carries the reference header.\n                Row(\n                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 2.dp),\n                    verticalAlignment = Alignment.CenterVertically,\n                ) {\n                    Text(\n                        text = \"Recent Searches\",\n                        color = if (MokaTokens.colors.light) MokaTokens.colors.text else Color.White,\n                        fontSize = 15.sp,\n                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,\n                        modifier = Modifier.weight(1f),\n                    )\n                    Text(\n                        text = \"Clear history\",\n                        color = if (MokaTokens.colors.light) MokaTokens.colors.textMuted else Color(0xFF8E8E93),\n                        fontSize = 13.sp,\n                        modifier = Modifier.clickable { history.forEach { onRemoveHistoryItem(it) } }.padding(horizontal = 8.dp, vertical = 6.dp),\n                    )\n                }\n                history.forEach { historyItem ->",
    ),
    (
        "                            color = MaterialTheme.colorScheme.onSurface,\n                            modifier = Modifier.weight(1f),",
        "                            color = Color.White,\n                            modifier = Modifier.weight(1f),",
    ),
    (
        "                            modifier = Modifier.size(20.dp),\n                            tint = MaterialTheme.colorScheme.onSurfaceVariant,",
        "                            modifier = Modifier.size(20.dp),\n                            tint = Color(0xFF8E8E93),",
    ),
    (
        "                                modifier = Modifier.size(16.dp),\n                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),",
        "                                modifier = Modifier.size(16.dp),\n                                tint = Color(0xFF8E8E93),",
    ),
]


def patch_search_recent():
    if not SEARCH.exists():
        print("SearchScreen.kt missing")
        return
    src = SEARCH.read_text()
    changed = False
    for old, new in SEARCH_RECENT_PAIRS:
        label = old.strip().splitlines()[0][:46]
        if old in src:
            src = src.replace(old, new, 1)
            changed = True
            print("recent searches patched: " + label)
        else:
            print("recent searches anchor missing: " + label)
    if changed:
        SEARCH.write_text(src)


YTITEM = ROOT / "shared/src/commonMain/kotlin/com/metrolist/shared/ui/components/YTItemCards.kt"

SONG_LIST_PAIRS = [
    (
        "                .clip(if (isCurrent) CircleShape else gridCellShape())\n                .background(colors.container)\n                .focusOutline(if (isCurrent) CircleShape else gridCellShape())",
        "                .clip(RoundedCornerShape(12.dp))\n                .background(if (isCurrent) Color(0xFF141416) else Color.Transparent)\n                .focusOutline(RoundedCornerShape(12.dp))",
    ),
    (
        "                ).onSecondaryClick(onShowMenu)\n                .padding(horizontal = 8.dp, vertical = 8.dp),",
        "                ).onSecondaryClick(onShowMenu)\n                .padding(horizontal = 16.dp, vertical = 8.dp),",
    ),
    (
        "                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,\n                color = contentColor,",
        "                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,\n                color = if (isCurrent) Color(0xFFFFFFFF) else contentColor,",
    ),
    (
        ".squareArtworkSlot(if (numberedArtwork) 36.dp else 48.dp, if (isCurrent) 1f else song.previewAspectRatio)",
        ".squareArtworkSlot(if (numberedArtwork) 36.dp else 56.dp, if (isCurrent) 1f else song.previewAspectRatio)",
    ),
]


def patch_songlist():
    if not YTITEM.exists():
        print("YTItemCards.kt missing")
        return
    src = YTITEM.read_text()
    changed = False
    for old, new in SONG_LIST_PAIRS:
        label = old.strip().splitlines()[0][:46]
        if old in src:
            src = src.replace(old, new, 1)
            changed = True
            print("song row patched: " + label)
        else:
            print("song row anchor missing: " + label)
    if changed:
        YTITEM.write_text(src)


GRADLE_DEBUG_OLD = """        debug {
            applicationIdSuffix = ".debug"
            manifestPlaceholders["appLabel"] = "Metrolist KMP Debug"
        }"""

GRADLE_DEBUG_NEW = """        debug {
            applicationIdSuffix = ".debug"
            manifestPlaceholders["appLabel"] = "Metrolist KMP Debug"
            // ONDA_CHROME_PATCH: our builds never check for, prompt for, or install an update.
            buildConfigField("Boolean", "UPDATER_ENABLED", "false")
        }"""


UPDATER_DEFAULT_OLD = '        buildConfigField("Boolean", "UPDATER_ENABLED", "true")'
UPDATER_DEFAULT_NEW = '        // ONDA_CHROME_PATCH: no update check in any build type we ship.\n        buildConfigField("Boolean", "UPDATER_ENABLED", "false")'


GRADLE_APPID_OLD = 'applicationId = "com.metrolist.music"'
GRADLE_APPID_NEW = '// MOKA_CHROME_PATCH: the app is MOKA, and it installs beside the old build.\n        applicationId = "com.moka.music"'
GRADLE_LABEL_OLD = 'manifestPlaceholders["appLabel"] = "Metrolist KMP Debug"'
GRADLE_LABEL_NEW = 'manifestPlaceholders["appLabel"] = "MOKA"'


def patch_moka_identity():
    """The name and the package: MOKA everywhere the user can see it."""
    if not GRADLE.exists():
        print("gradle file missing")
        return
    src = GRADLE.read_text()
    changed = False
    for old, new, label in (
        (GRADLE_APPID_OLD, GRADLE_APPID_NEW, "applicationId is com.moka.music"),
        (GRADLE_LABEL_OLD, GRADLE_LABEL_NEW, "launcher label is MOKA"),
    ):
        if old in src:
            src = src.replace(old, new, 1)
            changed = True
            print("moka: " + label)
        else:
            print("moka: already applied or anchor missing: " + label)
    if changed:
        GRADLE.write_text(src)


def patch_updater_default():
    if not GRADLE.exists():
        print("gradle file missing")
        return
    src = GRADLE.read_text()
    if UPDATER_DEFAULT_OLD in src:
        GRADLE.write_text(src.replace(UPDATER_DEFAULT_OLD, UPDATER_DEFAULT_NEW, 1))
        print("updater disabled in defaultConfig (covers release and debug)")
    else:
        print("updater default already patched or anchor missing")


# ONDA_CHROME_PATCH: prefer the web player's InnerTube client for playback, with the normal chain as a fallback.
STREAM_FILE = ROOT / "shared/src/commonMain/kotlin/com/metrolist/shared/youtube/playback/DefaultStreamResolver.kt"
STREAM_IMPORT_ANCHOR = "import com.metrolist.shared.youtube.logging.YtLogger"
STREAM_IMPORT_LINE = "import com.metrolist.shared.youtube.extraction.models.withWebRemixFirst"
STREAM_OLD = '''    private suspend fun resolveInternal(
        videoId: String,
        requestedHints: ContentHints,
        audioQuality: AudioQuality,
        sourceSong: SongItem?,
        refresh: Boolean,
        preferLocal: Boolean = true,
        excludedProfiles: Set<String> = emptySet(),
    ): PlaybackResource =
        withTimeoutOrNull(resolveTimeoutMs.milliseconds) {'''
STREAM_NEW = '''    private suspend fun resolveInternal(
        videoId: String,
        requestedHints: ContentHints,
        audioQuality: AudioQuality,
        sourceSong: SongItem?,
        refresh: Boolean,
        preferLocal: Boolean = true,
        excludedProfiles: Set<String> = emptySet(),
    ): PlaybackResource {
        // ONDA_CHROME_PATCH: ask the web player's client first, then degrade to the normal chain.
        val webRemixHints = requestedHints.withWebRemixFirst()
        if (webRemixHints == null) {
            return resolveWithBudget(videoId, requestedHints, audioQuality, sourceSong, refresh, preferLocal, excludedProfiles)
        }
        try {
            return resolveWithBudget(videoId, webRemixHints, audioQuality, sourceSong, refresh, preferLocal, excludedProfiles)
        } catch (error: StreamResolveException) {
            if (error.reason == StreamResolveException.Reason.NETWORK) throw error
            YtLogger.w(TAG, "WEB_REMIX refused this track (${error.reason}); falling back to the automatic client chain")
            return resolveWithBudget(videoId, requestedHints, audioQuality, sourceSong, refresh, preferLocal, excludedProfiles)
        }
    }

    private suspend fun resolveWithBudget(
        videoId: String,
        requestedHints: ContentHints,
        audioQuality: AudioQuality,
        sourceSong: SongItem?,
        refresh: Boolean,
        preferLocal: Boolean = true,
        excludedProfiles: Set<String> = emptySet(),
    ): PlaybackResource =
        withTimeoutOrNull(resolveTimeoutMs.milliseconds) {'''

def patch_stream_client():
    if not STREAM_FILE.exists():
        print("DefaultStreamResolver.kt missing")
        return
    src = STREAM_FILE.read_text()
    if "resolveWithBudget" in src:
        print("stream client preference already applied")
        return
    if STREAM_OLD not in src:
        print("stream client anchor missing")
        return
    src = src.replace(STREAM_OLD, STREAM_NEW, 1)
    if STREAM_IMPORT_LINE not in src and STREAM_IMPORT_ANCHOR in src:
        src = src.replace(STREAM_IMPORT_ANCHOR, STREAM_IMPORT_LINE + "\n" + STREAM_IMPORT_ANCHOR, 1)
    STREAM_FILE.write_text(src)
    print("playback prefers WEB_REMIX with an automatic-chain fallback")


def patch_gradle_debug():
    if not GRADLE.exists():
        print("gradle file missing")
        return
    src = GRADLE.read_text()
    if GRADLE_DEBUG_OLD in src:
        GRADLE.write_text(src.replace(GRADLE_DEBUG_OLD, GRADLE_DEBUG_NEW, 1))
        print("updater disabled for debug builds")
    else:
        print("debug block already patched or anchor missing")


STRINGS = ROOT / "shared/src/commonMain/composeResources/values/strings.xml"
STRINGS_OLD = '<string name="playback_error_track_unavailable">This track is unavailable.</string>'
STRINGS_NEW = (
    '<string name="playback_error_track_unavailable">This track is not available in your region.'
    "</string>"
)


def patch_strings():
    if not STRINGS.exists():
        print("strings.xml missing")
        return
    src = STRINGS.read_text()
    if STRINGS_OLD in src:
        STRINGS.write_text(src.replace(STRINGS_OLD, STRINGS_NEW, 1))
        print("unavailable-track message now names the region")
    else:
        print("unavailable-track message already patched or anchor missing")


def patch_gradle():
    if not GRADLE.exists():
        print("gradle file missing")
        return
    src = GRADLE.read_text()
    if "isIncludeAndroidResources" not in src and GRADLE_TESTOPTS_ANCHOR in src:
        src = src.replace(GRADLE_TESTOPTS_ANCHOR, GRADLE_TESTOPTS, 1)
        GRADLE.write_text(src)
        print("enabled android resources for unit tests")
    missing = [line for line in GRADLE_LINES if line.strip() not in src]
    if not missing:
        print("gradle already has the renderer")
        return
    if GRADLE_ANCHOR not in src:
        print("gradle anchor not found")
        return
    src = src.replace(GRADLE_ANCHOR, GRADLE_ANCHOR + "\n" + "\n".join(missing), 1)
    GRADLE.write_text(src)
    print("added " + str(len(missing)) + " renderer dependency line(s)")



RESTORE_SHA = "4082677"
RESTORE_PATH = "shared/src/commonMain/kotlin/com/metrolist/shared/ui/screens/ArtistScreen.kt"


def patch_restore_artist_screen():
    """One-off repair: commit 4082677 wrote a truncated ArtistScreen.kt. Restore it from git."""
    import subprocess

    target = ROOT / RESTORE_PATH
    # Only fire when the file is actually truncated. This repair used to run on every gate and
    # overwrite whatever the artist restyle had written, so no artist change could ever ship.
    if target.exists():
        current = target.read_text()
        if "ArtistActionSize" in current and len(current) > 60_000:
            print("restore: ArtistScreen.kt is whole (%d bytes), nothing to restore" % len(current))
            return
    # The workflow checks out shallow, so the parent commit is not in the local object store yet.
    for fetch in (["git", "fetch", "--depth=2", "origin", RESTORE_SHA], ["git", "fetch", "--unshallow"]):
        subprocess.run(fetch, cwd=str(ROOT), capture_output=True, text=True)
        show = subprocess.run(
            ["git", "show", RESTORE_SHA + "^:" + RESTORE_PATH],
            cwd=str(ROOT),
            capture_output=True,
            text=True,
        )
        if show.returncode == 0 and show.stdout:
            original = show.stdout
            current = target.read_text() if target.exists() else ""
            if current == original:
                print("restore: ArtistScreen.kt already matches the previous commit")
                return
            target.write_text(original)
            print(
                "restore: ArtistScreen.kt restored from %s^ (%d bytes, has ArtistActionSize: %s)"
                % (RESTORE_SHA, len(original), "ArtistActionSize" in original)
            )
            return
        print("restore: attempt %s did not produce the file" % " ".join(fetch[:3]))
    print("restore: could not restore ArtistScreen.kt")



HOME = ROOT / "androidApp/src/main/kotlin/com/metrolist/android/ui/screens/HomeScreen.kt"

MOKA_HOME_TITLE_ITEM = """                        item(key = "moka_title") {
                            MokaHomeTitle()
                        }
"""

MOKA_HOME_TITLE_FUN = """
@Composable
private fun MokaHomeTitle() {
    // MOKA: the page names itself. No greeting, no featured card, no chip row.
    Text(
        text = "Home",
        color = Color.White,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1).sp,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 4.dp),
    )
}
"""


def patch_moka_home():
    """Replace the Onda home furniture with the MOKA page: title, then the real shelves."""
    if not HOME.exists():
        print("home: HomeScreen.kt missing")
        return
    src = HOME.read_text()
    if 'item(key = "moka_title")' in src or 'MokaHomeScreen(' in src:
        print("home: already the MOKA home")
        return
    changed = False
    start = src.find('                        item(key = "onda_greeting") {')
    chip = src.find('                        item {\n                            ChipShelf(')
    if start != -1 and chip > start:
        src = src[:start] + MOKA_HOME_TITLE_ITEM + src[chip:]
        changed = True
        print("home: greeting, featured card and continue rows replaced by the page title")
    chip = src.find('                        item {\n                            ChipShelf(')
    if chip != -1:
        end = src.find('                        item(key = "wrapped_card") {', chip)
        if end > chip:
            src = src[:chip] + src[end:]
            changed = True
            print("home: chip row removed")
    fab = src.find('        if (!isTv) {\n            AnimatedVisibility(')
    if fab != -1:
        close = src.find('\n    }\n\n    HomeItemMenu(', fab)
        if close > fab:
            src = src[:fab] + src[close:]
            changed = True
            print("home: floating buttons removed")
    for imp in (
        "import androidx.compose.ui.graphics.Color",
        "import androidx.compose.ui.text.font.FontWeight",
        "import androidx.compose.ui.unit.sp",
    ):
        if imp not in src and "import androidx.compose.ui.Modifier\n" in src:
            src = src.replace("import androidx.compose.ui.Modifier\n", "import androidx.compose.ui.Modifier\n" + imp + "\n", 1)
    if "private fun MokaHomeTitle" not in src:
        src = src.rstrip() + "\n" + MOKA_HOME_TITLE_FUN
        changed = True
    if changed:
        HOME.write_text(src)
        print("home: MOKA home written")


def patch_moka_wordmark():
    """The top bar still says Onda because the one-shot patch had already been consumed."""
    if not APP.exists():
        print("wordmark: MetrolistApp.kt missing")
        return
    src = APP.read_text()
    if 'text = "MOKA",' in src:
        print("wordmark: already MOKA")
        return
    if 'text = "Onda",' in src:
        APP.write_text(src.replace('text = "Onda",', 'text = "MOKA",', 1))
        print("wordmark: Onda -> MOKA in the top bar")
    else:
        print("wordmark: no Onda literal found")



LIBRARY = ROOT / "androidApp/src/main/kotlin/com/metrolist/android/ui/screens/LibraryScreen.kt"

MOKA_LIBRARY_CALL_OLD = """                    OndaLibraryHeader(
                        songs = uiState.items.size,
                        albums = uiState.albums.size,
                        playlists = autoPlaylists.size,
                        downloads = uiState.downloadedSongs.size,
                        topPadding = topPadding,
                    )"""

MOKA_LIBRARY_CALL_NEW = """                    MokaLibraryHeader(
                        topPadding = topPadding,
                        downloadCount = uiState.downloadedSongs.size,
                        onOpenDownloads = { onFilterChange(LibraryFilter.DOWNLOADED) },
                    )"""

MOKA_LIBRARY_HEADER = """
@Composable
private fun MokaLibraryHeader(
    topPadding: Dp,
    downloadCount: Int,
    onOpenDownloads: () -> Unit,
) {
    // MOKA: the page names itself, and Downloads lives here rather than in the tab bar.
    Column(Modifier.fillMaxWidth().padding(top = topPadding)) {
        Text(
            text = "Library",
            color = Color.White,
            fontSize = 34.sp,
            lineHeight = 40.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-1).sp,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 10.dp),
        )
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF141416))
                    .clickable { onOpenDownloads() }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = MetrolistIcons.Outlined.Download,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = "Downloads",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (downloadCount > 0) downloadCount.toString() else "",
                color = Color(0xFF8E8E93),
                fontSize = 14.sp,
            )
        }
    }
}
"""

MOKA_LIBRARY_IMPORTS = (
    "import androidx.compose.foundation.background",
    "import androidx.compose.foundation.clickable",
    "import androidx.compose.foundation.shape.RoundedCornerShape",
    "import androidx.compose.ui.Alignment",
    "import androidx.compose.ui.draw.clip",
    "import androidx.compose.ui.graphics.Color",
    "import androidx.compose.ui.text.font.FontWeight",
    "import androidx.compose.ui.unit.sp",
    "import androidx.compose.foundation.layout.size",
    "import androidx.compose.foundation.layout.width",
    "import com.metrolist.shared.ui.icons.MetrolistIcons",
)


def patch_moka_library():
    """The library header was the Onda one: a title plus a stat grid. Replace it with MOKA."""
    if not LIBRARY.exists():
        print("library: LibraryScreen.kt missing")
        return
    src = LIBRARY.read_text()
    if "MokaLibraryHeader(" in src:
        print("library: already MOKA")
        return
    if MOKA_LIBRARY_CALL_OLD not in src:
        print("library: header call anchor missing")
        return
    src = src.replace(MOKA_LIBRARY_CALL_OLD, MOKA_LIBRARY_CALL_NEW, 1)
    for imp in MOKA_LIBRARY_IMPORTS:
        if imp not in src:
            src = src.replace("import androidx.compose.ui.Modifier\n", "import androidx.compose.ui.Modifier\n" + imp + "\n", 1)
    src = src.rstrip() + "\n" + MOKA_LIBRARY_HEADER
    LIBRARY.write_text(src)
    print("library: MOKA library header written")



ROBO_BLOCK = """
// MOKA: the JVM render tests write their PNGs; without this Roborazzi is a no-op.
tasks.withType<Test>().configureEach {
    systemProperty("roborazzi.test.record", "true")
}
"""


def patch_gradle_roborazzi():
    if not GRADLE.exists():
        print("roborazzi: gradle file missing")
        return
    src = GRADLE.read_text()
    if "roborazzi.test.record" in src:
        print("roborazzi: record already enabled")
        return
    GRADLE.write_text(src.rstrip() + "\n" + ROBO_BLOCK)
    print("roborazzi: record enabled for unit tests")


SEARCH_CONTENT = ROOT / "shared/src/commonMain/kotlin/com/metrolist/shared/ui/screens/SearchContent.kt"
SEARCH_SCREEN = ROOT / "androidApp/src/main/kotlin/com/metrolist/android/ui/screens/SearchScreen.kt"


def patch_moka_search_landing():
    """Route the search landing (empty query) through the MOKA search screen, keeping the stock search bar and results."""
    if not SEARCH_CONTENT.exists() or not SEARCH_SCREEN.exists():
        print("search landing: files missing")
        return
    src = SEARCH_CONTENT.read_text()
    if "mokaLanding" in src:
        print("search landing: slot already present")
    else:
        param_anchor = "    onAlbumPlay: ((AlbumItem) -> Unit)? = null,\n"
        idle_anchor = "                    SearchPresentation.IDLE -> {\n                        SearchEmptyState("
        if param_anchor not in src or idle_anchor not in src:
            print("search landing: anchors missing in SearchContent")
        else:
            src = src.replace(param_anchor, param_anchor + "    mokaLanding: (@Composable () -> Unit)? = null,\n", 1)
            src = src.replace(
                idle_anchor,
                "                    SearchPresentation.IDLE -> {\n                        if (mokaLanding != null) {\n                            mokaLanding()\n                        } else SearchEmptyState(",
                1,
            )
            SEARCH_CONTENT.write_text(src)
            print("search landing: slot added to SearchContent")
    screen = SEARCH_SCREEN.read_text()
    if "MokaSearchScreen(" in screen:
        print("search landing: screen already wired")
        return
    call_anchor = "                        onAlbumPlay = { album ->"
    if call_anchor not in screen:
        print("search landing: call anchor missing in SearchScreen")
        return
    block = (
        "                        mokaLanding = {\n"
        "                            MokaSearchScreen(\n"
        "                                genres = listOf(\"Pop\", \"Hip-Hop\", \"Classical\", \"Electronic\", \"Jazz\", \"Arabic\", \"Rock\", \"Focus\"),\n"
        "                                recent = emptyList(),\n"
        "                                onGenreClick = { genre -> submitSearch(genre) },\n"
        "                                onRecentClick = { history -> submitSearch(history) },\n"
        "                                onSearchClick = {\n"
        "                                    focusRequester.requestFocus()\n"
        "                                    keyboardController?.show()\n"
        "                                },\n"
        "                            )\n"
        "                        },\n"
    )
    screen = screen.replace(call_anchor, block + call_anchor, 1)
    if "import com.metrolist.android.ui.moka.MokaSearchScreen" not in screen:
        screen = screen.replace("import androidx.compose.ui.unit.dp\n", "import androidx.compose.ui.unit.dp\nimport com.metrolist.android.ui.moka.MokaSearchScreen\n", 1)
    SEARCH_SCREEN.write_text(screen)
    print("search landing: MokaSearchScreen wired into SearchScreen")

SEARCH_SCREEN_SHARED = ROOT / "shared/src/commonMain/kotlin/com/metrolist/shared/ui/screens/SearchScreen.kt"


def patch_moka_search_landing_shared():
    """Thread the MOKA landing slot through the shared SearchScreen into SearchContent."""
    if not SEARCH_SCREEN_SHARED.exists():
        print("search landing shared: file missing")
        return
    src = SEARCH_SCREEN_SHARED.read_text()
    if "mokaLanding" in src:
        print("search landing shared: already threaded")
        return
    param_anchor = "    itemContainer: @Composable (YTItem, @Composable () -> Unit) -> Unit = { _, content -> content() },\n"
    call_anchor = "SearchContent(\n                    uiState = uiState,"
    if param_anchor not in src or call_anchor not in src:
        print("search landing shared: anchors missing")
        return
    src = src.replace(param_anchor, param_anchor + "    mokaLanding: (@Composable () -> Unit)? = null,\n", 1)
    src = src.replace(call_anchor, "SearchContent(\n                    mokaLanding = mokaLanding,\n                    uiState = uiState,", 1)
    SEARCH_SCREEN_SHARED.write_text(src)
    print("search landing shared: slot threaded through SearchScreen")



def main():
    patch_app()
    patch_miniplayer()
    patch_search()
    patch_search_recent()
    patch_songlist()
    patch_gradle()
    patch_moka_identity()
    patch_moka_home()
    patch_moka_library()
    patch_gradle_roborazzi()
    patch_moka_wordmark()
    patch_restore_artist_screen()
    patch_updater_default()
    patch_stream_client()
    patch_gradle_debug()
    patch_strings()
    patch_moka_search_landing()
    patch_moka_search_landing_shared()
    return 0


if __name__ == "__main__":
    sys.exit(main())
