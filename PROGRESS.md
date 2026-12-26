# MOKA progress

Last updated: 26 Dec 2026. Written so that someone with no memory of the session can continue.

## Milestone

A: the six reported fixes. Not shipped yet. No build has run since the fixes below landed.

## Done and committed to main

- `aee2b91` new file `androidApp/src/main/kotlin/com/metrolist/android/MokaLaunch.kt`.
  The in-app launch screen. Draws `R.drawable.moka_splash` with `ContentScale.Fit` at 62% width,
  24dp side padding, pure black, 650ms hold, 240ms fade. Fit is the point: the wordmark can never be
  cropped, unlike a centre-crop of the wide lockup.
- `1aff9b4` `androidApp/src/main/res/values-v31/themes.xml`.
  `windowSplashScreenAnimatedIcon` is `@drawable/ic_launcher_foreground`. It must stay a **drawable**.
- `f71d455` `MainActivity.kt`. Imports `androidx.compose.ui.zIndex` and mounts `MokaLaunchOverlay`
  inside the `showContent` Box at zIndex 10, so it covers the app while the system splash hands over.
- `bd80382` `shared/src/commonMain/kotlin/com/metrolist/shared/ui/player/PlayerScreen.kt`.
  At the `OndaPlayerSurface(...)` call site (around line 930): added
  `artistId = currentSong?.artists?.firstOrNull()?.id` to `OndaPlayerState`, added
  `onArtistClick = { id -> if (id.isNotBlank()) onNavigateToArtist(id) }`, and replaced the empty
  `onShuffle = {}` / `onRepeat = {}` with `viewModel.toggleShuffle()` / `viewModel.cycleRepeatMode()`.
  This closed three reported items: artist tap, shuffle, repeat.
- `8a2f1c6` this file and `CHANGELOG.md`.

## Left to do, in order

1. **Player surface rebuild** — `shared/.../ui/player/PlayerScreen.kt` and `OndaPlayerSurface.kt`.
   Contained artwork card at its own aspect ratio; blurred darkened backdrop from the same bitmap;
   order artwork, title/artist with star and overflow, progress with elapsed and remaining, transport,
   volume slider, bottom icon row. Also move the lyrics and queue sheet hosts **above** the bare
   `return` that currently follows the Onda surface call, which is why those buttons look dead.
2. **Library page** — `androidApp/.../ui/screens/LibraryScreen.kt` plus the `MokaLibraryHeader` block
   injected by `.github/restyle/apply.py`. Remove the search field (state at ~line 236, rendered ~701),
   remove the counts (~554-559), reorder to Playlists / Artists / Albums / Songs / Downloaded with
   leading icon and trailing chevron, keep Recently Added below them, no See All anywhere, square
   tiles at the top.
3. **Floating bottom bar** — lives inside `androidApp/.../ui/MetrolistApp.kt` (3070 lines, patched by
   `.github/restyle/apply.py`, do not hand-edit). Inset capsule, radius = half height, 16dp side inset,
   64dp height, 8dp gap to the mini player, one icon family with filled active / outlined inactive.
4. **Pre-blurred artwork path** — helper that downscales and blurs the artwork once per track change
   and caches the bitmap; used behind the bar and mini player. No live RenderEffect.
5. **Frame meter** — debug-only Choreographer hook writing frame intervals, worst frames and a route
   label to `filesDir/crashes/frames.txt` so the in-app Crash logs button sends it.
6. **Springs** — shared spring specs (damping/stiffness per interaction), applied to press, sheet and
   page transitions.
7. **Haptics** — `LocalHapticFeedback` / `HapticFeedbackConstants` and API 31 predefined effects,
   respecting system settings.

## Working rules in force

Commit and tag before large changes. Every build must build, install and not regress. Test each
feature as it lands. Keep this file and `CHANGELOG.md` current. Never claim smoothness without a
measurement. Every build ships with a five minute device test script.

## Traps already found, do not rediscover

- A **mipmap** in `windowSplashScreenAnimatedIcon` produces an APK that Android refuses to install
  ("package appears to be invalid") while aapt2, apksigner, zipalign, dexdump and a zip audit all
  report it sound. Keep the splash icon a drawable and verify on the device.
- The player call site was passing `onShuffle = {}`, `onRepeat = {}` and no `artistId`, so three
  buttons were dead while looking wired. Check the call site, not the callback.
- Sheets composed **after** an early `return` never render. That is why Lyrics and Queue did nothing.
- `SongItem.duration` is in **seconds**. A millisecond value renders as 3333:20.
- `MetrolistApp.kt` is patched at build time by `.github/restyle/apply.py`; a patch is one-shot and
  the build commits the result back, so re-running a consumed patch is a no-op.
- CompositionLocals with no default (e.g. `LocalPlaylistAdder`) throw outside the app root.

## Build and release route

- Build: `.github/workflows/build-debug-apk.yml`, `workflow_dispatch`, versionCode = 156 + run number.
  Signs with `.github/debug-keystore.b64`, the same key every run, so builds install over each other.
- Artifact: release tag `debug-latest`, asset `metrolist-debug-b<N>.apk`.
- Other workflows: `relay-apk.yml` and `gather-apk.yml` fetch published assets and print sizes and
  hashes; `bisect-apk.yml` builds any commit with an injected versionCode; `fallback-apk.yml` builds an
  arm64-only variant.
- Delivery: the GitHub asset link works on his phone, but for a plain tap use a direct host link
  (litterbox, one hour). tmpfiles needs a tokenised `/dl/` path that expires, so avoid it.
- GitHub Actions was blocked for a day on the account's billing; the repository is now public and runs
  again. If a run fails in seconds with "recent account payments have failed", that is billing, not code.

## Tests run

None on a device. There is no Android device and no emulator available to this work. CI compiles and
runs unit tests. Any smoothness, haptic or frame claim must come from the person holding the phone.
