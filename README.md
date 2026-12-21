# খরচ

The expense tracker is a static web app. Publish the repository root over HTTPS
(for example, with GitHub Pages) to use it as an installable PWA. Expense data is
stored locally on the device, with CSV export available from the backup section.

## Android APK

The Android wrapper packages the web app and its logo, so it works offline and
keeps its data on the device. CSV export opens the Android file picker. Build a
debug APK with JDK 17, Android SDK 35, and Gradle 8.9:

```sh
gradle -p android assembleDebug
```

The APK is written to
`android/app/build/outputs/apk/debug/app-debug.apk`. The **Build Android APK**
GitHub Actions workflow builds it on pushes, pull requests, or manual dispatch
and publishes it as the `khoroch-android-apk` workflow artifact.
