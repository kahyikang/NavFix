package my.edu.utar.navfix.member4.ui;

import android.app.Activity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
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
import my.edu.utar.navfix.MainActivity;
import my.edu.utar.navfix.member4.data.ReportsRepository;
import my.edu.utar.navfix.member4.model.Report;

import java.util.List;

public class MyReportsActivity extends Activity {
    private LinearLayout reportsContainer;
    private TextView message;
    private ProgressBar loading;
    private Button adminButton;
    private ReportsRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.navfix_member4_activity_my_reports);
        repository = ReportsRepository.get(this);
        reportsContainer = findViewById(R.id.navfix_reports_list);
        message = findViewById(R.id.navfix_reports_message);
        loading = findViewById(R.id.navfix_reports_loading);
        adminButton = findViewById(R.id.navfix_reports_admin);
        // Status changes are managed in Supabase, not through a public admin screen.
        adminButton.setVisibility(View.GONE);

        findViewById(R.id.navfix_reports_refresh).setOnClickListener(view -> refresh());
        findViewById(R.id.navfix_reports_back).setOnClickListener(view -> openMap());
        // Public app users do not see a login or logout action.
        findViewById(R.id.navfix_reports_signin).setVisibility(View.GONE);
        BottomNavigationView tabs = findViewById(R.id.navfix_reports_bottom_nav);
        tabs.setSelectedItemId(R.id.nav_reports);
        tabs.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_map) {
                openMap();
                return true;
            }
            return item.getItemId() == R.id.nav_reports;
        });
    }

    // The Map tab always opens the main floor map, even after a direct launch.
    private void openMap() {
        Intent home = new Intent(this, MainActivity.class);
        home.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(home);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
        adminButton.setVisibility(View.GONE);
    }

    // Load reports from SQLite or the REST API and display a tappable report list.
    private void refresh() {
        loading.setVisibility(View.VISIBLE);
        message.setText("");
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
        message.setText(reports.isEmpty() ? "No submitted reports yet" : "");
        for (Report report : reports) {
            // A compact list row matches the report cards in Appendix A.2.
            LinearLayout card = UiHelpers.card(this);
            LinearLayout row = new LinearLayout(this);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setOrientation(LinearLayout.HORIZONTAL);
            card.addView(row);

            TextView room = UiHelpers.text(this, report.roomId, 12, true,
                    Color.rgb(14, 58, 130));
            room.setPadding(UiHelpers.dp(this, 9), UiHelpers.dp(this, 8),
                    UiHelpers.dp(this, 9), UiHelpers.dp(this, 8));
            room.setBackground(UiHelpers.background(Color.rgb(230, 238, 250), 7, this));
            row.addView(room);

            LinearLayout details = new LinearLayout(this);
            details.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(0, -2, 1f);
            detailParams.leftMargin = UiHelpers.dp(this, 12);
            row.addView(details, detailParams);
            details.addView(UiHelpers.text(this, report.displayId(), 15, true,
                    Color.rgb(21, 39, 67)));
            details.addView(UiHelpers.text(this, report.facilityName, 12, false,
                    Color.rgb(102, 117, 140)));

            TextView arrow = UiHelpers.text(this, "›", 25, false,
                    Color.rgb(102, 117, 140));
            row.addView(arrow);
            card.setOnClickListener(view -> {
                Intent intent = new Intent(this, ReportTrackingActivity.class);
                intent.putExtra(ReportTrackingActivity.EXTRA_REPORT_ID, report.id);
                startActivity(intent);
            });
            reportsContainer.addView(card);
        }
    }
}
