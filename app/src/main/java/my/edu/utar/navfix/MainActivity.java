package my.edu.utar.navfix;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.activity.OnBackPressedCallback;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import my.edu.utar.navfix.ui.RoomActivity;
import my.edu.utar.navfix.navigation.NavigationActivity;
import my.edu.utar.navfix.member4.ui.MyReportsActivity;
import my.edu.utar.navfix.member4.data.ReportsRepository;

/** Home screen: search, floor switch, interactive floor map, floor overview and room details. */
public class MainActivity extends AppCompatActivity {

    private EditText searchInput;
    private View mapPanel, resultsPanel, categoryRow;
    private TextView resultCount, categoryName;
    private FloorMapView mapView;
    private MaterialButton btnGround, btnFirst;
    private ResultAdapter adapter;

    private final Bitmap[] plans = new Bitmap[2];
    private int currentFloor = -1;
    private boolean suppressWatcher = false;
    private Room.Type categoryType;
    private BottomSheetDialog sheet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        searchInput = findViewById(R.id.search_input);
        mapPanel = findViewById(R.id.map_panel);
        resultsPanel = findViewById(R.id.results_panel);
        categoryRow = findViewById(R.id.category_row);
        categoryName = findViewById(R.id.category_name);
        resultCount = findViewById(R.id.result_count);
        mapView = findViewById(R.id.floor_map);
        btnGround = findViewById(R.id.btn_ground);
        btnFirst = findViewById(R.id.btn_first);
        ListView list = findViewById(R.id.result_list);

        ((MiniMapView) findViewById(R.id.mini_map)).setMap(mapView);
        mapView.setOnRoomTappedListener(this::showRoomSheet);

        btnGround.setOnClickListener(v -> showFloor(0));
        btnFirst.setOnClickListener(v -> showFloor(1));

