package top.niunaijun.blackbox.fake.device;

import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class AppBehaviorTestKitTest {
    @Test public void offlineScenarioFailsOnlyThroughExplicitTestHook() throws Exception {
        AppBehaviorTestKit.NetworkScenario scenario = new AppBehaviorTestKit.NetworkScenario(
                AppBehaviorTestKit.NetworkScenario.Mode.OFFLINE, 0L);
        try {
            scenario.beforeRequest();
            fail("offline test hook should fail");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("offline"));
        }
    }

    @Test public void normalScenarioAllowsRequestHook() throws Exception {
        new AppBehaviorTestKit.NetworkScenario(
                AppBehaviorTestKit.NetworkScenario.Mode.NORMAL, 0L).beforeRequest();
    }

    @Test public void scenarioDelayIsBounded() {
        AppBehaviorTestKit.NetworkScenario scenario = new AppBehaviorTestKit.NetworkScenario(
                AppBehaviorTestKit.NetworkScenario.Mode.LATENCY, 999999L);
        assertEquals(30000L, scenario.delayMillis);
    }
}
