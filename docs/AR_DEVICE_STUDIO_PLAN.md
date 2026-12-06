# AR Device Studio implementation plan

## Goal
Upgrade the existing BlackBox/VirtualApp fork with a premium device-profile workspace, 100+ curated device specifications, per-virtual-user profile assignment, session-scoped test Android IDs, and truthful runtime diagnostics.

## Platform and safety boundaries
This is a QA/compatibility testing feature. Do not add anti-detection, anti-fraud, integrity-check, or attestation bypasses. Do not claim the host Xiaomi has become another physical phone. Only report values actually virtualized inside the guest process. Hardware-backed attestation, host IMEI/serial, and unsupported system services remain host-only or unavailable.

## Phases
1. **Audit**: map current DeviceSpoofManager, DeviceBuildSpoofer, Android ID provider hooks, virtual user lifecycle, and UI entry points. Record gaps and establish build baseline.
2. **Session identity engine**: key all profile and generated test-ID state by virtual user/session ID; create a random 16-hex test ID for each newly created session; persist it across app/process restarts; allow explicit regeneration for only the selected session; ensure other sessions remain unchanged.
3. **Device catalog**: add a versioned offline catalog of 100+ curated device specifications grouped by manufacturer, Android generation, and form factor. Profiles must be internally coherent and carry source/version metadata. Catalog data is not a promise that every field is virtualized.
4. **Premium UI**: add AR-branded dashboard, search/filter categories, device detail preview, per-session profile assignment, custom profiles, favorites, import/export, and clear session status.
5. **Verified virtual properties**: connect only fields supported by existing BlackBox hooks; capture guest-process Build and Android ID values after guest startup; transfer a per-session report to host diagnostics through an app-private atomic file channel; compare configured fields with guest-observed values. Source implementation is present, but runtime verification remains pending until an APK is run.
6. **Automated testing and release**: test session isolation, persistence, regeneration, profile switching, report persistence, 100+ catalog integrity, and regression of install/launch/gallery/freeze/work-profile flows; run Gradle tests/build and smoke-test debug APK on ARM64.

## Acceptance criteria
- Selecting a profile for one virtual user does not change another user or the host device.
- A new virtual session receives a cryptographically random 64-bit/16-hex test Android ID where the Android ID hook supports it.
- The ID stays stable for that session across process restarts; regeneration is explicit and scoped to that session.
- Runtime diagnostics verify the guest-visible values rather than merely echoing saved preferences.
- The app clearly labels values that cannot be virtualized; no false "fully spoofed" status.
- Existing BlackBox features remain operational.


## Current branch status — Phase 4 source implementation

- Guest process applies the selected profile before guest providers and Application.onCreate().
- After Application.onCreate(), a guest-side snapshot is captured and stored in a per-user JSON report under the host app's private files directory. Writes use AtomicFile and a cross-process file lock.
- Host diagnostics reads the latest report when the screen resumes and displays configured versus guest-observed manufacturer, model, and Android ID, plus package/PID/SDK/capture time.
- The Settings provider wrapper intercepts only the settings provider's GET_secure/android_id request and resolves the current BlackBox virtual user ID.
- Profile changes clear the prior report. A new guest process also clears an older report before capturing a fresh one.
- Automated snapshot-comparison tests have been added, but no Gradle test/build or CI result has yet been confirmed. Xiaomi 12X / Android 13 runtime verification and multi-session restart testing remain outstanding.
