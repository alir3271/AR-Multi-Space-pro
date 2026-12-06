# Phase 0 — Existing Device Spoofing audit

Audited on the `feature/ar-device-studio` branch against the existing BlackBox fork.

## Confirmed implementation

- Host UI entry point: `DeviceSpoofingActivity`.
- Current UI is a basic form with manufacturer, model, Android ID, Save, Reset, and a Samsung preset.
- The screen resolves the active BlackBox virtual user through `currentUserID()`.
- `DeviceSpoofManager` persists manufacturer, brand, model, device, product, fingerprint, serial, and Android ID in SharedPreferences, with keys suffixed by virtual user ID.
- `applyToCurrentProcess(userId)` applies Build fields through `DeviceBuildSpoofer` and native properties through `NativeCore.setDeviceSpoof`.
- `getAndroidIdForCurrentUser()` resolves the current BlackBox user via `BActivityThread.getUserId()` and reads that user's profile.
- Existing profile defaults and the Samsung preset used deterministic MD5-derived Android IDs before Phase 1 changes.

## Phase 1 changes now on this branch

- Replaced deterministic generated Android IDs with 8-byte SecureRandom values rendered as 16 lowercase hexadecimal characters.
- First profile read creates and persists an ID for that virtual user; later reads reuse it.
- Added `regenerateAndroidId(userId)`, scoped to the selected virtual user.
- Added a UI action to regenerate the current virtual profile's test ID.
- Resetting a profile clears its saved ID; the next profile read creates a new one.

## Important verification still required

- Trace every Android ID read path (including Settings.Secure provider hooks) to confirm guest apps receive this manager value consistently.
- Confirm profile application timing relative to guest process creation and native property initialization.
- Confirm BlackBox user IDs are never reused in a way that could inherit an old profile after a user is deleted/recreated.
- Add unit/instrumentation tests for isolation, persistence, regeneration, and process restart.
- Run Gradle build and physical-device smoke tests; no APK or runtime verification is claimed yet.

## Known limits

The current engine virtualizes a subset of process-visible Build fields and the Android ID path. It does not transform the physical host device, hardware-backed attestation, or all device-specific services. The product diagnostics must expose this distinction honestly.
