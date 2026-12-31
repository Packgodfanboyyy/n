# Quest Link APK (Android Studio project)

Open this folder in Android Studio and let it sync.

## Status
- Pairing and connect use QuestAdbConnectionManager, an app subclass of AbsAdbConnectionManager.
- shell runs as "shell:<args>" through openStream(), per SERVICES.md. Output is read from openInputStream().
- Commands that are not "shell ..." are refused on the headset. The server allowlist still lists "devices", which has no meaning on-device. Remove it from ADB_ALLOWED_PREFIXES.

## Still blocking a successful build
- The package path for AbsAdbConnectionManager and AdbStream (TODO import in LibAdbLayer.kt).
- Certificate and private key generation in QuestAdbConnectionManager (sun-security-android is in the dependencies).
- Any other abstract methods AbsAdbConnectionManager requires.

## Unverified on Quest
- Whether wireless debugging pairing works when the app runs on the headset itself (127.0.0.1).
- The VR category needed to show the app in the Quest library.

## Versions to confirm in Android Studio
AGP 8.5.2, Kotlin 1.9.24, compileSdk 34, minSdk 30, targetSdk 32. Not compiled here.

## Security notes
- The device token is stored in plain SharedPreferences. Move it to encrypted storage before release.
- The server and APK allowlists must stay in sync.
