package top.niunaijun.blackbox.fake.device;

import android.content.Context;
import android.content.SharedPreferences;

import java.io.IOException;
import java.util.UUID;

/**
 * Explicit test-only identity fixtures for an app that integrates this kit.
 *
 * These values are ordinary app data. This class never changes Android system
 * identifiers, Build fields, Advertising ID, telephony identifiers, network
 * routing, or values visible to unrelated applications.
 */
public final class AppBehaviorTestKit {
    private static final String PREFS = "ar_app_behavior_test_fixtures";
    private final SharedPreferences preferences;

    public AppBehaviorTestKit(Context context) {
        if (context == null) throw new IllegalArgumentException("context is required");
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public synchronized TestIdentityProfile getOrCreateProfile(String profileId, String targetPackage) {
        validate(profileId, targetPackage);
        String prefix = prefix(profileId, targetPackage);
        String androidId = preferences.getString(prefix + "android_id", null);
        if (androidId == null) {
            androidId = randomHex16();
            preferences.edit()
                    .putString(prefix + "android_id", androidId)
                    .putString(prefix + "advertising_id", UUID.randomUUID().toString())
                    .putString(prefix + "imei", syntheticDigits(15))
                    .putString(prefix + "serial", "ARQA-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase())
                    .putString(prefix + "installation_id", UUID.randomUUID().toString())
                    .putString(prefix + "fingerprint", "arqa/test/" + safe(targetPackage) + ":1/QA/000000:userdebug/test-keys")
                    .putLong(prefix + "created_at", System.currentTimeMillis())
                    .commit();
        }
        return read(prefix, profileId, targetPackage);
    }

    public synchronized TestIdentityProfile regenerateProfile(String profileId, String targetPackage) {
        validate(profileId, targetPackage);
        String prefix = prefix(profileId, targetPackage);
        preferences.edit().remove(prefix + "android_id").remove(prefix + "advertising_id")
                .remove(prefix + "imei").remove(prefix + "serial")
                .remove(prefix + "installation_id").remove(prefix + "fingerprint")
                .remove(prefix + "created_at").commit();
        return getOrCreateProfile(profileId, targetPackage);
    }

    private TestIdentityProfile read(String prefix, String profileId, String targetPackage) {
        return new TestIdentityProfile(profileId, targetPackage,
                preferences.getString(prefix + "android_id", ""),
                preferences.getString(prefix + "advertising_id", ""),
                preferences.getString(prefix + "imei", ""),
                preferences.getString(prefix + "serial", ""),
                preferences.getString(prefix + "installation_id", ""),
                preferences.getString(prefix + "fingerprint", ""),
                preferences.getLong(prefix + "created_at", 0L));
    }

    private static String prefix(String profileId, String targetPackage) {
        return "profile_" + safe(profileId) + "_" + safe(targetPackage) + "_";
    }

    private static String safe(String value) {
        return value.replaceAll("[^A-Za-z0-9_.-]", "_");
    }

    private static void validate(String profileId, String targetPackage) {
        if (profileId == null || profileId.trim().isEmpty() || targetPackage == null
                || targetPackage.trim().isEmpty()) {
            throw new IllegalArgumentException("profileId and targetPackage are required");
        }
    }

    private static String randomHex16() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    private static String syntheticDigits(int length) {
        StringBuilder value = new StringBuilder(length);
        value.append('9');
        while (value.length() < length) value.append((int) (Math.random() * 10));
        return value.toString();
    }

    /** Test network behavior must be invoked by the target app's own request layer. */
    public static final class NetworkScenario {
        public enum Mode { NORMAL, OFFLINE, LATENCY, TIMEOUT }

        public final Mode mode;
        public final long delayMillis;

        public NetworkScenario(Mode mode, long delayMillis) {
            this.mode = mode == null ? Mode.NORMAL : mode;
            this.delayMillis = Math.max(0L, Math.min(delayMillis, 30000L));
        }

        /** Call on a worker thread immediately before the app's own test request. */
        public void beforeRequest() throws IOException, InterruptedException {
            if (mode == Mode.OFFLINE) throw new IOException("AR QA simulated offline condition");
            if (mode == Mode.TIMEOUT) throw new IOException("AR QA simulated request timeout");
            if (mode == Mode.LATENCY && delayMillis > 0L) Thread.sleep(delayMillis);
        }
    }
}
