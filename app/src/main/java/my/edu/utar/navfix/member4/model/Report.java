package my.edu.utar.navfix.member4.model;

import my.edu.utar.navfix.member4.AppSettings;
import org.json.JSONObject;

public class Report {
    public String id = "";
    public String roomId = "";
    public String facilityId = "";
    public String facilityName = "";
    public String issueType = "";
    public String description = "";
    public String status = AppSettings.PENDING;
    public String photoPath = "";
    public String createdAt = "";
    public String updatedAt = "";
    public String reporterId = "";

    // Convert a REST API report object into fields used throughout the Android app.
    public static Report fromJson(JSONObject item) {
        Report report = new Report();
        report.id = item.optString("id", "");
        report.roomId = item.optString("room_id", "");
        report.facilityId = item.optString("facility_id", "");
        report.facilityName = item.optString("facility_name", "");
        report.issueType = item.optString("issue_type", "");
        report.description = item.optString("description", "");
        report.status = item.optString("status", AppSettings.PENDING);
        report.photoPath = item.optString("photo_path", "");
        report.createdAt = item.optString("created_at", "");
        report.updatedAt = item.optString("updated_at", "");
        report.reporterId = item.optString("user_id", "");
        return report;
    }

    // Build the JSON body needed when Member 3 submits a facility report.
    public JSONObject toSubmissionJson() {
        JSONObject result = new JSONObject();
        try {
            result.put("room_id", roomId);
            result.put("facility_id", facilityId);
            result.put("facility_name", facilityName);
            result.put("issue_type", issueType);
            result.put("description", description);
            if (photoPath != null && !photoPath.isEmpty()) {
                result.put("photo_path", photoPath);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Unable to encode report", e);
        }
        return result;
    }

    // Keep the full UUID internally, but show a shorter ID on the report screen.
    public String displayId() {
        if (id.startsWith("R") && id.length() <= 10) {
            return "#" + id;
        }
        return id.length() > 8 ? "#" + id.substring(0, 8).toUpperCase() : "#" + id;
    }

    public boolean isOutstanding() {
        return !AppSettings.RESOLVED.equals(status);
    }

    public String displayTime() {
        if (createdAt == null || createdAt.isEmpty()) {
            return "";
        }
        String value = createdAt.replace('T', ' ');
        return value.length() >= 16 ? value.substring(0, 16) : value;
    }
}
