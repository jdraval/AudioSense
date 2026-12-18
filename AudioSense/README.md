# AudioSense

A native Android audio-output monitor built with Kotlin and Jetpack Compose.

- Lists audio output devices Android exposes.
- Identifies speaker, earpiece, wired, Bluetooth, USB and HDMI outputs.
- Refreshes when devices connect or disconnect.
- Requires no network permission.

Build with JDK 17 and Gradle 8.9: `gradle assembleDebug`.

APK: `app/build/outputs/apk/debug/app-debug.apk`.

Android does not expose the exact active output route of every other app to ordinary applications.
