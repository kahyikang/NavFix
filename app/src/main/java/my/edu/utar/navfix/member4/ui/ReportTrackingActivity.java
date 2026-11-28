package my.edu.utar.navfix.member4.ui;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import my.edu.utar.navfix.member4.AppSettings;
import my.edu.utar.navfix.R;
import my.edu.utar.navfix.member4.data.ReportsRepository;
import my.edu.utar.navfix.member4.model.Report;
import my.edu.utar.navfix.member4.model.ReportEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportTrackingActivity extends Activity {
    public static final String EXTRA_REPORT_ID = "navfix_report_id";
    private static final String[] STAGES = {AppSettings.PENDING, AppSettings.UNDER_REVIEW, AppSettings.IN_PROGRESS, AppSettings.RESOLVED};
    private ReportsRepository repository;
    private String reportId;
    private LinearLayout timeline;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.navfix_member4_activity_tracking);
        repository = ReportsRepository.get(this);
        reportId = getIntent().getStringExtra(EXTRA_REPORT_ID);
        timeline = findViewById(R.id.navfix_tracking_timeline);

        findViewById(R.id.navfix_tracking_back).setOnClickListener(view -> finish());
        findViewById(R.id.navfix_tracking_refresh).setOnClickListener(view -> refresh());
        if (reportId == null || reportId.trim().isEmpty()) {
            Toast.makeText(this, "Report ID is missing", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        refresh();
    }

    // Fetch report details and event history separately so each can be refreshed.
    private void refresh() {
        repository.getReport(reportId, new ReportsRepository.Callback<Report>() {
            @Override
            public void onSuccess(Report result) {
                if (result == null) {
                    Toast.makeText(ReportTrackingActivity.this, "Report not found", Toast.LENGTH_LONG).show();
                    return;
                }
                showDetails(result);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ReportTrackingActivity.this, error, Toast.LENGTH_LONG).show();
            }
        });
        repository.getHistory(reportId, new ReportsRepository.Callback<List<ReportEvent>>() {
            @Override
            public void onSuccess(List<ReportEvent> events) {
                showTimeline(events);
            }

            @Override
            public void onError(String error) {
                Toast.makeText(ReportTrackingActivity.this, "History: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showDetails(Report report) {
        ((TextView) findViewById(R.id.navfix_tracking_id)).setText("Report " + report.displayId());
        ((TextView) findViewById(R.id.navfix_tracking_room)).setText(report.roomId + " · " + report.facilityName + " (" + report.facilityId + ")");
        ((TextView) findViewById(R.id.navfix_tracking_issue)).setText("Issue type: " + report.issueType);
        ((TextView) findViewById(R.id.navfix_tracking_description)).setText(report.description);
        ((TextView) findViewById(R.id.navfix_tracking_date)).setText("Submitted: " + report.displayTime());
        TextView status = findViewById(R.id.navfix_tracking_status);
        status.setText(report.status);
        status.setTextColor(UiHelpers.statusForeground(report.status));
        status.setBackground(UiHelpers.background(UiHelpers.statusBackground(report.status), 9, this));
    }

    // Show only recorded timestamps; later stages remain marked Not started.
    private void showTimeline(List<ReportEvent> events) {
        timeline.removeAllViews();
        Map<String, String> actualTimes = new HashMap<>();
        for (ReportEvent event : events) {
            actualTimes.put(event.status, event.displayTime());
        }
        for (String stage : STAGES) {
            boolean completed = actualTimes.containsKey(stage);
            String label = AppSettings.PENDING.equals(stage) ? "Submitted" : stage;
            LinearLayout card = UiHelpers.card(this);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            card.addView(row);

            TextView circle = UiHelpers.text(this, completed ? "●" : "○", 22, true,
                    completed ? Color.rgb(13, 147, 116) : Color.rgb(185, 195, 208));
            row.addView(circle);
            LinearLayout description = new LinearLayout(this);
            description.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.leftMargin = UiHelpers.dp(this, 12);
            row.addView(description, params);
            description.addView(UiHelpers.text(this, label, 15, completed, Color.rgb(21, 39, 67)));
            description.addView(UiHelpers.text(this, completed ? actualTimes.get(stage) : "Not started", 12, false, Color.rgb(102, 117, 140)));
            timeline.addView(card);
        }
    }
}
