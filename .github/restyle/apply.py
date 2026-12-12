#!/usr/bin/env python3
"""Applies the Onda chrome patch to files too large to edit comfortably in the GitHub web editor.

Runs in the build workflow before Gradle. Idempotent: the patched file carries ONDA_CHROME_PATCH,
so a second run (or a checkout that already has the change) is a no-op.
"""
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
APP = ROOT / "androidApp/src/main/kotlin/com/metrolist/android/ui/MetrolistApp.kt"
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


def main() -> int:
    if not APP.exists():
        print(f"missing {APP}")
        return 1
    src = APP.read_text()
    if MARK in src:
        print("already patched, nothing to do")
        return 0
    if OLD not in src:
        print("anchor not found; leaving the file alone")
        return 1
    src = src.replace(OLD, NEW, 1)
    if "import androidx.compose.ui.unit.sp\n" not in src:
        src = src.replace(
            "import androidx.compose.ui.unit.dp\n",
            "import androidx.compose.ui.unit.dp\nimport androidx.compose.ui.unit.sp\n",
            1,
        )
    APP.write_text(src)
    print("patched the Onda wordmark into the top bar")
    return 0


if __name__ == "__main__":
    sys.exit(main())
