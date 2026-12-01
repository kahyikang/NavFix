package my.edu.utar.navfix.member4.ui;

import android.app.Activity;
import android.content.Intent;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import my.edu.utar.navfix.member4.AppSettings;
import my.edu.utar.navfix.R;
import my.edu.utar.navfix.MainActivity;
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
        BottomNavigationView tabs = findViewById(R.id.navfix_tracking_bottom_nav);
        tabs.setSelectedItemId(R.id.nav_reports);
        tabs.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_map) {
                Intent home = new Intent(this, MainActivity.class);
                home.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(home);
                finish();
                return true;
            }
            if (item.getItemId() == R.id.nav_reports) {
                // Reopen the report list rather than leaving an inactive tab.
                Intent reports = new Intent(this, MyReportsActivity.class);
                reports.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(reports);
                finish();
                return true;
            }
            return false;
        });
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
        ((TextView) findViewById(R.id.navfix_tracking_room)).setText(report.roomId + " · " + report.facilityName);
        ((TextView) findViewById(R.id.navfix_tracking_issue)).setText("Issue type: " + report.issueType);
        ((TextView) findViewById(R.id.navfix_tracking_description)).setText(report.description);
        ((TextView) findViewById(R.id.navfix_tracking_date)).setText("Submitted: " + report.displayTime());
        TextView status = findViewById(R.id.navfix_tracking_status);
        status.setText(report.status);
        status.setTextColor(UiHelpers.statusForeground(report.status));
        status.setBackground(UiHelpers.background(UiHelpers.statusBackground(report.status), 9, this));
    }

    // Render the compact four-step vertical timeline from the proposal wireframe.
    private void showTimeline(List<ReportEvent> events) {
        timeline.removeAllViews();
        Map<String, String> actualTimes = new HashMap<>();
        for (ReportEvent event : events) {
            actualTimes.put(event.status, event.displayTime());
        }
        for (String stage : STAGES) {
            boolean completed = actualTimes.containsKey(stage);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setPadding(UiHelpers.dp(this, 8), UiHelpers.dp(this, 6),
                    UiHelpers.dp(this, 8), UiHelpers.dp(this, 6));
            String label = AppSettings.PENDING.equals(stage) ? "Submitted" : stage;
            TextView circle = UiHelpers.text(this, completed ? "●" : "○", 22, true,
                    completed ? Color.rgb(15, 141, 115) : Color.rgb(190, 200, 210));
            row.addView(circle);
            LinearLayout details = new LinearLayout(this);
            details.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.leftMargin = UiHelpers.dp(this, 12);
            row.addView(details, params);
            details.addView(UiHelpers.text(this, label, 15, completed,
                    Color.rgb(21, 39, 67)));
            details.addView(UiHelpers.text(this,
                    completed ? actualTimes.get(stage) : "Not started", 12, false,
                    Color.rgb(102, 117, 140)));
            timeline.addView(row);
        }
    }
}
