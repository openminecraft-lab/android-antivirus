# Sentinel for Android

Sentinel is a privacy-first Android security dashboard. Its first release audits installed apps for sensitive permissions granted by the user and helps surface apps worth reviewing. The scan runs on-device; app names and permission findings are not uploaded.

## What this MVP does

- Lists installed third-party apps visible to the app.
- Checks which dangerous Android permissions each app currently has granted.
- Groups findings by privacy exposure and explains the permissions behind each result.
- Provides a one-tap refresh and an honest summary of the scan.

## Important limitations

This is a permission-audit MVP, **not a malware scanner**. It does not inspect other apps' private files, analyze APKs, block threats, or remove apps. A permission finding is not evidence that an app is malicious. Android's sandbox prevents ordinary apps from performing many antivirus functions; real malware detection requires a maintained threat-intelligence source and careful platform-approved integration.

The app requests `QUERY_ALL_PACKAGES` so it can audit the installed-app inventory. Google Play restricts this permission; publishing on Play requires eligibility and approval. Do not remove the disclosure or use the permission outside the stated security purpose.

## Build

Open this project in the latest stable Android Studio, or run:

```sh
./gradlew testDebugUnitTest assembleDebug
```

Requirements: JDK 17 and Android SDK Platform 35 (the Android Gradle Plugin downloads build tooling through Gradle).

## Privacy

The app performs the audit locally. It does not request network access, create an account, or transmit scan results.
