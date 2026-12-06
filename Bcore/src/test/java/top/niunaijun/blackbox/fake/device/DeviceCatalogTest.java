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
            assertFalse(entry.manufacturer.trim().isEmpty());
            assertNotNull(entry.model);
            assertFalse(entry.model.trim().isEmpty());
            assertTrue("duplicate catalog id: " + entry.id, ids.add(entry.id));
            categories.add(entry.category);
        }
        assertTrue("catalog should contain 100+ models", ids.size() >= 100);
        assertTrue(categories.contains("Phone"));
        assertTrue(categories.contains("Foldable"));
        assertTrue(categories.contains("Tablet"));
    }
}
