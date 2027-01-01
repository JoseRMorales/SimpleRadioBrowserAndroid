# Simple Radio Browser for Android

Internet radio for large landscape screens, such as the ones in cars. It is the Android version of
[radio.josermorales.dev](https://radio.josermorales.dev) ([source](https://github.com/JoseRMorales/SimpleRadioBrowser)).

Stations come from [Radio Browser](https://www.radio-browser.info), a free catalogue kept by volunteers. For now the app
lists the stations from Spain. It is available in English and Spanish.

Some stations have no logo there, or only a tiny one. `logos/es.json` links to better ones, and the app downloads it with
the stations. The logos belong to their stations; this repository only keeps the links.

## Features

- Big buttons and a player that never moves.
- Favourites, recent stations, genres and search.
- Plays in the background, with media buttons for play, pause, previous and next.
- Reconnects by itself after losing the network, and tries other addresses of the same station.
- Looks for new versions and installs them from the settings, or leaves them in the downloads if the device does not
  allow it.
- No accounts, ads or tracking.

## Build

You need JDK 21 and the Android SDK (platform 37.1). The app runs on Android 7.0 or later.

```sh
./gradlew assembleDebug
./gradlew check
```

The first command builds the app in `app/build/outputs/apk/debug`. The second one runs the format checks, Lint and tests.

`./gradlew assembleRelease` leaves the APK unsigned unless it receives `-PreleaseSigningFile=<path>`, a properties file
with `storeFile`, `storePassword`, `keyAlias` and `keyPassword`.

`scripts/prepare-release.sh <path>` takes the same file and leaves in `build/release` the two files of a GitHub release:
the signed APK and `latest.json`, which tells the app that there is a new version.

## Built with

Kotlin, Jetpack Compose, Media3, OkHttp, Coil and DataStore.

## License

[MIT](LICENSE)
