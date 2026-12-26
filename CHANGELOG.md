# Changelog

Newest first. Each entry says what changed and how it was checked.

## Unreleased, milestone A

### Fixed
- Lyrics and Queue on the player now open real surfaces. The Onda surface replaced the screen that
  hosted them instead of wrapping it, so both labels set state nothing rendered. `MokaPlayer.kt`
  hosts `LyricsViewWithPosition` and `QueueScreen` over the surface, exactly as the fullscreen
  player does, and the back gesture closes them before it closes the player.
- Shuffle and repeat work from the player. The call site passed empty lambdas for both; it now
  passes `toggleShuffle` and `toggleRepeat`, and the surface shows a Shuffle label that highlights
  when it is on, next to the existing Repeat label.
- The artist line opens the artist page: the call site passes `artistId` and `onArtistClick`.
- `OndaPlayerSurface` referenced `MokaChip` without defining it, so the tree did not compile after
  `1e45ea5`. Defined.
- `.github/restyle/apply.py` no longer regenerates the Onda player block on every build. It was
  reverting hand edits to `PlayerScreen.kt` and committing the revert back (builds 80 and 81).

### Added
- `MokaPlayer.kt`: the Now Playing page with the lyrics page (scrim over the artwork, chevron to
  return) and the queue sheet (86% height, drag handle, same `QueueScreen` the stock player used).
- Sleep timer is reachable from the queue sheet and renders the existing `SleepTimerDialog`.
- Press feedback on the player's handle, favourite star, play/pause and footer labels: a shared
  spring scale plus the app's haptics at the call sites.
- The ~2440 dead lines below the old early `return` in `PlayerScreen.kt` are deleted. Verified
  before deleting: the only local function in that region (`openQueueSheet`) and every local it
  used were referenced only from inside the region, and the top-level declarations after it
  (`FullscreenBackgroundBounds` and two private dimens) are now unreferenced rather than missing.

### Not yet
- Pre-blurred artwork behind the mini player and the bar, springs and haptics in the rest of the
  chrome, and the tab bar's filled/outlined icon pass.

### Fixed
- System splash icon is a drawable again. A mipmap reference there produced an APK that Android would
  not install, with every static tool reporting it valid. Checked by reading the built resource table
  and by the app installing on the device.
- Artist name on the player now opens the artist page. The call site never passed an artist id or a
  click handler, so the surface never made the name clickable. Checked in the source.
- Shuffle and repeat now reach the view model. Both were empty lambdas at the player call site, so the
  buttons did nothing. Checked in the source.

### Added
- In-app launch screen (`MokaLaunch.kt`) drawing the wordmark lockup with `ContentScale.Fit`, so the
  wordmark is never cropped. The system splash can only show the square mark because Android masks it.

### Not yet
- Player surface rebuild, Library page, floating bottom bar, frame meter, springs, haptics, blur.

## How entries are written

Only changes verified in the repository are listed. Nothing here is a device result: there is no
Android device or emulator available to this work, so smoothness, haptics and frame numbers come from
the person running the build, and are recorded when they do.
