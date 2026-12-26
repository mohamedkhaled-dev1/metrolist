# MOKA progress

Last updated: 26 Dec 2026, 16:15 EET. Written so that someone with no memory of the session can
continue. Trust `git log --oneline -30` over this file; it is updated after each piece lands.

## Where it stands

Milestone A, the player. Committed and pushed, **not yet compiled by CI since the player rebuild**.
The Onda surface is the Now Playing page and the lyrics page and queue sheet are hosted over it.

## Done and committed to main

- `aee2b91` `MokaLaunch.kt`: in-app launch screen, `R.drawable.moka_splash` at `ContentScale.Fit`.
- `1aff9b4` `values-v31/themes.xml`: `windowSplashScreenAnimatedIcon` is `@drawable/ic_launcher_foreground`.
  It must stay a **drawable**, never a mipmap.
- `f71d455` `MainActivity.kt`: mounts `MokaLaunchOverlay` at zIndex 10 inside the `showContent` Box.
- `5856268` `MobileApp.kt`: the tab bar always floats; the stored `floatingNavBar` preference is ignored.
- `f0b42f2` / `0b52b6d` `MokaLibraryScreen.kt`, `LibraryScreen.kt`: the Library page.
- `64482ea` `androidApp/.../MokaMotion.kt`: spring specs, a haptics helper and the frame meter
  (started from `MainActivity`; writes `filesDir/crashes/frames.txt`).
- 26 Dec, player: `MokaPlayer.kt` (new) hosts the lyrics page and the queue sheet over
  `OndaPlayerSurface`, wires artist tap, shuffle, repeat, favourite, and closes overlays on back.
  `PlayerScreen.kt` now calls it and **the ~2440 dead lines below the old early `return` are gone**.
  The call site passes `artistId`, `isShuffled`, `repeatMode` (media3 Int mapped 1→ONE, 2→ALL),
  `durationMillis`, `onArtistClick`, `onShuffle`, `onRepeat` and a real `onShowQueue`.
- `OndaPlayerSurface.kt`: `MokaChip` defined (it was referenced but missing, so the tree did not
  compile after `1e45ea5`), press springs on the handle, star, play/pause and footer labels, and a
  Shuffle label so the shuffle toggle is reachable from the player.
- `.github/restyle/apply.py`: `patch_player()` is retired. It stripped and re-inserted the Onda
  block on every build, which is what silently reverted the call-site fix in builds 80 and 81.

## Still to do, in order

1. **Pre-blurred artwork** behind the mini player and the floating bar: one downscaled bitmap,
   blurred once per track change, cached per URL. Never a live RenderEffect; the phone stutters.
2. **Springs and haptics in the rest of the chrome**: mini player, tab bar, list row taps. The
   player page has them now; the rest does not.
3. **Tab bar icons**: History and Downloaded use the same Outlined icon for selected and unselected.
   Filled when active, outlined when not, one family. (`MetrolistIcons.Filled.History` and
   `.Filled.Download` both exist.)
4. **Device verification** of the player: lyrics scroll and seek, queue drag/reorder, shuffle and
   repeat state, artist tap, sleep timer from the queue.

## Working rules in force

Commit and tag before large changes. Every build must build, install and not regress. Test each
feature as it lands. Keep this file and `CHANGELOG.md` current. Never claim smoothness without a
measurement. Every build ships with a five minute device test script.

## Traps already found, do not rediscover

- A **mipmap** in `windowSplashScreenAnimatedIcon` produces an APK Android refuses to install while
  aapt2, apksigner, zipalign, dexdump and a zip audit all call it sound. Keep it a drawable.
- `apply.py` used to regenerate the Onda block on **every** build and commit the result back, so a
  hand edit inside that block never survived. That is why shuffle, repeat and artist tap kept dying.
  Do not re-enable `patch_player()`.
- A file uploaded through the GitHub web UI with a name that already exists becomes `Name (2).kt`,
  which is a duplicate declaration and a red build. Check `git ls-files` after any upload.
- `OndaPlayerSurface` referenced `MokaChip` before it was defined (`1e45ea5`). If the tree fails on
  an unresolved colour, look for a referenced-but-undefined private val.
- Sheets composed **after** an early `return` never render.
- `SongItem.duration` is in **seconds**.
- CompositionLocals with no default (e.g. `LocalPlaylistAdder`) throw outside the app root.

## Build and release route

- Build: `.github/workflows/build-debug-apk.yml`, `workflow_dispatch` (run it from the cloud
  browser: Actions → the workflow → Run workflow). versionCode = 156 + run number.
- Artifact: release tag `debug-latest`, asset `metrolist-debug-b<N>.apk`.
- The build commits `ci-last-error.txt` / `ci-apk-check.txt` and, if a patch changed anything,
  `Onda chrome: ...` back to main. Expect those commits.
- Delivery: the GitHub asset URL works on his phone. Every build also needs exact bytes, sha256 and
  a five minute device test script.

## Tests run

None on a device. There is no Android device and no emulator here. CI compiles. Any smoothness,
haptic or frame claim must come from the person holding the phone.
