package top.niunaijun.blackbox.fake.device;

import org.json.JSONArray;
import org.json.JSONObject;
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

    @Test public void activityReportContainsOnlySyntheticLocalEvents() throws Exception {
        JSONObject report = AccountActivitySimulator.createReport(3, 5);
        assertEquals("LOCAL_SYNTHETIC_EVENT_TRACE", report.getString("mode"));
        JSONArray sessions = report.getJSONArray("sessions");
        assertEquals(3, sessions.length());
        assertEquals(5, sessions.getJSONObject(0).getJSONArray("events").length());
        assertTrue(sessions.getJSONObject(0).getBoolean("isSynthetic"));
    }
}
