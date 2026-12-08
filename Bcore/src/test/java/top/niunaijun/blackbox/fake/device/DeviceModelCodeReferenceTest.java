package top.niunaijun.blackbox.fake.device;

import org.junit.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.*;

public class DeviceModelCodeReferenceTest {
    @Test public void referencesAreReadOnlySourcedAndUnique() {
        Set<String> codes = new HashSet<>();
        assertTrue(DeviceModelCodeReference.getAll().size() >= 8);
        for (DeviceModelCodeReference entry : DeviceModelCodeReference.getAll()) {
            assertNotNull(entry.manufacturer);
            assertFalse(entry.manufacturer.trim().isEmpty());
            assertNotNull(entry.marketingName);
            assertFalse(entry.marketingName.trim().isEmpty());
            assertNotNull(entry.modelNumber);
            assertFalse(entry.modelNumber.trim().isEmpty());
            assertTrue(entry.sourceUrl.startsWith("https://"));
            assertTrue("duplicate model code: " + entry.modelNumber, codes.add(entry.modelNumber));
        }
    }

    @Test public void searchMatchesModelNumberAndMarketingName() {
        assertEquals("SM-S928B/DS", DeviceModelCodeReference.search("SM-S928B").get(0).modelNumber);
        assertTrue(DeviceModelCodeReference.search("Pixel 9 Pro").stream()
                .anyMatch(entry -> "Pixel 9 Pro".equals(entry.marketingName)));
        assertTrue(DeviceModelCodeReference.search("no-such-device").isEmpty());
    }
    @Test public void officialOnePlusReferencesCoverPost2020Models() {
        assertTrue(DeviceModelCodeReference.search("CPH2747").stream()
                .anyMatch(entry -> "OnePlus 15".equals(entry.marketingName)));
        assertTrue(DeviceModelCodeReference.search("LE2113").stream()
                .anyMatch(entry -> "OnePlus 9".equals(entry.marketingName)));
        assertTrue(DeviceModelCodeReference.search("CPH2719").stream()
                .anyMatch(entry -> entry.sourceUrl.contains("oneplus.com/uk/pstisoc")));
    }

}
