# Vision Quest

Vision Quest is a native Android launcher experiment and the first time-traveller in the Time Travelling project.

## Opening sequence
On launch, the app plays local video assets in this order:
1. `app/src/main/assets/videos/01-intro.mp4`
2. `app/src/main/assets/videos/02-who-am-i.mp4`

After the sequence, Vision Quest opens its home screen. The second source file currently needs to be re-uploaded: the Drive download returned an empty 0-byte MP4. Add the valid file at the path above and the player will include it automatically.

## Build
Open this project in Android Studio (or a compatible Gradle environment) and run the `app` configuration. JDK 17 and Android SDK 35 are configured.

## Android launcher role
The main activity is registered for both normal app launch and the Android HOME intent. Select Vision Quest as the Home app in Android settings to use it as the device launcher.
