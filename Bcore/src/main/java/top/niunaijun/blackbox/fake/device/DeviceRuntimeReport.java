package top.niunaijun.blackbox.fake.device;

/** A guest-process runtime snapshot persisted for the host diagnostics screen. */
public final class DeviceRuntimeReport {
    public final int userId;
    public final String packageName;
    public final String processName;
    public final int pid;
    public final long capturedAtMillis;
    public final DeviceRuntimeSnapshot snapshot;

    DeviceRuntimeReport(int userId, String packageName, String processName, int pid,
                        long capturedAtMillis, DeviceRuntimeSnapshot snapshot) {
        this.userId = userId;
        this.packageName = packageName;
        this.processName = processName;
        this.pid = pid;
        this.capturedAtMillis = capturedAtMillis;
        this.snapshot = snapshot;
    }
}
