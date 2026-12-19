SONIX — Android Music Player

A modern, offline-first local music player for Android.

Features in this starter build

- Scan and display music files stored on the device.
- Support local audio files from internal storage and SD card.
- Play and pause music.
- Skip to the next or previous track.
- Display song titles and artist names.
- Search songs by title or artist.
- Audio playback progress bar with seek controls.
- Automatically play the next song when the current track finishes.
- Dark user interface with red accents.
- Request audio library permission when needed.
- No account or internet connection required.

Build APK

Open this folder in Android Studio (Hedgehog or newer), allow Gradle sync, then choose Build > Build Bundle(s) / APK(s) > Build APK(s).

The APK is normally created at "app/build/outputs/apk/debug/app-debug.apk".

Requirements: JDK 17+, Android SDK Platform 35, Android Gradle Plugin 8.7.3.

GitHub Actions

Push this project to a GitHub repository. The included workflow automatically builds a debug APK and attaches it to the workflow run as an artifact.

Open Actions, select Build SONIX APK, and download the "SONIX-debug-apk" artifact after a successful build.

Notes

- The app is designed to work offline.
- Music files remain in their original locations.
- The app does not upload, copy, or delete music files.
- Android audio permissions are required to access local music.
- Playback currently uses Android MediaPlayer.
- The app is independent and does not require another music streaming service.
- This is version 1.0 starter implementation; test on the target phone before relying on it as your primary music player.
