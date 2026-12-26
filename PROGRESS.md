# MOKA progress

Current milestone: A, the hotfix build requested on 26 Dec.

## State of the code on main

Verified in the repository, not assumed:

- Splash: `values-v31/themes.xml` uses `@drawable/ic_launcher_foreground` (a drawable, not a mipmap).
  A mipmap reference there produced an APK that Android refused to install while aapt2, apksigner,
  zipalign and dexdump all reported it sound. The system splash icon must stay a drawable.
- In-app launch screen: `MokaLaunch.kt`, lockup drawn with `ContentScale.Fit` at 62% width, 24dp side
  padding, black, 650ms hold and 240ms fade. Mounted in `MainActivity.showContent` at zIndex 10.
- Player call site (`PlayerScreen.kt`): `artistId`, `onArtistClick`, `onShuffle` and `onRepeat` are now
  passed. Before this, shuffle and repeat were empty lambdas and the artist name had no id, so all
  three were dead. This closes artist tap, shuffle and repeat.

## Not yet in the code

- Player surface rebuild: contained artwork, blurred backdrop, reference layout order, volume row,
  bottom icon row, and the sheet host moved above the early return that currently hides lyrics and queue.
- Library page: tiles, then Playlists / Artists / Albums / Songs / Downloaded, then Recently Added,
  no search field and no See All.
- Floating capsule bottom bar with blur and one icon family.
- Frame meter writing to the crash folder, so frame numbers come from the device.
- Springs, haptics, and the cheap pre-blurred artwork path for the bar and mini player.

## Tests run

None on a device. There is no Android device and no emulator available here, so nothing in this file
is a device result. Compile and unit tests run only through CI.

## Open problems

- Lyrics and Queue are built behind an early return in `PlayerScreen.kt` and never render.
- No frame numbers exist for this app on his phone yet.

## How to continue

Read this file first, then `CHANGELOG.md`. The next unit of work is the player surface rebuild,
because it closes three of the six reported items at once.
