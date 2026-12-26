# Changelog

Newest first. Each entry says what changed and how it was checked.

## Unreleased, milestone A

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
