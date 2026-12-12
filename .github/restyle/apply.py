#!/usr/bin/env python3
"""Applies the Onda chrome patch to files that are too large to edit comfortably in the GitHub web editor.

Runs in the build workflow before Gradle. Idempotent: every patched file carries ONDA_CHROME_PATCH
or an equivalent marker, so a second run (or a checkout that already has the change) is a no-op.
"""
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
APP = ROOT / "androidApp/src/main/kotlin/com/metrolist/android/ui/MetrolistApp.kt"
PLAYER = ROOT / "shared/src/commonMain/kotlin/com/metrolist/shared/ui/player/PlayerScreen.kt"
GRADLE = ROOT / "androidApp/build.gradle.kts"

MARK = "ONDA_CHROME_PATCH"

# --- top bar wordmark -------------------------------------------------------------------------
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
            text = "Onda",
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

# --- player ----------------------------------------------------------------------------------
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

# --- gradle: JVM screenshot renderer ----------------------------------------------------------
GRADLE_ANCHOR = "    testImplementation(libs.kotlinx.coroutines.test)"
GRADLE_ADD = (
    "    testImplementation(libs.kotlinx.coroutines.test)\n"
    '    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.26.0")\n'
    '    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.26.0")\n'
    '    testImplementation("androidx.compose.ui:ui-test-junit4:1.14.0-alpha02")\n'
    '    debugImplementation("androidx.compose.ui:ui-test-manifest:1.14.0-alpha02")'
)


def apply_pairs(src: str, pairs) -> tuple:
    changed = False
    for old, new, label in pairs:
        if old in src:
            src = src.replace(old, new, 1)
            changed = True
            print("patched: " + label)
        else:
            print("already applied or anchor missing: " + label)
    return src, changed


def patch_app() -> None:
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


def patch_player() -> None:
    if not PLAYER.exists():
        print("PlayerScreen.kt missing")
        return
    src = PLAYER.read_text()
    src, changed = apply_pairs(
        src,
        [
            (PLAYER_OLD, PLAYER_NEW, "player pinned to the Onda transport"),
            (PLAYER_BG_OLD, PLAYER_BG_NEW, "blurred artwork backdrop"),
            (TITLE_OLD, TITLE_NEW, "centred title animation"),
            (TITLE_COL_OLD, TITLE_COL_NEW, "centred title column"),
        ],
    )
    if changed:
        PLAYER.write_text(src)


def patch_gradle() -> None:
    if not GRADLE.exists():
        print("gradle file missing")
        return
    src = GRADLE.read_text()
    if "roborazzi" in src:
        print("gradle already has the renderer")
        return
    if GRADLE_ANCHOR not in src:
        print("gradle anchor not found")
        return
    GRADLE.write_text(src.replace(GRADLE_ANCHOR, GRADLE_ADD, 1))
    print("added the screenshot renderer dependencies")


def main() -> int:
    patch_app()
    patch_player()
    patch_gradle()
    return 0


if __name__ == "__main__":
    sys.exit(main())
