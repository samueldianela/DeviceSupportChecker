# Galaxy Support Checker

[![Build](https://github.com/samueldianela/DeviceSupportChecker/actions/workflows/build.yml/badge.svg)](https://github.com/samueldianela/DeviceSupportChecker/actions)

A One UI-styled Android app that tells you whether your Samsung Galaxy is named in community root-support requests. It reads device identifiers through root and matches them against real issue reports from the Root-My-Galaxy project.

> A match means somebody requested support for that device family. It does **not** mean root is confirmed on your exact firmware, kernel or security patch.

## Features

- Reads model, product name, firmware build, One UI version, Android SDK, security patch, bootloader binary, kernel and region.
- Detects Magisk, KernelSU, KernelSU Next and APatch.
- Matches 15 device families from the Root-My-Galaxy issue tracker and shows the issue number.
- Copies a complete report, including issue links, to the clipboard.
- Works partially without root; full details require a root grant.
- No `INTERNET` permission, no analytics, no account, no telemetry.
- Dark, rounded One UI-inspired interface ported from DirtyFrag, with the Inter variable font.

## Why it exists

Most requests in the reference project are variations of "please add support for my model": S23 Ultra, S23, S25 FE, Tab A9+, S24, S24 Ultra, A55, A06 5G, S21+, S10e, Tab S10 FE, A25 5G, A36 5G and Fold 7. This app turns those scattered requests into a quick on-device lookup so you can see whether your device has been asked about before opening a new issue.

## Get the APK

1. Open the **Actions** tab and select **Build Device Support Checker APK**.
2. Open the latest successful run and download the `device-support-checker-debug` artifact.
3. Unzip it and install `app-debug.apk` on your phone, allowing installation from unknown sources.

You can also press **Run workflow** to trigger a fresh build at any time.

## Build locally

```sh
git clone https://github.com/samueldianela/DeviceSupportChecker.git
cd DeviceSupportChecker
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. The Android Studio project uses AGP 8.6.1 with Gradle 8.7 and `compileSdk 35`; no third-party runtime dependencies are required.

## Privacy and safety

The app only reads system properties through a root shell. It does not run an exploit, modify partitions, install modules or contact a server. Root access is optional and is only used to enrich the report.

## Credits

- Device request data comes from [BuSung-dev/Root-My-Galaxy](https://github.com/BuSung-dev/Root-My-Galaxy).
- The visual theme resources were ported from [mitschud/DirtyFrag](https://github.com/mitschud/DirtyFrag) under GPL-2.0.
- The bundled Inter font is by rsms/inter and licensed under the SIL Open Font License 1.1.

See `LICENSE` and `NOTICE` for license details.
