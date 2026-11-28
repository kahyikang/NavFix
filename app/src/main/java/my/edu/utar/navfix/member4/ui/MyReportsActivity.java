package my.edu.utar.navfix.member4.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import my.edu.utar.navfix.member4.AppSettings;
import my.edu.utar.navfix.R;
import my.edu.utar.navfix.member4.auth.SessionManager;
import my.edu.utar.navfix.member4.data.ReportsRepository;
import my.edu.utar.navfix.member4.model.Report;

import java.util.List;

public class MyReportsActivity extends Activity {
    private LinearLayout reportsContainer;
    private TextView message;
    private ProgressBar loading;
    private ReportsRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.navfix_member4_activity_my_reports);
        repository = ReportsRepository.get(this);
        reportsContainer = findViewById(R.id.navfix_reports_list);
        message = findViewById(R.id.navfix_reports_message);
        loading = findViewById(R.id.navfix_reports_loading);

        findViewById(R.id.navfix_reports_refresh).setOnClickListener(view -> refresh());
        findViewById(R.id.navfix_reports_back).setOnClickListener(view -> finish());
        Button signIn = findViewById(R.id.navfix_reports_signin);
        signIn.setVisibility(AppSettings.DEMO_MODE ? View.GONE : View.VISIBLE);
        signIn.setOnClickListener(view -> {
            if (SessionManager.get().isSignedIn()) {
                SessionManager.get().signOut();
                Toast.makeText(this, "Signed out", Toast.LENGTH_SHORT).show();
                refresh();
            } else {
                startActivity(new Intent(this, SignInActivity.class));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        Button signIn = findViewById(R.id.navfix_reports_signin);
        if (!AppSettings.DEMO_MODE) {
            signIn.setText(SessionManager.get().isSignedIn() ? "Sign Out" : "Sign In");
        }
        refresh();
    }

    // Load reports from SQLite or the REST API and display a tappable report list.
    private void refresh() {
        loading.setVisibility(View.VISIBLE);
        message.setText(AppSettings.DEMO_MODE ? "Local demo reports" : "Loading My Reports...");
        repository.getMyReports(new ReportsRepository.Callback<List<Report>>() {
            @Override
            public void onSuccess(List<Report> result) {
                loading.setVisibility(View.GONE);
                showReports(result);
            }

            @Override
            public void onError(String error) {
                loading.setVisibility(View.GONE);
                reportsContainer.removeAllViews();
                message.setText(error);
            }
        });
    }

    private void showReports(List<Report> reports) {
        reportsContainer.removeAllViews();
        message.setText(reports.isEmpty() ? "No submitted reports yet" : reports.size() + " report(s)");
        for (Report report : reports) {
            LinearLayout card = UiHelpers.card(this);
            TextView title = UiHelpers.text(this, report.displayId() + "   " + report.roomId, 17, true, Color.rgb(21, 39, 67));
            card.addView(title);

            TextView subtitle = UiHelpers.text(this, report.facilityName + " · " + report.issueType, 13, false, Color.rgb(102, 117, 140));
            LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(-1, -2);
            subtitleParams.topMargin = UiHelpers.dp(this, 6);
            card.addView(subtitle, subtitleParams);

            LinearLayout line = new LinearLayout(this);
            line.setOrientation(LinearLayout.HORIZONTAL);
            line.setGravity(android.view.Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(-1, -2);
            lineParams.topMargin = UiHelpers.dp(this, 9);
            card.addView(line, lineParams);
            line.addView(UiHelpers.statusBadge(this, report.status));

            TextView hint = UiHelpers.text(this, "View status  ›", 12, false, Color.rgb(14, 58, 130));
            LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-2, -2);
            hintParams.leftMargin = UiHelpers.dp(this, 12);
            line.addView(hint, hintParams);

            card.setOnClickListener(view -> {
                Intent intent = new Intent(this, ReportTrackingActivity.class);
                intent.putExtra(ReportTrackingActivity.EXTRA_REPORT_ID, report.id);
                startActivity(intent);
            });
            reportsContainer.addView(card);
        }
    }
}
