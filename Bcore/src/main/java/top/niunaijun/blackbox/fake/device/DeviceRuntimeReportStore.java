package top.niunaijun.blackbox.fake.device;

import android.content.Context;
import android.text.TextUtils;
import android.util.AtomicFile;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;

import top.niunaijun.blackbox.BlackBoxCore;

/**
 * Local, app-private report channel from BlackBox guest processes to the host UI.
 *
 * Reports contain only runtime properties needed by compatibility diagnostics.
 * Files are scoped by virtual user ID, atomically replaced, and never uploaded.
 */
public final class DeviceRuntimeReportStore {
    private static final String DIRECTORY = "device-runtime-reports";

    private interface LockedOperation<T> {
        T run(File reportFile) throws Exception;
    }

    private DeviceRuntimeReportStore() {
    }

    private static File reportFile(int userId) {
        File directory = new File(BlackBoxCore.getContext().getFilesDir(), DIRECTORY);
        if (!directory.exists() && !directory.mkdirs() && !directory.isDirectory()) {
            throw new IllegalStateException("Unable to create diagnostics directory");
        }
        return new File(directory, "guest_" + userId + ".json");
    }

    private static synchronized <T> T withLock(int userId, LockedOperation<T> operation) {
        if (userId < 0) return null;
        try {
            File report = reportFile(userId);
            File lockFile = new File(report.getParentFile(), report.getName() + ".lock");
            try (RandomAccessFile lockHandle = new RandomAccessFile(lockFile, "rw");
             FileChannel channel = lockHandle.getChannel();
                 FileLock ignored = channel.lock()) {
                return operation.run(report);
            }
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean recordGuestSnapshot(int userId, String packageName,
                                              String processName, int pid,
                                              DeviceRuntimeSnapshot snapshot) {
        if (userId < 0 || TextUtils.isEmpty(packageName) || snapshot == null) return false;
        Boolean saved = withLock(userId, report -> {
            JSONObject json = new JSONObject();
            json.put("userId", userId);
            json.put("packageName", packageName);
            json.put("processName", processName == null ? "" : processName);
            json.put("pid", pid);
            json.put("capturedAtMillis", System.currentTimeMillis());
            json.put("manufacturer", snapshot.manufacturer);
            json.put("brand", snapshot.brand);
            json.put("model", snapshot.model);
            json.put("device", snapshot.device);
            json.put("product", snapshot.product);
            json.put("fingerprint", snapshot.fingerprint);
            json.put("androidId", snapshot.androidId);
            json.put("sdkInt", snapshot.sdkInt);

            AtomicFile atomicFile = new AtomicFile(report);
            FileOutputStream output = null;
            try {
                output = atomicFile.startWrite();
                output.write(json.toString().getBytes(StandardCharsets.UTF_8));
                atomicFile.finishWrite(output);
                return true;
            } catch (Exception e) {
                if (output != null) atomicFile.failWrite(output);
                throw e;
            }
        });
        return Boolean.TRUE.equals(saved);
    }

    public static DeviceRuntimeReport getLatestReport(int userId) {
        return withLock(userId, report -> {
            if (!report.isFile()) return null;
            AtomicFile atomicFile = new AtomicFile(report);
            try (java.io.FileInputStream input = atomicFile.openRead();
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int read;
                while ((read = input.read(buffer)) != -1) output.write(buffer, 0, read);
                JSONObject json = new JSONObject(output.toString(StandardCharsets.UTF_8.name()));
                long capturedAt = json.optLong("capturedAtMillis", 0L);
                String packageName = json.optString("packageName", "");
                if (capturedAt <= 0L || TextUtils.isEmpty(packageName)) return null;

                DeviceRuntimeSnapshot snapshot = DeviceRuntimeSnapshot.fromValues(
                        json.optString("manufacturer", null),
                        json.optString("brand", null),
                        json.optString("model", null),
                        json.optString("device", null),
                        json.optString("product", null),
                        json.optString("fingerprint", null),
                        json.optString("androidId", null),
                        json.optInt("sdkInt", 0)
                );
                return new DeviceRuntimeReport(
                        userId,
                        packageName,
                        json.optString("processName", ""),
                        json.optInt("pid", -1),
                        capturedAt,
                        snapshot
                );
            }
        });
    }

    public static void clearReport(int userId) {
        withLock(userId, report -> {
            new AtomicFile(report).delete();
            return true;
        });
    }
}