        adapter = new ResultAdapter();
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, pos, id) -> {
            Room room = adapter.getItem(pos);
            if (room != null) locateRoom(room);
        });
        categoryRow.setOnClickListener(v -> {
            if (categoryType != null) showMatchesOnMap(RoomRepository.byType(categoryType));
        });

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                if (!suppressWatcher) onQueryChanged(s.toString().trim());
            }
        });
        searchInput.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                showMatchesOnMap(RoomRepository.search(searchInput.getText().toString()));
                return true;
            }
            return false;
        });

        BottomNavigationView nav = findViewById(R.id.bottom_nav);
        nav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_reports) {
                // Open the shared report history without replacing the Map screen.
                startActivity(new Intent(this, MyReportsActivity.class));
                return false;
            }
            return true;
        });

        showFloor(0);
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Close room details before leaving the main screen.
                if (sheet != null && sheet.isShowing()) {
                    sheet.dismiss();
                } else if (resultsPanel.getVisibility() == View.VISIBLE) {
                    // Return to the floor plan when the search results are open.
                    searchInput.setText("");
                    showPanel(false);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        ReportsRepository.get(this).getRoomOpenCounts(
                new ReportsRepository.Callback<Map<String, Integer>>() {
                    @Override
                    public void onSuccess(Map<String, Integer> counts) {
                        RoomRepository.setIssueCounts(counts);
                        mapView.invalidate();
                    }

                    @Override
                    public void onError(String message) { /* offline: keep the current dots */ }
                });
    }

    // ---------- floors & search ----------
    private void showFloor(int floor) {
        btnGround.setChecked(floor == 0);
        btnFirst.setChecked(floor == 1);
        if (floor == currentFloor) return;
        currentFloor = floor;
        mapView.setFloor(plan(floor), RoomRepository.byFloor(floor));
    }

    private Bitmap plan(int floor) {
        if (plans[floor] == null) {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inScaled = false;                       // keep the full-resolution plan
            plans[floor] = BitmapFactory.decodeResource(getResources(),
                    floor == 0 ? R.drawable.plan_ground : R.drawable.plan_first, opts);
        }
        return plans[floor];
    }

    private void onQueryChanged(String query) {
        if (query.isEmpty()) {
            mapView.setHighlights(new ArrayList<>());
            showPanel(false);
            return;
        }
        List<Room> results = RoomRepository.search(query);
        adapter.clear();
        adapter.addAll(results);
        adapter.notifyDataSetChanged();

        resultCount.setText(results.isEmpty() ? getString(R.string.no_results)
                : getString(results.size() == 1 ? R.string.matching_one : R.string.matching_many, results.size()));
        categoryType = RoomRepository.matchCategory(query);
        categoryRow.setVisibility(categoryType != null ? View.VISIBLE : View.GONE);
        if (categoryType != null) categoryName.setText(categoryType.title);
        showPanel(true);
    }

    private void showPanel(boolean results) {
        resultsPanel.setVisibility(results ? View.VISIBLE : View.GONE);
        mapPanel.setVisibility(results ? View.GONE : View.VISIBLE);
    }

    /** Result tapped: show its floor, outline the room, centre on it and open its details. */
    private void locateRoom(Room room) {
        hideKeyboard();
        showPanel(false);
        showFloor(room.floor);
        List<String> ids = new ArrayList<>();
        ids.add(room.id);
        mapView.setHighlights(ids);
        mapView.post(() -> {
            mapView.centerOn(room, 0.25f);   // keep the room visible above the bottom sheet
            showRoomSheet(room);
        });
    }

    /** Category tapped / keyboard "search": outline every match on the map. */
    private void showMatchesOnMap(List<Room> matches) {
        hideKeyboard();
        showPanel(false);
        if (matches.isEmpty()) return;
        List<String> ids = new ArrayList<>();
        for (Room r : matches) ids.add(r.id);
        Room first = matches.get(0);
        showFloor(first.floor);
        mapView.setHighlights(ids);
        mapView.post(() -> mapView.centerOn(first));
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(searchInput.getWindowToken(), 0);
        searchInput.clearFocus();
    }

    // ---------- room details bottom sheet ----------
    private void showRoomSheet(Room room) {
        if (sheet != null) sheet.dismiss();
        mapView.setSelected(room.id);

        View v = LayoutInflater.from(this).inflate(R.layout.sheet_room_details, null);
        ((TextView) v.findViewById(R.id.sheet_title)).setText(room.id);
        ((TextView) v.findViewById(R.id.sheet_floor)).setText(room.floorName());
        ((TextView) v.findViewById(R.id.sheet_type)).setText(room.type.title);
        ((TextView) v.findViewById(R.id.sheet_detail)).setText(room.name);
        if (room.occupant != null) {
            ((TextView) v.findViewById(R.id.sheet_lecturer)).setText(room.occupant);
        } else {
            v.findViewById(R.id.row_lecturer).setVisibility(View.GONE);
        }
        int issues = RoomRepository.getIssueCount(room.id);
        ((TextView) v.findViewById(R.id.sheet_status)).setText(issues == 0
                ? getString(R.string.no_issues)
                : getString(issues == 1 ? R.string.issue_one : R.string.issue_many, issues));

        v.findViewById(R.id.btn_get_directions).setOnClickListener(b -> {
            // Request the starting room before opening the route screen.
            sheet.dismiss();
            showStartingPointDialog(room.id);
        });
        v.findViewById(R.id.btn_report_issue).setOnClickListener(b -> {
            sheet.dismiss();
            RoomActivity.open(this, room.id, room.name);
        });

        sheet = new BottomSheetDialog(this);
        sheet.setContentView(v);
        sheet.setOnDismissListener(d -> mapView.setSelected(null));
        sheet.show();
    }


    // Ask for a known starting room while the user is still on the floor map.
    private void showStartingPointDialog(String destinationId) {
        View popup = LayoutInflater.from(this).inflate(R.layout.dialog_navfix_starting_point, null);
        EditText roomInput = popup.findViewById(R.id.dialog_start_room);
        MaterialButton startButton = popup.findViewById(R.id.dialog_start_navigate);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(popup).create();
        dialog.setOnShowListener(ignored -> {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }
        });
        startButton.setOnClickListener(button -> {
            String startId = roomInput.getText().toString().trim().toUpperCase(Locale.ROOT);
            // Accept the office code with or without its hyphen, but do not
            // allow internal corridor-graph node IDs as starting rooms.
            if (startId.matches("NG[0-9]{3}")
                    || startId.matches("NF[0-9]{3}[A-D]?")) {
                startId = startId.substring(0, 2) + "-" + startId.substring(2);
            }
            boolean knownRoom = false;
            for (int floor = 0; floor < 2; floor++) {
                for (Room candidate : RoomRepository.byFloor(floor)) {
                    if (candidate.id.equals(startId)
                            && !candidate.id.startsWith("STAIRS-")) {
                        knownRoom = true;
                        break;
                    }
                }
            }
            if (!knownRoom) {
                roomInput.setError("Enter a valid room number");
                return;
            }

            // Open navigation with both endpoints; no additional popup is needed.
            Intent intent = new Intent(this, NavigationActivity.class);
            intent.putExtra(NavigationActivity.EXTRA_START_ID, startId);
            intent.putExtra(NavigationActivity.EXTRA_DESTINATION_ID, destinationId);
            dialog.dismiss();
            startActivity(intent);
        });
        dialog.show();
    }

    // ---------- search result list ----------
    private class ResultAdapter extends ArrayAdapter<Room> {
        ResultAdapter() {
            super(MainActivity.this, 0, new ArrayList<>());
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            View row = convertView != null ? convertView
                    : LayoutInflater.from(getContext()).inflate(R.layout.item_result, parent, false);
            Room r = getItem(position);
            if (r == null) return row;
            ((TextView) row.findViewById(R.id.item_badge)).setText(r.label);
            ((TextView) row.findViewById(R.id.item_name)).setText(r.occupant != null
                    ? r.name + " - " + r.occupant : r.name);
            ((TextView) row.findViewById(R.id.item_floor)).setText(r.floorName());
            return row;
        }
    }
}
