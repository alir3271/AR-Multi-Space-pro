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

    public static DeviceRuntimeSnapshot fromValues(String manufacturer, String brand, String model,
                                                    String device, String product, String fingerprint,
                                                    String androidId, int sdkInt) {
        return new DeviceRuntimeSnapshot(manufacturer, brand, model, device, product,
                fingerprint, androidId, sdkInt);
    }

    /**
     * Compares only configured fields. Empty profile fields mean "not configured"
     * (for example, model-only catalog entries) and are deliberately not treated as
     * mismatches or as evidence that those fields were virtualized.
     */
    public boolean matches(DeviceSpoofProfile expected) {
        if (expected == null) return false;
        return matchesConfigured(manufacturer, expected.manufacturer)
                && matchesConfigured(brand, expected.brand)
                && matchesConfigured(model, expected.model)
                && matchesConfigured(device, expected.device)
                && matchesConfigured(product, expected.product)
                && matchesConfigured(fingerprint, expected.fingerprint)
                && matchesConfigured(androidId, expected.androidId);
    }

    private static boolean matchesConfigured(String actual, String expected) {
        if (expected == null || expected.length() == 0) return true;
        return actual != null && actual.equals(expected);
    }
}
