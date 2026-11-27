package my.edu.utar.navfix.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import my.edu.utar.navfix.R;
import my.edu.utar.navfix.data.ReportStore;
import my.edu.utar.navfix.data.RoomRepository;
import my.edu.utar.navfix.model.Room;

public class RoomActivity extends AppCompatActivity {

    private String code;
    private RoomLayoutView view;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room);

        code = getIntent().getStringExtra("room_code");
        if (code == null) code = "NF-002";
        view = findViewById(R.id.roomView);
    }

    @Override
    protected void onResume() {
        super.onResume();
        ReportStore.refresh(this);
        Room room = RoomRepository.get(code);
        if (room == null) { finish(); return; }

        ((TextView) findViewById(R.id.tvRoomCode)).setText(room.code);
        ((TextView) findViewById(R.id.tvRoomName)).setText(room.name);

        view.setRoom(room);
        view.setOnFacilityClickListener(f -> {
            Intent i = new Intent(this, ReportFormActivity.class);
            i.putExtra("room_code", room.code);
            i.putExtra("room_name", room.name);
            i.putExtra("facility_id", f.id);
            i.putExtra("facility_label", f.label);
            startActivity(i);
        });
    }
}