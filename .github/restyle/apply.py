#!/usr/bin/env python3
"""Applies the Onda chrome patch to files too large to edit comfortably in the GitHub web editor.

Runs in the build workflow before Gradle. Idempotent: the patched file carries ONDA_CHROME_PATCH,
so a second run (or a checkout that already has the change) is a no-op.
"""
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
APP = ROOT / "androidApp/src/main/kotlin/com/metrolist/android/ui/MetrolistApp.kt"
PLAYER = ROOT / "shared/src/commonMain/kotlin/com/metrolist/shared/ui/player/PlayerScreen.kt"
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

PLAYER_BG_OLD = "    val playerBackground = Settings.shared.playerBackgroundStyle"
PLAYER_BG_NEW = """    // ONDA_CHROME_PATCH: blurred, darkened artwork backdrop, as the reference shows.
    val playerBackground = PlayerBackgroundStyle.BLURRED_ARTWORK"""

PLAYER_OLD = "    val playerType = Settings.shared.playerType"
PLAYER_NEW = """    // ONDA_CHROME_PATCH: the Onda transport is the one the player renders.
    val playerType = PlayerType.VINTAGE"""


def main() -> int:
    if not APP.exists():
        print(f"missing {APP}")
        return 1
    src = APP.read_text()
    changed = False
    if MARK not in src:
        if OLD not in src:
            print("wordmark anchor not found; leaving that part alone")
        else:
            src = src.replace(OLD, NEW, 1)
            changed = True
    if "import androidx.compose.ui.unit.sp\n" not in src:
        src = src.replace(
            "import androidx.compose.ui.unit.dp\n",
            "import androidx.compose.ui.unit.dp\nimport androidx.compose.ui.unit.sp\n",
            1,
        )
    if UPDATE_OLD in src:
        src = src.replace(UPDATE_OLD, UPDATE_NEW, 1)
        changed = True
        print("patched the update badge off")
    if changed:
        APP.write_text(src)
        print("wrote the Onda chrome patch into MetrolistApp.kt")

    if PLAYER.exists():
        psrc = PLAYER.read_text()
        if PLAYER_OLD in psrc:
            psrc = psrc.replace(PLAYER_OLD, PLAYER_NEW, 1)
            print("pinned the player to the Onda transport")
        else:
            print("player transport anchor not found")
        if PLAYER_BG_OLD in psrc:
            psrc = psrc.replace(PLAYER_BG_OLD, PLAYER_BG_NEW, 1)
            print("pinned the player backdrop to blurred artwork")
        else:
            print("player backdrop anchor not found")
        for old, new, label in ((TITLE_OLD, TITLE_NEW, "centred the title block"), (TITLE_COL_OLD, TITLE_COL_NEW, "centred the title column")):
            if old in psrc:
                psrc = psrc.replace(old, new, 1)
                print(label)
            else:
                print("anchor not found: " + label)
        PLAYER.write_text(psrc)
    return 0


if __name__ == "__main__":
    sys.exit(main())
