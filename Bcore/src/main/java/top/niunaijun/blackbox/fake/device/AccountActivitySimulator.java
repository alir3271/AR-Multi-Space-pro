package top.niunaijun.blackbox.fake.device;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Builds deterministic local event traces for backend QA.
 * It does not create real accounts, sign in, or send network traffic.
 */
public final class AccountActivitySimulator {
    private static final String[] ACTIONS = {
            "APP_OPEN", "SESSION_REFRESH", "PROFILE_READ", "CONTENT_VIEW",
            "CONTENT_CREATE", "LOGOUT", "LOGIN_ATTEMPT"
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
                JSONObject session = new JSONObject();
                JSONArray timeline = new JSONArray();
                String alias = "qa-account-" + String.format(java.util.Locale.US, "%02d", account);
                session.put("accountAlias", alias);
                session.put("isSynthetic", true);
                for (int event = 0; event < events; event++) {
                    JSONObject item = new JSONObject();
                    item.put("sequence", event + 1);
                    item.put("action", ACTIONS[(event + account - 1) % ACTIONS.length]);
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
