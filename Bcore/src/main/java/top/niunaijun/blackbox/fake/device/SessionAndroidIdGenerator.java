package top.niunaijun.blackbox.fake.device;

import java.security.SecureRandom;
import java.util.Locale;

/** Generates opaque, app-scoped QA identifiers; not a hardware identifier. */
public final class SessionAndroidIdGenerator {
    private static final SecureRandom RANDOM = new SecureRandom();

    private SessionAndroidIdGenerator() {
    }

    public static synchronized String generate() {
        byte[] bytes = new byte[8];
        RANDOM.nextBytes(bytes);
        StringBuilder result = new StringBuilder(16);
        for (byte value : bytes) {
            result.append(String.format(Locale.US, "%02x", value & 0xff));
        }
        return result.toString();
    }
}
