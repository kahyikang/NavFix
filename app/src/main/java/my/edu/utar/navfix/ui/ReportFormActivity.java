package my.edu.utar.navfix.ui;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import my.edu.utar.navfix.R;
import my.edu.utar.navfix.data.ReportStore;

public class ReportFormActivity extends AppCompatActivity {

    private Uri photoUri;
    private ImageView ivPhoto;
    private TextView tvPhotoHint;
    private Spinner spIssueType;
    private EditText etDescription;
    private String roomCode, facilityId, facilityLabel;

    private final ActivityResultLauncher<String> pickPhoto =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    photoUri = uri;
                    ivPhoto.setImageURI(uri);
                    ivPhoto.setVisibility(View.VISIBLE);
                    tvPhotoHint.setVisibility(View.GONE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_form);

        roomCode = getIntent().getStringExtra("room_code");
        facilityId = getIntent().getStringExtra("facility_id");
        facilityLabel = getIntent().getStringExtra("facility_label");

        ((TextView) findViewById(R.id.tvRoomCode)).setText(roomCode);
        ((TextView) findViewById(R.id.tvRoomName)).setText(getIntent().getStringExtra("room_name"));
        ((TextView) findViewById(R.id.tvFacility)).setText(facilityId + " · " + facilityLabel);

        spIssueType = findViewById(R.id.spIssueType);
        etDescription = findViewById(R.id.etDescription);
        ivPhoto = findViewById(R.id.ivPhoto);
        tvPhotoHint = findViewById(R.id.tvPhotoHint);

        findViewById(R.id.photoBox).setOnClickListener(v -> pickPhoto.launch("image/*"));
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());

        findViewById(R.id.btnDraft).setOnClickListener(v -> {
            //TODO: save to Room DB
            Toast.makeText(this, "Draft saved (not stored yet)", Toast.LENGTH_SHORT).show();
            finish();
        });

        findViewById(R.id.btnSubmit).setOnClickListener(v -> {
            String desc = etDescription.getText().toString().trim();
            if (desc.isEmpty()) {
                etDescription.setError("Please describe the issue");
                return;
            }
            //TODO: send to shared backend
            ReportStore.markReported(facilityId);
            Toast.makeText(this, "Report submitted", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}