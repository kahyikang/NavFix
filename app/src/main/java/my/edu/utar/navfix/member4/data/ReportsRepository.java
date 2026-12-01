package my.edu.utar.navfix.member4.data;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import my.edu.utar.navfix.member4.AppSettings;
import my.edu.utar.navfix.member4.auth.SessionManager;
import my.edu.utar.navfix.member4.model.Report;
import my.edu.utar.navfix.member4.model.ReportDraft;
import my.edu.utar.navfix.member4.model.ReportEvent;
import my.edu.utar.navfix.member4.model.Room;
import my.edu.utar.navfix.member4.remote.SupabaseRestClient;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReportsRepository {
    public interface Callback<T> {
        void onSuccess(T result);
        void onError(String message);
    }

    private static volatile ReportsRepository instance;
    private final Context appContext;
    private final NavFixDatabaseHelper database;
    private final SupabaseRestClient remote = new SupabaseRestClient();
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler mainThread = new Handler(Looper.getMainLooper());

    private ReportsRepository(Context context) {
        appContext = context.getApplicationContext();
        database = new NavFixDatabaseHelper(appContext);
    }

    public static ReportsRepository get(Context context) {
        if (instance == null) {
            synchronized (ReportsRepository.class) {
                if (instance == null) {
                    instance = new ReportsRepository(context);
                }
            }
        }
        return instance;
    }

    // Use one background executor for SQLite and HTTP operations to avoid freezing screens.
    private <T> void execute(Callable<T> work, Callback<T> callback) {
        worker.execute(() -> {
            try {
                T result = work.call();
                mainThread.post(() -> callback.onSuccess(result));
            } catch (Exception e) {
                String message = e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
                mainThread.post(() -> callback.onError(message));
            }
        });
    }

    private static String timestamp() {
        return new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(new Date());
    }

    private static String source() {
        return AppSettings.DEMO_MODE ? "demo" : "remote";
    }

    public void saveRoom(Room room, Callback<Boolean> callback) {
        execute(() -> {
            database.upsertRoom(room);
            return true;
        }, callback);
    }

    public void getRooms(Callback<List<Room>> callback) {
        execute(database::getRooms, callback);
    }

    // Member 3 can call this method to store or edit an unfinished issue report.
    public void saveDraft(ReportDraft draft, Callback<Long> callback) {
        execute(() -> database.saveDraft(draft), callback);
    }

    public void getDrafts(Callback<List<ReportDraft>> callback) {
        execute(database::getDrafts, callback);
    }

    public void deleteDraft(long draftId, Callback<Boolean> callback) {
        execute(() -> {
            database.deleteDraft(draftId);
            return true;
        }, callback);
    }

    // Return the device guest's shared reports or SQLite-only demo reports.
    public void getMyReports(Callback<List<Report>> callback) {
        execute(() -> {
            if (AppSettings.DEMO_MODE) {
                return database.getReports("demo", "");
            }
            // Restore the existing guest identity before attempting to use the network.
            SessionManager.get().restore(appContext);
            String uid = SessionManager.get().getUserId();
            try {
                // Guest sign-in is automatic; viewing the map never requires a login.
                remote.ensureGuestSession(appContext);
                uid = SessionManager.get().getUserId();
                List<Report> items = remote.getMyReports();
                database.replaceRemoteReports(items, uid);
                return items;
            } catch (Exception error) {
                // Show the last downloaded reports when DNS or internet access fails.
                if (uid != null && !uid.isEmpty()) {
                    List<Report> cached = database.getReports("remote", uid);
                    if (!cached.isEmpty()) return cached;
                }
                throw error;
            }
        }, callback);
    }

    public void getReport(String reportId, Callback<Report> callback) {
        execute(() -> {
            Report cached = database.getReport(reportId, source());
            if (AppSettings.DEMO_MODE) {
                return cached;
            }
            try {
                remote.ensureGuestSession(appContext);
                Report result = remote.getReport(reportId);
                if (result != null) {
                    database.upsertReport(result, "remote");
                    return result;
                }
                return null;
            } catch (Exception error) {
                if (cached != null && SessionManager.get().isSignedIn() && cached.reporterId.equals(SessionManager.get().getUserId())) {
                    return cached;
                }
                throw error;
            }
        }, callback);
    }

    public void getHistory(String reportId, Callback<List<ReportEvent>> callback) {
        execute(() -> {
            if (AppSettings.DEMO_MODE) {
                return database.getEvents(reportId, "demo");
            }
            try {
                remote.ensureGuestSession(appContext);
                List<ReportEvent> events = remote.getHistory(reportId);
                database.replaceRemoteEvents(reportId, events);
                return events;
            } catch (Exception error) {
                Report cachedOwner = database.getReport(reportId, "remote");
                List<ReportEvent> cached = database.getEvents(reportId, "remote");
                if (cachedOwner != null && SessionManager.get().isSignedIn()
                        && cachedOwner.reporterId.equals(SessionManager.get().getUserId()) && !cached.isEmpty()) {
                    return cached;
                }
                throw error;
            }
        }, callback);
    }

    // This method is the integration point for Member 3's Submit button.
    public void submitReport(Report report, Uri photoUri, Callback<Report> callback) {
        execute(() -> {
            if (report.roomId.trim().isEmpty() || report.facilityId.trim().isEmpty()
                    || report.issueType.trim().isEmpty() || report.description.trim().isEmpty()) {
                throw new IllegalArgumentException("Room, facility, issue type, and description are required");
            }
            if (AppSettings.DEMO_MODE) {
                report.id = "R" + (System.currentTimeMillis() % 1000000L);
                report.status = AppSettings.PENDING;
                report.createdAt = timestamp();
                report.updatedAt = report.createdAt;
                report.reporterId = "demo-user";
                report.photoPath = photoUri == null ? "" : photoUri.toString();
                database.upsertReport(report, "demo");
                database.insertEvent(database.getWritableDatabase(), report.id, "demo", AppSettings.PENDING, report.createdAt);
                return report;
            }
            // Create or restore a per-device guest identity before uploading.
            remote.ensureGuestSession(appContext);
            report.photoPath = remote.uploadPhoto(appContext, photoUri);
            Report created = remote.createReport(report);
            database.upsertReport(created, "remote");
            return created;
        }, callback);
    }

    public void isAdmin(Callback<Boolean> callback) {
        // Public-facing NavFix does not offer administrator controls.
        execute(() -> false, callback);
    }

    public void getAllReportsForAdmin(Callback<List<Report>> callback) {
        execute(() -> {
            if (AppSettings.DEMO_MODE) {
                return database.getReports("demo", "");
            }
            if (!remote.isAdmin()) {
                throw new SecurityException("This account has no administrator permission");
            }
            return remote.getAllReports();
        }, callback);
    }

    // In live mode, only an RLS-authorized administrator can change report status.
    public void updateStatus(String id, String status, Callback<Report> callback) {
        execute(() -> {
            if (!AppSettings.PENDING.equals(status) && !AppSettings.UNDER_REVIEW.equals(status)
                    && !AppSettings.IN_PROGRESS.equals(status) && !AppSettings.RESOLVED.equals(status)) {
                throw new IllegalArgumentException("Unknown status: " + status);
            }
            if (AppSettings.DEMO_MODE) {
                Report current = database.getReport(id, "demo");
                if (current == null) {
                    throw new IllegalArgumentException("Report not found");
                }
                if (!status.equals(current.status)) {
                    database.updateDemoStatus(id, status, timestamp());
                }
                return database.getReport(id, "demo");
            }
            Report updated = remote.updateStatus(id, status);
            database.upsertReport(updated, "remote");
            return updated;
        }, callback);
    }

    // Member 1 uses room counts to colour rooms with outstanding reports.
    public void getRoomOpenCounts(Callback<Map<String, Integer>> callback) {
        execute(() -> {
            if (!AppSettings.DEMO_MODE) {
                return remote.getRoomOpenCounts();
            }
            Map<String, Integer> counts = new HashMap<>();
            for (Report report : database.getReports("demo", "")) {
                if (report.isOutstanding()) {
                    counts.put(report.roomId, counts.getOrDefault(report.roomId, 0) + 1);
                }
            }
            return counts;
        }, callback);
    }

    // Member 3 uses facility counts to highlight specific faulty equipment.
    public void getFacilityOpenCounts(Callback<Map<String, Integer>> callback) {
        execute(() -> {
            if (!AppSettings.DEMO_MODE) {
                return remote.getFacilityOpenCounts();
            }
            Map<String, Integer> counts = new HashMap<>();
            for (Report report : database.getReports("demo", "")) {
                if (report.isOutstanding()) {
                    String key = report.roomId + "|" + report.facilityId;
                    counts.put(key, counts.getOrDefault(key, 0) + 1);
                }
            }
            return counts;
        }, callback);
    }
}
