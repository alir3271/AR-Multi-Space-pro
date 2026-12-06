package top.niunaijun.blackbox.fake.device;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SessionAndroidIdGeneratorTest {
    @Test
    public void generatesValidSixteenCharacterHexIds() {
        for (int i = 0; i < 100; i++) {
            String id = SessionAndroidIdGenerator.generate();
            assertTrue(id.matches("[0-9a-f]{16}"));
        }
    }

    @Test
    public void generatesDistinctIdsForNewSessions() {
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            ids.add(SessionAndroidIdGenerator.generate());
        }
        assertEquals(100, ids.size());
    }
}
