package top.niunaijun.blackbox.fake.device;

/** Synthetic fixture values returned only to an integrating test app. */
public final class TestIdentityProfile {
    public final String profileId;
    public final String targetPackage;
    public final String androidId;
    public final String advertisingId;
    public final String imei;
    public final String serial;
    public final String installationId;
    public final String fingerprint;
    public final long createdAtMillis;

    TestIdentityProfile(String profileId, String targetPackage, String androidId,
                        String advertisingId, String imei, String serial,
                        String installationId, String fingerprint, long createdAtMillis) {
        this.profileId = profileId;
        this.targetPackage = targetPackage;
        this.androidId = androidId;
        this.advertisingId = advertisingId;
        this.imei = imei;
        this.serial = serial;
        this.installationId = installationId;
        this.fingerprint = fingerprint;
        this.createdAtMillis = createdAtMillis;
    }
}
