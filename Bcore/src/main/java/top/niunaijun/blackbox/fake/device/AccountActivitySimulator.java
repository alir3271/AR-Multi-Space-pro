package top.niunaijun.blackbox.fake.device;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Builds deterministic local event traces for backend QA.
 * It does not create real accounts, sign in, or send network traffic.
 */
public final class AccountActivitySimulator {
    private static final String[][] SCENARIOS = {
            {"baseline", "APP_OPEN", "PROFILE_READ", "CONTENT_VIEW", "LOGOUT"},
            {"burst_activity", "APP_OPEN", "CONTENT_CREATE", "CONTENT_CREATE", "CONTENT_CREATE"},
            {"repeated_auth_failures", "LOGIN_ATTEMPT", "LOGIN_ATTEMPT", "LOGIN_ATTEMPT", "LOGIN_ATTEMPT"}
    };
    private static final String[] EXPECTED_SIGNALS = {
            "normal_session",
            "burst_rate_limit_candidate",
            "authentication_failure_threshold_candidate"
    };

    private AccountActivitySimulator() { }

    public static JSONObject createReport(int accountCount, int eventsPerAccount) {
        int accounts = Math.max(1, Math.min(accountCount, 25));
        int events = Math.max(1, Math.min(eventsPerAccount, 100));
        JSONObject report = new JSONObject();
        JSONArray sessions = new JSONArray();
        try {
            report.put("schema", "ar-qa-account-activity-v1");
            report.put("mode", "LOCAL_SYNTHETIC_EVENT_TRACE");
            report.put("createdAtMillis", System.currentTimeMillis());
            report.put("accountCount", accounts);
            report.put("eventsPerAccount", events);
            for (int account = 1; account <= accounts; account++) {
                int scenarioIndex = (account - 1) % SCENARIOS.length;
                String[] scenario = SCENARIOS[scenarioIndex];
                JSONObject session = new JSONObject();
                JSONArray timeline = new JSONArray();
                String alias = "qa-account-" + String.format(java.util.Locale.US, "%02d", account);
                session.put("accountAlias", alias);
                session.put("isSynthetic", true);
                session.put("scenario", scenario[0]);
                session.put("expectedTestSignal", EXPECTED_SIGNALS[scenarioIndex]);
                for (int event = 0; event < events; event++) {
                    JSONObject item = new JSONObject();
                    item.put("sequence", event + 1);
                    item.put("action", scenario[1 + (event % (scenario.length - 1))]);
                    item.put("offsetMillis", event * 1500L + account * 250L);
                    item.put("requestId", java.util.UUID.randomUUID().toString());
                    timeline.put(item);
                }
                session.put("events", timeline);
                sessions.put(session);
            }
            report.put("sessions", sessions);
            report.put("note", "Local fixture only. No real accounts or external requests were created.");
        } catch (Exception ignored) {
            // JSONObject operations above use in-memory values only.
        }
        return report;
    }
}
