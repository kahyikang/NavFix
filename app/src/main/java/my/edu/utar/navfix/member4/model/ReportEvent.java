package my.edu.utar.navfix.member4.model;

import org.json.JSONObject;

public class ReportEvent {
    public String reportId = "";
    public String status = "";
    public String changedAt = "";

    public static ReportEvent fromJson(JSONObject item) {
        ReportEvent event = new ReportEvent();
        event.reportId = item.optString("report_id", "");
        event.status = item.optString("status", "");
        event.changedAt = item.optString("changed_at", "");
        return event;
    }

    public String displayTime() {
        String value = changedAt.replace('T', ' ');
        return value.length() >= 16 ? value.substring(0, 16) : value;
    }
}
