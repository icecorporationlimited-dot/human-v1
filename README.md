# HUMAN V1.0 – Screen Vision prototype

This is a minimal Android/Kotlin prototype for user-authorized screen capture.
It does not control Minecraft or upload frames to a server.

## Build using GitHub Actions (no PC required)
1. Create a GitHub account and a new empty repository named `human-v1`.
2. Upload the contents of this project ZIP to the repository root (keep `.github`).
3. Open the repository's Actions tab and allow Actions if asked.
4. Select `Build HUMAN APK` and press `Run workflow`.
5. Open the completed workflow run, download artifact `HUMAN-V1-debug`.
6. Extract `app-debug.apk` on Phone 2 and install it. If Android asks, allow
   installation from the browser/file manager you used.
7. Open HUMAN Controller, tap Start Screen Capture, approve Android's capture
   prompt, then switch to Minecraft. Return to HUMAN to see the latest frame.
8. Return to HUMAN Controller: it displays the last locally saved frame and stops capture. Tap Start Screen Capture again to start a new session.

## Build requirements
- Android Gradle Plugin 8.6.1
- Gradle 8.7
- JDK 17
- compileSdk 35, targetSdk 34, minSdk 23

## Notes
- Android 14 requires a foreground service with the `mediaProjection` type.
- Android shows a system capture indicator/notification while capture is active.
- The app samples at about one frame per second to limit load and saves only the latest JPEG in its private app cache. When you return from Minecraft, it displays that last frame and stops the session.
- This prototype is a first engineering milestone. It has not been tested on
  your specific Galaxy A14 5G hardware. If it fails, share the exact error.
- The current app captures the full display, not only Minecraft. Close private
  apps/notifications before granting capture, and stop capture when done.
- No screenshots leave the device in this version. The preview is a last-frame snapshot, not a live floating overlay or AI stream.
