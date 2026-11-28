package my.edu.utar.navfix.member4.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import my.edu.utar.navfix.member4.AppSettings;
import my.edu.utar.navfix.R;
import my.edu.utar.navfix.member4.data.ReportsRepository;
import my.edu.utar.navfix.member4.model.Report;

import java.util.List;

public class AdminReportsActivity extends Activity {
    private static final String[] STATUS_CHOICES = {AppSettings.PENDING, AppSettings.UNDER_REVIEW, AppSettings.IN_PROGRESS, AppSettings.RESOLVED};
    private ReportsRepository repository;
    private LinearLayout list;
    private TextView message;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.navfix_member4_activity_admin);
        repository = ReportsRepository.get(this);
        list = findViewById(R.id.navfix_admin_list);
        message = findViewById(R.id.navfix_admin_message);
        findViewById(R.id.navfix_admin_refresh).setOnClickListener(view -> refresh());
        refresh();
    }

    // The database decides who is an admin; the Android screen is not a security boundary.
    private void refresh() {
        list.removeAllViews();
        message.setText("Checking administrator permission...");
        repository.isAdmin(new ReportsRepository.Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean isAdmin) {
                if (!isAdmin) {
                    message.setText("This account is not an administrator");
                    return;
                }
                loadReports();
            }

            @Override
            public void onError(String error) {
                message.setText(error);
            }
        });
    }

    private void loadReports() {
        repository.getAllReportsForAdmin(new ReportsRepository.Callback<List<Report>>() {
            @Override
            public void onSuccess(List<Report> reports) {
                message.setText(reports.size() + " report(s) · tap to update status");
                list.removeAllViews();
                for (Report report : reports) {
                    LinearLayout card = UiHelpers.card(AdminReportsActivity.this);
                    card.addView(UiHelpers.text(AdminReportsActivity.this,
                            report.displayId() + " · " + report.roomId + " · " + report.facilityName,
                            16, true, Color.rgb(21, 39, 67)));
                    TextView subtitle = UiHelpers.text(AdminReportsActivity.this,
                            report.status + " · " + report.issueType, 13, false, Color.rgb(102, 117, 140));
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
                    params.topMargin = UiHelpers.dp(AdminReportsActivity.this, 6);
                    card.addView(subtitle, params);
                    card.setOnClickListener(view -> showStatusDialog(report));
                    list.addView(card);
                }
            }

            @Override
            public void onError(String error) {
                message.setText(error);
            }
        });
    }

    private void showStatusDialog(Report report) {
        new AlertDialog.Builder(this)
                .setTitle("Update " + report.displayId())
                .setSingleChoiceItems(STATUS_CHOICES, -1, (dialog, which) -> {
                    dialog.dismiss();
                    String chosen = STATUS_CHOICES[which];
                    new AlertDialog.Builder(this)
                            .setMessage("Change this report's status to " + chosen + "?")
                            .setNegativeButton("Cancel", null)
                            .setPositiveButton("Update", (confirm, button) -> {
                                repository.updateStatus(report.id, chosen, new ReportsRepository.Callback<Report>() {
                                    @Override
                                    public void onSuccess(Report updated) {
                                        Toast.makeText(AdminReportsActivity.this, "Status updated", Toast.LENGTH_SHORT).show();
                                        refresh();
                                    }

                                    @Override
                                    public void onError(String error) {
                                        Toast.makeText(AdminReportsActivity.this, error, Toast.LENGTH_LONG).show();
                                    }
                                });
                            })
                            .show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
