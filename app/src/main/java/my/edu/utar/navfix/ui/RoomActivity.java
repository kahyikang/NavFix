package my.edu.utar.navfix.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import my.edu.utar.navfix.R;
import my.edu.utar.navfix.data.ReportStore;
import my.edu.utar.navfix.data.RoomRepository;
import my.edu.utar.navfix.member4.data.ReportsRepository;
import my.edu.utar.navfix.model.Room;

public class RoomActivity extends AppCompatActivity {

    private String code;
    private String name;
    private RoomLayoutView view;

    // Open a facility layout only when the selected room has a matching template.
    public static void open(Context c, String roomId, String roomName) {
        if (!RoomRepository.hasLayout(roomId)) {
            Toast.makeText(c, "The facility map for " + roomId + " is not available yet",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        Intent i = new Intent(c, RoomActivity.class);
        i.putExtra("room_code", roomId);
        i.putExtra("room_name", roomName);
        c.startActivity(i);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room);

        code = getIntent().getStringExtra("room_code");
        if (code == null) code = "N109";
        name = getIntent().getStringExtra("room_name");
        view = findViewById(R.id.roomView);
        // Return to the selected room on the building floor map.
        findViewById(R.id.room_back).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        ReportStore.refresh(this);   // local data first, so the screen shows instantly
        showRoom();

        // Shared dots from Supabase: open_count > 0 means the facility has an unresolved report
        ReportsRepository.get(this).getFacilityOpenCounts(
                new ReportsRepository.Callback<Map<String, Integer>>() {
                    @Override
                    public void onSuccess(Map<String, Integer> counts) {
                        Set<String> ids = new HashSet<>();
                        String prefix = code + "|";
                        for (Map.Entry<String, Integer> e : counts.entrySet()) {
                            if (e.getKey().startsWith(prefix) && e.getValue() > 0) {
                                ids.add(e.getKey().substring(prefix.length()));
                            }
                        }
                        ReportStore.setReported(ids);
                        showRoom();
                    }

                    @Override
                    public void onError(String message) {
                        // Keep the local issue dots when the network is unavailable.
                    }
                });
    }

    private void showRoom() {
        Room room = RoomRepository.get(code, name);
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
