# MOKA progress

Last updated: 26 Dec 2026, 21:49 EET. Trust `git log --oneline -30` over this file.

## Where it stands

Milestone A shipped as **build 87** (`metrolist-debug-b87.apk`, sha256 c5a61657..., 50,450,834
bytes, versionName 14.1.0-restyle.87, versionCode 243). b86 is the same build minus list row
haptics; both are green and both are on the debug-latest release. Downloaded and hashed locally;
the APK contains MokaPlayer, MokaArtworkTint and the haptics calls.

## What is in it

- Player: `MokaPlayer.kt` hosts the lyrics page and the queue sheet over `OndaPlayerSurface`, wires
  artist tap, shuffle, repeat, favourite and the sleep timer, and closes overlays on back. The
  ~2440 dead lines below the old early `return` in `PlayerScreen.kt` are gone.
- Artwork tint: `MokaArtworkTint.kt` with a small shared store. The mini player publishes the
  artwork it shows; the floating bar draws it blurred and scrimmed under the tabs.
- Motion: press springs on the player's handle, star, play/pause and footer labels, and on each tab;
  haptics at every one of those call sites plus the mini player's play/pause and skip-next.
- Icons: History and Downloaded use filled when active, outlined when not. The easter-egg tab stays
  filled for both because there is no Outlined.QuestionMark.
- Build plumbing: `apply.py`'s player patch is retired, the release build fails if `apply.py` rewrites
  any tracked file, and `compile-check.yml` compiles every push to main (it can now push its error
  file, so a red build explains itself).

## Next, in order

1. His device test of build 86, and the frames.txt content from Crash logs. That is the only
   measurement of smoothness that exists.
2. Put an overflow back on the player if he uses share, cast or the video toggle: the Onda surface
   has no menu, and those controls lived in the stock page it replaced.
3. A decision, not a task: does the player need an overflow for share, cast and the video toggle?
   The approved Onda surface has none, so adding one is a design change and needs his word.

## Traps, do not rediscover

- **The GitHub upload page renames a repeated upload to `Name (2).kt`.** That file is a duplicate
  declaration of the whole file and fails the shared module, which is what made builds 83 and 84
  red. Upload each file once per browser session, read the page and confirm the staged name is
  exactly the filename, then commit. After committing, fetch the raw file and grep for the string
  you added; if it is not there, the commit did not happen.
- The commit button on the upload page is "Commit changes" (no ellipsis) and commits directly; on
  the delete page it is "Commit changes..." which opens a dialog whose "Commit changes" must be
  clicked. Clicking the wrong one navigates without committing, which is how a change looked landed
  and was not.
- GitHub's API answers can be stale for minutes; add a `?t=<epoch>` cache-buster, and read the raw
  file rather than a blob page for a large file, because the blob page text does not include the
  whole file.
- `apply.py` regenerated the Onda player block on every build and committed the result back, which
  reverted hand edits (builds 80 and 81). Do not re-enable `patch_player()`.
- A mipmap in `windowSplashScreenAnimatedIcon` produces an APK Android refuses to install.
- `SongItem.duration` is in seconds. Sheets composed after an early `return` never render.
  CompositionLocals with no default throw outside the app root.

## Build and release route

- Build: `.github/workflows/build-debug-apk.yml`, `workflow_dispatch` from the cloud browser.
  versionCode = 156 + run number. Signs with `.github/debug-keystore.b64`, same key every run.
- Artifact: release tag `debug-latest`, asset `metrolist-debug-b<N>.apk`. The release body carries
  the sha256, but the page can lag; hash the downloaded asset instead.
- Delivery: the asset URL works on his phone.

## Tests run

CI compiles and builds. No device, no emulator: smoothness, haptics and frame numbers come from him.
