# Carbot remote

Source for two experimental replacements for the discontinued Desk Pets Carbot remote:

- [Android app](modern/README.md): plays Carbot command WAVs through the original audio/IR dongle. Setup is portrait; the gamepad is landscape. The user confirmed driving works on a Pixel 9a.
- [Flipper Zero app](flipper/README.md): replays a user-captured IR signal set. The app builds, but its replay has not yet been confirmed on a physical Flipper and car.

See [IR analysis](IR_ANALYSIS.md) for what the capture shows and its measurement limits. The Android audio command set and the Flipper IR capture are separate sources of evidence.

## Build Android

Install a compatible JDK (17 through 25) and Android SDK Platform 36. The Gradle wrapper downloads Gradle 9.6.0 and the Android Gradle plugin as needed.

The 72 Carbot WAVs and the car image came from the original APK and are intentionally absent from this repository. Place your own copy of `DeskPets2014_1.91_apkcombo.com.apk` in this directory, then run:

```sh
python3 modern/tools/extract_assets.py
cd modern
./gradlew assembleDebug
```

Set `ANDROID_HOME` or `ANDROID_SDK_ROOT` if Gradle cannot find your SDK. The APK appears at `modern/app/build/outputs/apk/debug/app-debug.apk`; install it with `adb install -r modern/app/build/outputs/apk/debug/app-debug.apk` from the repository root. The extraction script reads only the APK's Carbot WAVs and one image into `modern/app/src/main/assets/`.

## Build Flipper Zero

The repository includes [`Carbot_Deskpet.ir`](Carbot_Deskpet.ir), the captured timings, and the generated C header. Install [uFBT](https://github.com/flipperdevices/flipperzero-ufbt), then run:

```sh
cd flipper
python3 tools/compile_capture.py
ufbt
```

The ready-built [`deskpets_remote.fap`](flipper/dist/deskpets_remote.fap) is included. Copy it to `SD Card/apps/Infrared/` on the Flipper. See the [Flipper instructions](flipper/README.md) for controls and the separate Saved Remotes `.ir` file. Rebuild the FAP if your firmware uses a different SDK API.

## Publishing and rights

The original APK, historical `Sourcecode/`, extracted WAVs, car image, Android APK, and other Flipper build files are ignored by Git. The compiled Flipper FAP, new app icon source, and generated mipmaps are included. The original 1.83 source says it is GPLv3; this repository does not include or relicense that source. Before publishing publicly, the owner should choose a license for the new code and confirm they can publish the captured IR data and the new icon. No license is granted for the original game's artwork or audio.
