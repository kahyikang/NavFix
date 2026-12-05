package my.edu.utar.navfix.member4.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import my.edu.utar.navfix.member4.AppSettings;
import my.edu.utar.navfix.member4.model.Report;
import my.edu.utar.navfix.member4.model.ReportDraft;
import my.edu.utar.navfix.member4.model.ReportEvent;
import my.edu.utar.navfix.member4.model.Room;

public class NavFixDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "navfix_member4.db";
    private static final int DATABASE_VERSION = 1;

    public NavFixDatabaseHelper(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Store room information locally so the directory can access it without internet.
        db.execSQL("CREATE TABLE rooms (room_id TEXT PRIMARY KEY, room_name TEXT NOT NULL, floor TEXT NOT NULL, room_type TEXT NOT NULL)");

        // Report drafts stay on the device until the user submits or deletes them.
        db.execSQL("CREATE TABLE report_drafts (draft_id INTEGER PRIMARY KEY AUTOINCREMENT, room_id TEXT NOT NULL, facility_id TEXT NOT NULL, facility_name TEXT NOT NULL, issue_type TEXT NOT NULL, description TEXT NOT NULL, photo_uri TEXT NOT NULL, updated_at INTEGER NOT NULL)");

        // This table holds demo reports or cached remote reports, separated by source.
        db.execSQL("CREATE TABLE report_cache (id TEXT NOT NULL, source TEXT NOT NULL, room_id TEXT NOT NULL, facility_id TEXT NOT NULL, facility_name TEXT NOT NULL, issue_type TEXT NOT NULL, description TEXT NOT NULL, status TEXT NOT NULL, photo_path TEXT NOT NULL, created_at TEXT NOT NULL, updated_at TEXT NOT NULL, reporter_id TEXT NOT NULL, PRIMARY KEY(id, source))");

        // Save individual changes so Report Tracking can show a real status timeline.
        db.execSQL("CREATE TABLE report_events (event_id INTEGER PRIMARY KEY AUTOINCREMENT, report_id TEXT NOT NULL, source TEXT NOT NULL, status TEXT NOT NULL, changed_at TEXT NOT NULL)");

        // The sample records match the style of the submitted UI mockups, not real issues.
        if (AppSettings.DEMO_MODE) {
            db.execSQL("INSERT INTO rooms VALUES ('N109', 'Final Year Project Laboratory', 'First Floor', 'Laboratory')");
            db.execSQL("INSERT INTO rooms VALUES ('N108', 'Laboratory', 'First Floor', 'Laboratory')");
            db.execSQL("INSERT INTO rooms VALUES ('NF-001', 'Lecturer Office', 'First Floor', 'Office')");
            insertSample(db, "R013", "N109", "N109-S03-KB", "Keyboard", "Equipment malfunction", "Keyboard does not respond", AppSettings.PENDING, "2026-11-20T09:30:00");
            insertSample(db, "R022", "N108", "N108-AC01", "Air conditioner", "Not cooling", "Air conditioner is not cooling properly", AppSettings.UNDER_REVIEW, "2026-11-21T14:00:00");
            insertSample(db, "R028", "NF-001", "NF-001-L01", "Light", "Lighting issue", "Ceiling light was flickering", AppSettings.RESOLVED, "2026-11-22T10:15:00");
        }
    }

    private void insertSample(SQLiteDatabase db, String id, String room, String facilityId, String facilityName, String issueType, String description, String status, String date) {
        ContentValues values = new ContentValues();
        values.put("id", id);
        values.put("source", "demo");
        values.put("room_id", room);
        values.put("facility_id", facilityId);
        values.put("facility_name", facilityName);
        values.put("issue_type", issueType);
        values.put("description", description);
        values.put("status", status);
        values.put("photo_path", "");
        values.put("created_at", date);
        values.put("updated_at", date);
        values.put("reporter_id", "demo-user");
        db.insertOrThrow("report_cache", null, values);
        insertEvent(db, id, "demo", AppSettings.PENDING, date);
        if (!AppSettings.PENDING.equals(status)) {
            insertEvent(db, id, "demo", status, date);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 contains the initial schema; add ALTER TABLE migrations here later.
    }

    public void upsertRoom(Room room) {
        ContentValues values = new ContentValues();
        values.put("room_id", room.roomId);
        values.put("room_name", room.roomName);
        values.put("floor", room.floor);
        values.put("room_type", room.roomType);
        getWritableDatabase().insertWithOnConflict("rooms", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public List<Room> getRooms() {
        List<Room> result = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query("rooms", null, null, null, null, null, "room_id ASC")) {
            while (cursor.moveToNext()) {
                result.add(new Room(cursor.getString(cursor.getColumnIndexOrThrow("room_id")), cursor.getString(cursor.getColumnIndexOrThrow("room_name")), cursor.getString(cursor.getColumnIndexOrThrow("floor")), cursor.getString(cursor.getColumnIndexOrThrow("room_type"))));
            }
        }
        return result;
    }

    // Insert a new draft or overwrite an existing draft when draftId is provided.
    public long saveDraft(ReportDraft draft) {
        ContentValues values = new ContentValues();
        values.put("room_id", draft.roomId);
        values.put("facility_id", draft.facilityId);
        values.put("facility_name", draft.facilityName);
        values.put("issue_type", draft.issueType);
        values.put("description", draft.description);
        values.put("photo_uri", draft.photoUri);
        draft.updatedAt = System.currentTimeMillis();
        values.put("updated_at", draft.updatedAt);
        if (draft.draftId > 0) {
            int rows = getWritableDatabase().update("report_drafts", values, "draft_id=?", new String[]{String.valueOf(draft.draftId)});
            if (rows == 0) {
                throw new IllegalArgumentException("Draft not found: " + draft.draftId);
            }
            return draft.draftId;
        }
        return getWritableDatabase().insertOrThrow("report_drafts", null, values);
    }

    public List<ReportDraft> getDrafts() {
        List<ReportDraft> result = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query("report_drafts", null, null, null, null, null, "updated_at DESC")) {
            while (cursor.moveToNext()) {
                ReportDraft draft = new ReportDraft();
                draft.draftId = cursor.getLong(cursor.getColumnIndexOrThrow("draft_id"));
                draft.roomId = cursor.getString(cursor.getColumnIndexOrThrow("room_id"));
                draft.facilityId = cursor.getString(cursor.getColumnIndexOrThrow("facility_id"));
                draft.facilityName = cursor.getString(cursor.getColumnIndexOrThrow("facility_name"));
                draft.issueType = cursor.getString(cursor.getColumnIndexOrThrow("issue_type"));
                draft.description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
                draft.photoUri = cursor.getString(cursor.getColumnIndexOrThrow("photo_uri"));
                draft.updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updated_at"));
                result.add(draft);
            }
        }
        return result;
    }

    public void deleteDraft(long id) {
        getWritableDatabase().delete("report_drafts", "draft_id=?", new String[]{String.valueOf(id)});
    }

    // Cache a report from either the local demonstration or the shared backend.
    public void upsertReport(Report report, String source) {
        ContentValues values = new ContentValues();
        values.put("id", report.id);
        values.put("source", source);
        values.put("room_id", report.roomId);
        values.put("facility_id", report.facilityId);
        values.put("facility_name", report.facilityName);
        values.put("issue_type", report.issueType);
        values.put("description", report.description);
        values.put("status", report.status);
        values.put("photo_path", report.photoPath == null ? "" : report.photoPath);
        values.put("created_at", report.createdAt);
        values.put("updated_at", report.updatedAt);
        values.put("reporter_id", report.reporterId);
        getWritableDatabase().insertWithOnConflict("report_cache", null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void replaceRemoteReports(List<Report> reports, String reporterId) {
        SQLiteDatabase db = getWritableDatabase();
        // Replace the cache as one transaction so a failed write keeps the previous data.
        db.beginTransaction();
        try {
            // Remove only the signed-in user's cached reports, not other users' data.
            db.delete("report_cache", "source=? AND reporter_id=?", new String[]{"remote", reporterId});
            for (Report report : reports) {
                upsertReport(report, "remote");
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public List<Report> getReports(String source, String reporterId) {
        List<Report> result = new ArrayList<>();
        String where = "source=?";
        String[] args = new String[]{source};
        if ("remote".equals(source)) {
            where += " AND reporter_id=?";
            args = new String[]{source, reporterId};
        }
        try (Cursor cursor = getReadableDatabase().query("report_cache", null, where, args, null, null, "created_at DESC")) {
            while (cursor.moveToNext()) {
                result.add(readReport(cursor));
            }
        }
        return result;
    }

    public Report getReport(String id, String source) {
        try (Cursor cursor = getReadableDatabase().query("report_cache", null, "id=? AND source=?", new String[]{id, source}, null, null, null)) {
            return cursor.moveToFirst() ? readReport(cursor) : null;
        }
    }

    private Report readReport(Cursor cursor) {
        Report item = new Report();
        item.id = cursor.getString(cursor.getColumnIndexOrThrow("id"));
        item.roomId = cursor.getString(cursor.getColumnIndexOrThrow("room_id"));
        item.facilityId = cursor.getString(cursor.getColumnIndexOrThrow("facility_id"));
        item.facilityName = cursor.getString(cursor.getColumnIndexOrThrow("facility_name"));
        item.issueType = cursor.getString(cursor.getColumnIndexOrThrow("issue_type"));
        item.description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
        item.status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
        item.photoPath = cursor.getString(cursor.getColumnIndexOrThrow("photo_path"));
        item.createdAt = cursor.getString(cursor.getColumnIndexOrThrow("created_at"));
        item.updatedAt = cursor.getString(cursor.getColumnIndexOrThrow("updated_at"));
        item.reporterId = cursor.getString(cursor.getColumnIndexOrThrow("reporter_id"));
        return item;
    }

    public void updateDemoStatus(String reportId, String newStatus, String changedAt) {
        ContentValues values = new ContentValues();
        values.put("status", newStatus);
        values.put("updated_at", changedAt);
        int count = getWritableDatabase().update("report_cache", values, "id=? AND source='demo'", new String[]{reportId});
        if (count == 0) {
            throw new IllegalArgumentException("Report not found: " + reportId);
        }
        insertEvent(getWritableDatabase(), reportId, "demo", newStatus, changedAt);
    }

    public void insertEvent(SQLiteDatabase db, String reportId, String source, String status, String changedAt) {
        ContentValues values = new ContentValues();
        values.put("report_id", reportId);
        values.put("source", source);
        values.put("status", status);
        values.put("changed_at", changedAt);
        db.insertOrThrow("report_events", null, values);
    }

    public void replaceRemoteEvents(String reportId, List<ReportEvent> events) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("report_events", "report_id=? AND source='remote'", new String[]{reportId});
            for (ReportEvent event : events) {
                insertEvent(db, reportId, "remote", event.status, event.changedAt);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public List<ReportEvent> getEvents(String reportId, String source) {
        List<ReportEvent> result = new ArrayList<>();
        try (Cursor cursor = getReadableDatabase().query("report_events", null, "report_id=? AND source=?", new String[]{reportId, source}, null, null, "changed_at ASC, event_id ASC")) {
            while (cursor.moveToNext()) {
                ReportEvent event = new ReportEvent();
                event.reportId = reportId;
                event.status = cursor.getString(cursor.getColumnIndexOrThrow("status"));
                event.changedAt = cursor.getString(cursor.getColumnIndexOrThrow("changed_at"));
                result.add(event);
            }
        }
        return result;
    }
}
