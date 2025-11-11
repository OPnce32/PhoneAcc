# PhoneAcc Skeleton

This project wires together a modular Android automation assistant using Jetpack Compose. The current state provides a working end-to-end skeleton:

- Modular Gradle setup with core, domain, data, feature, and service layers.
- Accessibility executor capable of handling a subset of Android Action Language (AAL) steps.
- Voice recognition pipeline powered by the built-in `SpeechRecognizer` with automatic stop on silence.
- Natural language parser that recognises a handful of Russian commands and converts them to AAL instructions.
- Overlay foreground service hosting a floating microphone shortcut.
- Compose-first home screen that can request microphone permission, start/stop listening, and send recognised commands to the executor.

## Running

1. Import the project into Android Studio Hedgehog (or newer).
2. Build and install the `app` module on a device running Android 8.0+.
3. Grant the following permissions from system settings when prompted:
   - Accessibility service access for **PhoneAccService**.
   - Display over other apps (overlay) permission.
   - Microphone access (requested in-app).
4. Launch the app, tap the microphone button to start voice recognition, and issue commands such as "Открой YouTube".

This codebase is intentionally lightweight to act as a starting point for further feature development (onboarding, advanced scenarios, OCR fallback, diagnostics overlay, etc.).
