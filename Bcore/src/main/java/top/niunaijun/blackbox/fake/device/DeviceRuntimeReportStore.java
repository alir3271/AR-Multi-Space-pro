package top.niunaijun.blackbox.fake.device;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import top.niunaijun.blackbox.BlackBoxCore;

/**
 * Local, app-private report channel from BlackBox guest processes to the host UI.
 *
 * Reports contain only runtime properties needed by the compatibility diagnostics.
 * They are scoped by virtual user ID and are never uploaded or broadcast externally.
 */
public final class DeviceRuntimeReportStore {
    private static final String PREFS_NAME = "DeviceRuntimeReports";
    private static final String PREFIX = "guest_";

    private DeviceRuntimeReportStore() {
    }

    private static SharedPreferences preferences() {
        Context hostContext = BlackBoxCore.getContext();
        return hostContext.getSharedPreferences(
                PREFS_NAME, Context.MODE_PRIVATE | Context.MODE_MULTI_PROCESS);
    }

    public static boolean recordGuestSnapshot(int userId, String packageName,
                                              String processName, int pid,
                                              DeviceRuntimeSnapshot snapshot) {
        if (userId < 0 || TextUtils.isEmpty(packageName) || snapshot == null) {
            return false;
        }
        String key = PREFIX + userId + "_";
        SharedPreferences.Editor editor = preferences().edit()
                .putString(key + "package", packageName)
                .putString(key + "process", processName == null ? "" : processName)
                .putInt(key + "pid", pid)
                .putLong(key + "captured_at", System.currentTimeMillis())
                .putString(key + "manufacturer", snapshot.manufacturer)
                .putString(key + "brand", snapshot.brand)
                .putString(key + "model", snapshot.model)
                .putString(key + "device", snapshot.device)
                .putString(key + "product", snapshot.product)
                .putString(key + "fingerprint", snapshot.fingerprint)
                .putString(key + "android_id", snapshot.androidId)
                .putInt(key + "sdk", snapshot.sdkInt);
        return editor.commit();
    }

    public static DeviceRuntimeReport getLatestReport(int userId) {
        if (userId < 0) return null;
        SharedPreferences prefs = preferences();
        String key = PREFIX + userId + "_";
        long capturedAt = prefs.getLong(key + "captured_at", 0L);
        String packageName = prefs.getString(key + "package", null);
        if (capturedAt <= 0L || TextUtils.isEmpty(packageName)) return null;

        DeviceRuntimeSnapshot snapshot = DeviceRuntimeSnapshot.fromValues(
                prefs.getString(key + "manufacturer", null),
                prefs.getString(key + "brand", null),
                prefs.getString(key + "model", null),
                prefs.getString(key + "device", null),
                prefs.getString(key + "product", null),
                prefs.getString(key + "fingerprint", null),
                prefs.getString(key + "android_id", null),
                prefs.getInt(key + "sdk", 0)
        );
        return new DeviceRuntimeReport(
                userId,
                packageName,
                prefs.getString(key + "process", ""),
                prefs.getInt(key + "pid", -1),
                capturedAt,
                snapshot
        );
    }

    public static void clearReport(int userId) {
        if (userId < 0) return;
        String key = PREFIX + userId + "_";
        preferences().edit()
                .remove(key + "package")
                .remove(key + "process")
                .remove(key + "pid")
                .remove(key + "captured_at")
                .remove(key + "manufacturer")
                .remove(key + "brand")
                .remove(key + "model")
                .remove(key + "device")
                .remove(key + "product")
                .remove(key + "fingerprint")
                .remove(key + "android_id")
                .remove(key + "sdk")
                .commit();
    }
}
