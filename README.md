# Box Movie — Android project

A local, offline-first personal movie library for Android.

## Features in this starter build
- Manual movie entry
- Pick a video from device storage / SD card using Android Storage Access Framework
- Optional poster image from gallery
- Store title, year, genre, rating and story locally
- Search saved movie titles
- Movie detail screen
- Launch the selected local video in the phone's external video player
- Persist document URI permissions and metadata locally

The app does not upload, copy, or delete the original video files. Removing a title from the library only removes its catalog entry.

## Build APK
Open this folder in Android Studio (Hedgehog or newer), allow Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**. The APK is normally created at `app/build/outputs/apk/debug/app-debug.apk`.

Requirements: JDK 17+, Android SDK Platform 35, Android Gradle Plugin 8.6.1.

## GitHub Actions
Push this project to a GitHub repository. The included workflow builds a debug APK and attaches it to the workflow run as an artifact.

## Notes
- The app needs no internet permission and is designed to work offline.
- Android may show a chooser if several video players are installed.
- Keep selected video and poster files in place. If a file is moved or its access is revoked, select it again.
- This is version 1.0 starter implementation; test on the target phone before relying on it as the only catalog copy.
