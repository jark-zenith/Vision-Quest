# Vision Quest

Vision Quest is the adaptive AI launcher and experimental client paired with the [Time Travel Lab](https://github.com/jark-zenith/time-travel-lab).

## Two experiences, one identity

- **Desktop / laptop:** a responsive web companion workspace with Vision, the app library, Time Travel Lab, experiments, memory, mission control and settings.
- **Android phone:** a native Android HOME launcher. It discovers launchable apps installed on the device through Android's package manager and opens them directly. It also provides native settings access and Vision Quest modules.

## Opening identity sequence

On a fresh launch, Vision Quest plays the supplied videos in this exact order:

1. `app/src/main/assets/videos/01-intro.mp4`
2. `app/src/main/assets/videos/02-who-am-i.mp4`

The native Android app plays these bundled assets before revealing the launcher. The web companion streams the same committed assets from the public repository. Web browsers may initially mute autoplay; the intro surface provides an enable-sound control and a skip control.

## Current implementation boundaries

- The web interface is a responsive companion UI, not an Android package launcher. A browser cannot enumerate or launch arbitrary installed Android applications.
- The native Android app is the actual phone launcher and queries Android's launcher activities to populate the installed-app grid.
- Vision AI replies, Time Lab synchronisation, cross-device memory and experiment persistence are not yet connected to production services. Demo interactions are labelled as such.
- Android app visibility and launch behavior are governed by Android OS version and user/device policy. Vision Quest only launches apps that Android exposes as launchable.
- Selecting Vision Quest as the device's Home app is done in Android system Home-app settings.

## Development

The Android project uses Kotlin and Gradle. GitHub Actions builds a debug APK and verifies that both opening video assets are present.
