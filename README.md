# Media Link

**Developer:** Vera  
**Android application ID:** `com.media.downloader`  
**Technology:** Kotlin, Jetpack Compose, WorkManager

Media Link is an Android application for receiving, previewing, and saving publicly accessible media links from TikTok, YouTube, Instagram, and Facebook. Users can paste a link or share it from another app, inspect available media, and manage downloads in a local history.

## Features

- Android Share and Open with link handling.
- Link parsing and media preview.
- Video, audio, and image download flows.
- Multi-image selection and locally generated slideshow support.
- Download queue, progress notifications, cancellation, and retry.
- Resumable transfers and duplicate-download protection.
- Local download history and media actions.
- 30 language catalogs, including RTL support for Arabic, Hebrew, Persian, and Urdu.
- Light, dark, and system themes.
- Optional floating TikTok shortcut.
- Feedback flow and Google Play in-app update support.

## Supported sources

TikTok, YouTube, Instagram, and Facebook. Availability depends on public access and upstream platform behavior. Private, login-gated, age-restricted, and region-restricted content may not be downloadable.

## Build requirements

- JDK 17
- Android SDK platform 36
- Android Build Tools 36.0.0
- Gradle wrapper included in this repository

### Debug APK

Linux/macOS:
```bash
./gradlew :app:assembleDebug --no-daemon
```

Windows:
```powershell
.\gradlew.bat :app:assembleDebug --no-daemon
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

### Release APK

Configure your own signing key securely, then run:

```bash
./gradlew :app:assembleRelease
```

Never commit keystores, passwords, or local machine configuration.

## Application identity migration

This rebranded build uses the new application ID `com.media.downloader`. Android treats it as a separate app from earlier builds using a different application ID. Install it alongside the previous app first if you need to keep access to its local history; private app data is not automatically transferred between package IDs.

## Responsible use

Only download media that you own or have permission to save. Follow applicable copyright laws and the terms of the platforms involved. TikTok, YouTube, Instagram, and Facebook are trademarks of their respective owners. Media Link is not affiliated with or endorsed by those services.

## License and attribution

This project is distributed under the MIT License. The original copyright and license notice in [LICENSE](LICENSE) are retained. Third-party platform names and assets remain the property of their respective owners.
