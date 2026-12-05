package my.edu.utar.navfix.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

import my.edu.utar.navfix.R;
import my.edu.utar.navfix.data.AppDatabase;
import my.edu.utar.navfix.data.Report;
import my.edu.utar.navfix.data.ReportDao;
import my.edu.utar.navfix.member4.data.ReportsRepository;
import my.edu.utar.navfix.member4.ui.MyReportsActivity;

public class ReportFormActivity extends AppCompatActivity {

    private ImageView ivPhoto;
    private TextView tvPhotoHint;
    private Spinner spIssueType;
    private EditText etDescription;
    private String roomCode, roomName, facilityId, facilityLabel;
    private String photoPath;     // saved copy of the photo
    private Report draft;         // existing draft for this facility, or null
    private ReportDao dao;
    private File cameraFile;

    private final ActivityResultLauncher<String> pickPhoto =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null) return;
                String path = copyToInternalStorage(uri);
                if (path != null) {
                    photoPath = path;
                    showPhoto();
                } else {
                    Toast.makeText(this, "Could not load the photo", Toast.LENGTH_SHORT).show();
                }
            });

    private final ActivityResultLauncher<Uri> takePhoto =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && cameraFile != null) {
                    photoPath = cameraFile.getAbsolutePath();
                    showPhoto();
                } else if (cameraFile != null) {
                    cameraFile.delete();   // user cancelled, remove the empty file
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_form);

        dao = AppDatabase.get(this).reportDao();

        roomCode = getIntent().getStringExtra("room_code");
        roomName = getIntent().getStringExtra("room_name");
        facilityId = getIntent().getStringExtra("facility_id");
        facilityLabel = getIntent().getStringExtra("facility_label");

        ((TextView) findViewById(R.id.tvRoomCode)).setText(roomCode);
        ((TextView) findViewById(R.id.tvRoomName)).setText(roomName);
        ((TextView) findViewById(R.id.tvFacility)).setText(facilityId + " · " + facilityLabel);

        spIssueType = findViewById(R.id.spIssueType);
        etDescription = findViewById(R.id.etDescription);
        ivPhoto = findViewById(R.id.ivPhoto);
        tvPhotoHint = findViewById(R.id.tvPhotoHint);

        // Reopen the saved draft for this facility, including its local photo.
        draft = dao.findDraft(facilityId);
        if (draft != null) {
            etDescription.setText(draft.description);
            for (int i = 0; i < spIssueType.getCount(); i++) {
                if (spIssueType.getItemAtPosition(i).toString().equals(draft.issueType)) {
                    spIssueType.setSelection(i);
                    break;
                }
            }
            if (draft.photoPath != null && new File(draft.photoPath).exists()) {
                photoPath = draft.photoPath;
                showPhoto();
            }
        }

        findViewById(R.id.photoBox).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle("Add photo")
                        .setItems(new String[]{"Take photo", "Choose from gallery"}, (d, which) -> {
                            if (which == 0) launchCamera();
                            else pickPhoto.launch("image/*");
                        })
                        .show());
        // The back arrow returns to the selected room layout.
        findViewById(R.id.report_back).setOnClickListener(v -> finish());
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());

        findViewById(R.id.btnDraft).setOnClickListener(v -> {
            save("DRAFT");
            Toast.makeText(this, "Draft saved", Toast.LENGTH_SHORT).show();
            finish();
        });

        findViewById(R.id.btnSubmit).setOnClickListener(v -> {
            if (etDescription.getText().toString().trim().isEmpty()) {
                etDescription.setError("Please describe the issue");
                return;
            }
            Button btn = (Button) v;
            btn.setEnabled(false);
            btn.setText("Submitting...");

            Report local = save("DRAFT");   // keep a local copy first so nothing is lost

            // The remote model is separate from the local Room database entity.
            my.edu.utar.navfix.member4.model.Report remote =
                    new my.edu.utar.navfix.member4.model.Report();
            remote.roomId = roomCode;
            remote.facilityId = facilityId;
            remote.facilityName = facilityLabel;
            remote.issueType = local.issueType;
            remote.description = local.description;

            // FileProvider lets the uploader read the saved photo's type and contents.
            Uri photoUri = null;
            if (local.photoPath != null) {
                photoUri = FileProvider.getUriForFile(this,
                        getPackageName() + ".fileprovider", new File(local.photoPath));
            }

            ReportsRepository.get(this).submitReport(remote, photoUri,
                    new ReportsRepository.Callback<my.edu.utar.navfix.member4.model.Report>() {
                        @Override
                        public void onSuccess(my.edu.utar.navfix.member4.model.Report created) {
                            local.status = "SUBMITTED";
                            dao.update(local);
                            Toast.makeText(ReportFormActivity.this, "Report submitted",
                                    Toast.LENGTH_SHORT).show();

                            // Open My Report only after the server accepts the submission.
                            Intent reportsIntent = new Intent(ReportFormActivity.this,
                                    MyReportsActivity.class);
                            reportsIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                                    | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                            startActivity(reportsIntent);
                            finish();
                        }

                        @Override
                        public void onError(String message) {
                            // Submission failed, but the report draft remains on this device.
                            new AlertDialog.Builder(ReportFormActivity.this)
                                    .setTitle("Report not submitted")
                                    .setMessage("Your report is saved as a draft. " + message)
                                    .setPositiveButton("OK", null)
                                    .show();
                            btn.setEnabled(true);
                            btn.setText("Submit");
                        }
                    });
        });
    }

    private Report save(String status) {
        Report r = (draft != null) ? draft : new Report();
        r.roomCode = roomCode;
        r.roomName = roomName;
        r.facilityId = facilityId;
        r.facilityLabel = facilityLabel;
        r.issueType = spIssueType.getSelectedItem().toString();
        r.description = etDescription.getText().toString().trim();
        r.photoPath = photoPath;
        r.status = status;
        r.createdAt = System.currentTimeMillis();

        if (draft != null) dao.update(r);
        else r.id = (int) dao.insert(r);
        draft = r;
        return r;
    }

    private void showPhoto() {
        ivPhoto.setImageURI(Uri.fromFile(new File(photoPath)));
        ivPhoto.setVisibility(View.VISIBLE);
        tvPhotoHint.setVisibility(View.GONE);
    }

    // Copy the picked photo into the app's own storage so it stays available later
    private String copyToInternalStorage(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) return null;
            File dir = new File(getFilesDir(), "reports");
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, UUID.randomUUID() + ".jpg");
            try (OutputStream os = new FileOutputStream(out)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) os.write(buf, 0, n);
            }
            return out.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    private void launchCamera() {
        try {
            File dir = new File(getFilesDir(), "reports");
            if (!dir.exists()) dir.mkdirs();
            cameraFile = new File(dir, UUID.randomUUID() + ".jpg");
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", cameraFile);
            takePhoto.launch(uri);
        } catch (Exception e) {
            Toast.makeText(this, "Camera not available", Toast.LENGTH_SHORT).show();
        }
    }
}
