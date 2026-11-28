package my.edu.utar.navfix.member4.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import my.edu.utar.navfix.member4.AppSettings;
import my.edu.utar.navfix.R;
import my.edu.utar.navfix.member4.data.ReportsRepository;
import my.edu.utar.navfix.member4.model.Report;
import my.edu.utar.navfix.member4.model.ReportDraft;

import java.util.List;
import java.util.Map;

public class Member4DemoActivity extends Activity {
    private ReportsRepository repository;
    private TextView message;
    private long latestDraftId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.navfix_member4_activity_demo);
        repository = ReportsRepository.get(this);
        message = findViewById(R.id.navfix_demo_message);
        message.setText(AppSettings.DEMO_MODE ? "SQLite demo mode · sample data is not from UTAR" : "Live backend mode · sign in before submitting");

        findViewById(R.id.navfix_demo_reports).setOnClickListener(view -> startActivity(new Intent(this, MyReportsActivity.class)));
        findViewById(R.id.navfix_demo_login).setOnClickListener(view -> startActivity(new Intent(this, SignInActivity.class)));
        findViewById(R.id.navfix_demo_admin).setOnClickListener(view -> startActivity(new Intent(this, AdminReportsActivity.class)));
        findViewById(R.id.navfix_demo_add).setOnClickListener(view -> addSampleReport());
        findViewById(R.id.navfix_demo_draft).setOnClickListener(view -> saveSampleDraft());
        findViewById(R.id.navfix_demo_drafts).setOnClickListener(view -> viewDrafts());
        findViewById(R.id.navfix_demo_counts).setOnClickListener(view -> viewCounts());
    }

    // Test Member 3's future Submit button without needing their screen yet.
    private void addSampleReport() {
        Report report = new Report();
        report.roomId = "N109";
        report.facilityId = "N109-S03-KB";
        report.facilityName = "Keyboard";
        report.issueType = "Equipment malfunction";
        report.description = "Test report created by Member 4";
        repository.submitReport(report, null, new ReportsRepository.Callback<Report>() {
            @Override
            public void onSuccess(Report result) {
                message.setText("Submitted " + result.displayId() + ". Open My Reports to check it.");
            }

            @Override
            public void onError(String error) {
                message.setText(error);
            }
        });
    }

    // Verify that an SQLite draft can be inserted and updated using the same ID.
    private void saveSampleDraft() {
        ReportDraft draft = new ReportDraft();
        draft.draftId = latestDraftId > 0 ? latestDraftId : 0;
        draft.roomId = "N109";
        draft.facilityId = "N109-S03-KB";
        draft.facilityName = "Keyboard";
        draft.issueType = "Equipment malfunction";
        draft.description = latestDraftId > 0 ? "Updated test draft" : "Initial test draft";
        repository.saveDraft(draft, new ReportsRepository.Callback<Long>() {
            @Override
            public void onSuccess(Long id) {
                latestDraftId = id;
                message.setText("Saved draft #" + id + ". Tap again to update it.");
            }

            @Override
            public void onError(String error) {
                message.setText(error);
            }
        });
    }

    private void viewDrafts() {
        repository.getDrafts(new ReportsRepository.Callback<List<ReportDraft>>() {
            @Override
            public void onSuccess(List<ReportDraft> drafts) {
                if (drafts.isEmpty()) {
                    message.setText("No saved drafts");
                    return;
                }
                ReportDraft first = drafts.get(0);
                new android.app.AlertDialog.Builder(Member4DemoActivity.this)
                        .setTitle(drafts.size() + " saved draft(s)")
                        .setMessage("Latest: #" + first.draftId + " · " + first.roomId + " · " + first.description)
                        .setNegativeButton("Close", null)
                        .setPositiveButton("Delete latest", (dialog, which) -> {
                            repository.deleteDraft(first.draftId, new ReportsRepository.Callback<Boolean>() {
                                @Override
                                public void onSuccess(Boolean result) {
                                    if (first.draftId == latestDraftId) {
                                        latestDraftId = -1;
                                    }
                                    message.setText("Deleted draft #" + first.draftId);
                                }

                                @Override
                                public void onError(String error) {
                                    message.setText(error);
                                }
                            });
                        }).show();
            }

            @Override
            public void onError(String error) {
                message.setText(error);
            }
        });
    }

    private void viewCounts() {
        repository.getRoomOpenCounts(new ReportsRepository.Callback<Map<String, Integer>>() {
            @Override
            public void onSuccess(Map<String, Integer> counts) {
                message.setText("Open issue counts: " + counts.toString());
            }

            @Override
            public void onError(String error) {
                message.setText(error);
            }
        });
    }
}
