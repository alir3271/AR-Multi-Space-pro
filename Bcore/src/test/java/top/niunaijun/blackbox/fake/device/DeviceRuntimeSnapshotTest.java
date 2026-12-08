package top.niunaijun.blackbox.fake.device;

import org.junit.Test;

import static org.junit.Assert.*;

public class DeviceRuntimeSnapshotTest {
    @Test
    public void modelOnlyProfileComparesOnlyConfiguredFields() {
        DeviceSpoofProfile expected = new DeviceSpoofProfile(
                "Xiaomi", "xiaomi", "12X", "", "", "", "", "0123456789abcdef");
        DeviceRuntimeSnapshot actual = DeviceRuntimeSnapshot.fromValues(
                "Xiaomi", "xiaomi", "12X", "unknown-host-device",
                "host-product", "host/fingerprint", "0123456789abcdef", 33);

        assertTrue(actual.matches(expected));
    }

    @Test
    public void configuredFieldMismatchIsReported() {
        DeviceSpoofProfile expected = new DeviceSpoofProfile(
                "Xiaomi", "xiaomi", "12X", "", "", "", "", "0123456789abcdef");
        DeviceRuntimeSnapshot actual = DeviceRuntimeSnapshot.fromValues(
                "Xiaomi", "xiaomi", "12X", "device", "product",
                "fingerprint", "fedcba9876543210", 33);

        assertFalse(actual.matches(expected));
    }

    @Test
    public void emptyActualValueDoesNotMatchConfiguredField() {
        DeviceSpoofProfile expected = new DeviceSpoofProfile(
                "Xiaomi", "xiaomi", "12X", "", "", "", "", "0123456789abcdef");
        DeviceRuntimeSnapshot actual = DeviceRuntimeSnapshot.fromValues(
                "Xiaomi", "xiaomi", "12X", "", "", "", null, 33);

        assertFalse(actual.matches(expected));
    }
}
