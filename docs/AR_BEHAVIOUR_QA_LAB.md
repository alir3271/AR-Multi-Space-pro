# AR Behaviour QA Lab

## Scope

The Behaviour QA Lab adds app-scoped test fixtures and local scenario data without changing the Android host device or impersonating other applications.

The existing curated device catalogue remains intact: **379 model entries** are present on `feature/ar-device-studio`.

## Added components

- `AppBehaviorTestKit`: persistent synthetic identity fixtures, namespaced by profile ID and target package.
- `TestIdentityProfile`: returns synthetic Android ID, Advertising ID, IMEI, serial, installation ID and fingerprint values as ordinary app data.
- `NetworkScenario`: explicit NORMAL, OFFLINE, LATENCY and TIMEOUT hooks. The target app must call `beforeRequest()` from its own request layer on a worker thread.
- `AccountActivitySimulator`: generates local synthetic multi-account event traces for backend rule QA. It does not register accounts, authenticate, or send traffic.
- `AppBehaviorLabActivity`: UI to create/load a persistent fixture, run a network hook and export a local synthetic activity report.

## Integration example for an owned app

```java
AppBehaviorTestKit kit = new AppBehaviorTestKit(context);
TestIdentityProfile fixture =
    kit.getOrCreateProfile("staging-user-a", BuildConfig.APPLICATION_ID);

// In the app's own debug/test identity repository only:
String testInstallId = fixture.installationId;
String testAdvertisingId = fixture.advertisingId;

// Before the app's own staging request, from a background executor:
AppBehaviorTestKit.NetworkScenario scenario =
    new AppBehaviorTestKit.NetworkScenario(
        AppBehaviorTestKit.NetworkScenario.Mode.LATENCY, 1500L);
scenario.beforeRequest();
```

The fixture must be injected into the owned app's own repository or API client. Do not write these values to Android system settings or use them to alter unrelated apps.

## Honest platform boundaries

- Synthetic Android ID, Advertising ID, IMEI, serial and fingerprint values are test fixtures only. They are not OS-level identifiers and do not alter telephony, Google Advertising ID, Build properties, or hardware.
- Network scenarios are request-layer test hooks. They do not change the device IP, VPN, DNS, proxy, or other applications' traffic.
- Account scenarios are local JSON event traces. They do not create real social accounts or send automated activity to a live service.
- Existing virtual device-profile support remains a separate compatibility feature. Its guest runtime report is not hardware attestation and does not establish that a physical device has changed.

## Play Integrity and backend risk verification

Play Integrity must use Google's official Play Integrity API from the app being tested and verify the returned token on that app owner's backend. AR Hide Me cannot truthfully collect a target app's verdict from outside that app, and a locally generated verdict is not valid.

The real integration is **not configured** until the owner supplies:
1. The Google Cloud project number enabled for Play Integrity.
2. A staging HTTPS endpoint that accepts the integrity token and performs server-side verification.
3. The expected package/signing configuration for the app under test.

Do not commit service-account keys, API secrets, or private signing material. No verdict is fabricated by this project.

Backend device association and risk decisions also belong on the owner's server. The local exported JSON is a QA fixture/report, not a server-side fraud verdict.

## Verification checklist

- Run `./gradlew testDebugUnitTest assembleDebug`.
- Install the generated debug APK on the Xiaomi 12X / Android 13.
- Create two virtual sessions and verify existing profile/Android ID isolation.
- In an owned test app, integrate `AppBehaviorTestKit` and verify fixture persistence after process restart.
- Verify the network hook is called only by the app's own test request layer.
- Send synthetic JSON reports only to a staging backend explicitly configured by the owner.
- Complete Play Integrity tests only after server-side token verification is configured.
