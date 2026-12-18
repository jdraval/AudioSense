# AudioSense

Native Android starter project for an app-only audio player with device-aware sound profiles.

## Build
The GitHub Actions workflow decodes `AudioSense-source.zip.b64`, extracts the Android Studio project, and runs `assembleDebug`. The generated APK is uploaded as a workflow artifact.

## Scope and limitations
- Android output-device inventory is implemented through AudioManager callbacks.
- The starter includes a Compose UI, profile model, DataStore dependency, and Media3 playback boundary.
- Equalizer UI state is not yet connected to actual DSP/audio effects; playback controls are still a starter placeholder.
- Audio processing is app-only. It does not modify audio from other applications.
- Android usually identifies the USB-C DAC/adapter, not the analog 3.5 mm earphones attached to it.
