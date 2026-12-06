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


## Phase 2 — Device catalog and per-session assignment

Implemented on this branch:

- Added a 106-entry curated model-name catalog across major Android OEM brands.
- Added immutable `DeviceCatalogEntry` records with stable catalog IDs and category labels.
- Added a catalog picker to the existing device settings screen.
- Catalog assignment is stored under the selected BlackBox virtual user ID, so choosing a model in one session does not overwrite another session's selection.
- The selected catalog ID can be read back with `getSelectedCatalogId(userId)`; manual custom-profile save and reset clear the catalog marker.
- Added a JUnit catalog test for minimum entry count, required fields, and unique IDs.

Scope is intentionally model-only at this milestone: catalog assignment changes manufacturer, brand, and model. It does not fabricate or silently replace build fingerprints, serials, SoC, display, camera, sensor, or other firmware/hardware properties. Catalog records are curated model labels, not yet a verified firmware-profile dataset. Premium search/filter UI, provenance-backed build-property packs, session diagnostics, and runtime verification remain later milestones.

## Phase 2 verification status

- Source-level catalog count: 106 entries.
- Unit test added but not executed in this environment.
- Android build, guest-process visibility, persistence across a real process restart, and multi-session isolation still require CI/device verification.


## Phase 3 — Searchable catalog and diagnostics foundation

Implemented on this branch:

- Replaced the static all-items chooser with a searchable catalog dialog.
- Added independent brand and category filters plus live result counts.
- Added a session diagnostics card showing the selected profile source, configured manufacturer/model, session test ID, exact model-only coverage, and explicit guest-runtime status.
- Added `DeviceRuntimeSnapshot.capture(context)` in Bcore. It captures Build manufacturer/brand/model/device/product/fingerprint, SDK level, and the Android ID as observed by the calling process. It can compare those values against a requested profile.
- The snapshot API documents an important boundary: it must be called from inside a guest app to measure guest-visible values. Calling it from the host UI only reports host values.
- The UI deliberately says runtime verification is pending until a guest-process probe actually reports its snapshot. Catalog assignment clears stale device/product/fingerprint/serial overrides and avoids passing empty or fabricated firmware values into the native spoof layer. It does not mark a profile as verified merely because preferences were saved.

## Remaining for runtime verification

- Build and run the project; no CI workflow was triggered for the latest commits at the time of this update.
- Add a small QA probe APK or equivalent guest-side test harness that calls `DeviceRuntimeSnapshot.capture(context)` inside a BlackBox virtual app and safely returns the result to the host diagnostics screen.
- Verify Settings.Secure.ANDROID_ID hook behavior and process initialization order on a real Xiaomi 12X (Android 13).
- Verify separate virtual user IDs retain isolated profiles across app/process restarts.
- The current catalog remains model-only and is not a complete verified firmware catalog.


## Phase 4 — Guest runtime probe and local report channel

Implemented on the development branch:

- The BlackBox guest process now applies the selected session profile before guest content providers and the guest Application.onCreate() are initialized.
- After guest Application.onCreate(), the guest process captures Build manufacturer, brand, model, device, product, fingerprint, SDK level, and Settings.Secure.ANDROID_ID from its own process context.
- A per-virtual-user report is written to the host app's private files directory using an atomic file replacement and a cross-process file lock. No network upload or external broadcast is used.
- The host diagnostics screen reads the report on resume and shows the source guest package, PID, capture time, and whether configured profile fields match.
- Changing, regenerating, resetting, or reassigning a profile clears its previous report so an old snapshot is not shown as current.
- Model-only catalog profiles compare only configured fields. Empty device/product/fingerprint values are treated as not configured, not as a verified transformation.
- Added unit tests for model-only comparison, configured-field mismatch, and missing actual values.
- Settings provider interception now routes the Settings.Secure GET_secure/android_id provider call to the current BlackBox user's persisted test ID. This is a source-level implementation and still requires runtime validation on Android 13.

## Phase 4 verification status and limitations

- The guest report path is implemented in source, but has not yet been exercised by a built APK or a running guest app. Runtime status must remain Pending until a report is received on-device.
- The Settings provider call signature can vary by Android release/OEM. The interception is deliberately limited to the settings provider's GET_secure/android_id request; it still needs Xiaomi 12X / Android 13 verification.
- The profile application timing, report persistence across process restart, and multi-session isolation have not been device-tested.
- Gradle build and automated tests have not been run successfully in this work session. No APK or passing CI result is claimed.
- This mechanism reports process-visible software properties only. It does not change physical hardware, hardware-backed identifiers, attestation, or Play Integrity results.


## Android CI workflow

- Added `.github/workflows/android-ci.yml` on `feature/ar-device-studio`.
- It provisions Temurin Java 21, Android SDK 35, build-tools 35.0.0, and NDK 29.0.13846066, then runs `testDebugUnitTest assembleDebug` and uploads debug APKs on success.
- The workflow file is committed, but GitHub has not yet reported a run for its introducing commit. Build and test status therefore remain unverified.
