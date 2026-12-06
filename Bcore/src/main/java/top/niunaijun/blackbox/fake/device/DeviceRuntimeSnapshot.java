package top.niunaijun.blackbox.fake.device;

import android.content.Context;
import android.os.Build;
import android.provider.Settings;

/**
 * Captures values from the calling process. Call this from inside a BlackBox guest app
 * to inspect what that guest process can actually read; calling it in the host app
 * reports host values and is not a guest-runtime verification.
 */
public final class DeviceRuntimeSnapshot {
    public final String manufacturer;
    public final String brand;
    public final String model;
    public final String device;
    public final String product;
    public final String fingerprint;
    public final String androidId;
    public final int sdkInt;

    private DeviceRuntimeSnapshot(String manufacturer, String brand, String model,
                                  String device, String product, String fingerprint,
                                  String androidId, int sdkInt) {
        this.manufacturer = manufacturer;
        this.brand = brand;
        this.model = model;
        this.device = device;
        this.product = product;
        this.fingerprint = fingerprint;
        this.androidId = androidId;
        this.sdkInt = sdkInt;
    }

    public static DeviceRuntimeSnapshot capture(Context context) {
        String androidId = null;
        if (context != null) {
            try {
                androidId = Settings.Secure.getString(
                        context.getContentResolver(), Settings.Secure.ANDROID_ID);
            } catch (Throwable ignored) {
                // Keep null so diagnostics can report that this API was unavailable.
            }
        }
        return new DeviceRuntimeSnapshot(
                Build.MANUFACTURER,
                Build.BRAND,
                Build.MODEL,
                Build.DEVICE,
                Build.PRODUCT,
                Build.FINGERPRINT,
                androidId,
                Build.VERSION.SDK_INT
        );
    }

    /** Compares only the properties currently represented by DeviceSpoofProfile. */
    public boolean matches(DeviceSpoofProfile expected) {
        if (expected == null) return false;
        return same(manufacturer, expected.manufacturer)
                && same(brand, expected.brand)
                && same(model, expected.model)
                && same(device, expected.device)
                && same(product, expected.product)
                && same(fingerprint, expected.fingerprint)
                && same(androidId, expected.androidId);
    }

    private static boolean same(String actual, String expected) {
        return actual != null && expected != null && actual.equals(expected);
    }
}
