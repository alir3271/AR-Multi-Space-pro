package top.niunaijun.blackbox.fake.device;

import org.junit.Test;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.*;

public class DeviceCatalogTest {
    @Test public void catalogContainsAtLeastOneHundredUniqueModelEntries() {
        Set<String> ids = new HashSet<>();
        Set<String> categories = new HashSet<>();
        for (DeviceCatalogEntry entry : DeviceCatalog.getAll()) {
            assertNotNull(entry.id);
            assertFalse(entry.id.trim().isEmpty());
            assertNotNull(entry.manufacturer);
            assertNotNull(entry.brand);
            assertFalse(entry.brand.trim().isEmpty());
            assertFalse(entry.manufacturer.trim().isEmpty());
            assertNotNull(entry.model);
            assertFalse(entry.model.trim().isEmpty());
            assertTrue("duplicate catalog id: " + entry.id, ids.add(entry.id));
            categories.add(entry.category);
        }
        assertTrue("catalog should contain at least 250 models", ids.size() >= 250);
        assertTrue(DeviceCatalog.find("redmi-note-14-pro-5g") != null);
        assertTrue(DeviceCatalog.find("poco-f7-pro") != null);
        assertTrue(DeviceCatalog.find("infinix-note-50-pro") != null);
        assertTrue(DeviceCatalog.find("tecno-camon-40-premier-5g") != null);
        assertEquals("Xiaomi", DeviceCatalog.find("redmi-note-14-pro-5g").manufacturer);
        assertEquals("redmi", DeviceCatalog.find("redmi-note-14-pro-5g").brand);
        assertTrue(categories.contains("Phone"));
        assertTrue(categories.contains("Foldable"));
        assertTrue(categories.contains("Tablet"));
    }
}
