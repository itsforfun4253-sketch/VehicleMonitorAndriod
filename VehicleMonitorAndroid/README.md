# Vehicle Monitor (Android)

A simple Android app for the EEE400 GPS Vehicle Tracking and Camera Monitoring project.

## App flow
- Launch app: shows only the VEHICLE MONITOR home screen and CONNECT button.
- Tap CONNECT: opens the existing Raspberry Pi monitoring website inside the app.
- The Raspberry Pi website is responsible for showing the real camera stream and GPS map/data.
- Tap DISCONNECT: returns to the app home screen.

## Raspberry Pi URL
`https://raspberrypi.tailc34c91.ts.net/`

## Important network requirement
This address is a Tailscale hostname. The Android phone must have Tailscale installed,
be signed in to the same tailnet with permission to reach the Raspberry Pi, and have
internet access. A normal public internet connection alone may not be sufficient.

## Build an APK
### Option A: Android Studio
1. Install Android Studio and Android SDK Platform 35.
2. Open this folder as an existing Gradle project.
3. Let Android Studio sync the Gradle project.
4. Select Build > Build Bundle(s) / APK(s) > Build APK(s).
5. The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

### Option B: GitHub Actions
1. Create a GitHub repository and upload this project.
2. Push the files to the `main` branch.
3. Open the repository's Actions tab.
4. Run **Build Android APK** (or let the push trigger it).
5. Download the `VehicleMonitor-debug-apk` artifact from the workflow run.

## Technical note
The app embeds the existing monitoring webpage rather than guessing private API routes.
I could not verify the Tailscale-hosted page from this build environment, so the app
loads the provided URL directly. It does not fabricate GPS coordinates or camera footage.
If the website requires a browser-specific sign-in or Tailscale access, configure that
on the Android phone first.

## Package
`com.sayon.vehiclemonitor`
