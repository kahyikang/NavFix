package my.edu.utar.navfix;

import android.os.Bundle;
import android.graphics.PointF;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.RadioGroup;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import my.edu.utar.navfix.navigation.NavigationGraph;
import my.edu.utar.navfix.navigation.NavigationGraphFactory;
import my.edu.utar.navfix.navigation.NavigationManager;
import my.edu.utar.navfix.navigation.NavigationNode;
import my.edu.utar.navfix.navigation.NavigationInstructions;

public class MainActivity extends AppCompatActivity {

    private ZoomableImageView ivFloorMap;
    private TextView tvFloorTitle;

    private Button btnGroundFloor;
    private Button btnFirstFloor;
    private Button btnFindRoute;

    private Spinner spinnerStart;
    private Spinner spinnerDestination;

    private RadioGroup radioNavigationMode;

    private ArrayList<String> locations;
    private ArrayAdapter<String> locationAdapter;

    private NavigationGraph navigationGraph;
    private NavigationManager navigationManager;

    // Store the calculated route
    private List<NavigationNode> currentRoute;
    private List<String> instructions;
    private TextView routeInstruction;
    private Button previousStep;
    private Button nextStep;
    private int displayedFloor;
    private int step;
    private boolean routeSubmitted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        // Connect XML components
        ivFloorMap = findViewById(R.id.ivFloorMap);
        tvFloorTitle = findViewById(R.id.tvFloorTitle);

        btnGroundFloor = findViewById(R.id.btnGroundFloor);
        btnFirstFloor = findViewById(R.id.btnFirstFloor);
        btnFindRoute = findViewById(R.id.btnFindRoute);

        spinnerStart = findViewById(R.id.spinnerStart);
        spinnerDestination = findViewById(R.id.spinnerDestination);

        radioNavigationMode = findViewById(R.id.radioNavigationMode);

        // Create navigation graph and manager
        navigationGraph = NavigationGraphFactory.createGraph();
        navigationManager = new NavigationManager(navigationGraph);

        routeInstruction = findViewById(R.id.routeInstruction);
        previousStep = findViewById(R.id.previousStep);
        nextStep = findViewById(R.id.nextStep);
        previousStep.setOnClickListener(v -> showStep(step - 1));
        nextStep.setOnClickListener(v -> showStep(step + 1));
        radioNavigationMode.setOnCheckedChangeListener((group, id) -> {
            if (routeSubmitted) findRoute();
        });

        // Load locations
        loadLocations();
        if (savedInstanceState == null) {
            selectLocation(spinnerStart, "N004");
            selectLocation(spinnerDestination, "N109");
        }

        // Display Ground Floor by default
        showGroundFloor();

        // Floor selection buttons
        btnGroundFloor.setOnClickListener(v -> showGroundFloor());
        btnFirstFloor.setOnClickListener(v -> showFirstFloor());

        btnFindRoute.setOnClickListener(v -> findRoute());
        if (savedInstanceState != null) {
            radioNavigationMode.post(() -> {
                if (savedInstanceState.getBoolean("routeActive")) {
                    findRoute();
                    showStep(savedInstanceState.getInt("step"));
                }
                showFloor(savedInstanceState.getInt("floor"));
            });
        }
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean("routeActive", routeSubmitted);
        state.putInt("step", step);
        state.putInt("floor", displayedFloor);
    }

    private void showGroundFloor() {
        showFloor(0);
    }

    private void showFirstFloor() {
        showFloor(1);
    }

    private void showFloor(int floor) {
        if (displayedFloor != floor) {
            ivFloorMap.setImageResource(floor == 0
                    ? R.drawable.ground_floor_map : R.drawable.first_floor_map);
        }
        displayedFloor = floor;
        tvFloorTitle.setText(floorName(floor));
        drawRouteOnCurrentFloor(floor);
    }

    private static String floorName(int floor) {
        return floor == 0 ? "Ground Floor" : "First Floor";
    }

    // =================================
    // LOAD AVAILABLE LOCATIONS
    // =================================

    private void loadLocations() {

        locations = new ArrayList<>();

        // Ground Floor classrooms and laboratories
        for (int i = 1; i <= 12; i++) {
            addLocationOption(
                    String.format(Locale.ROOT, "N%03d", i),
                    "Ground Floor"
            );
        }

        // Ground Floor offices
        for (int i = 1; i <= 52; i++) {
            addLocationOption(
                    String.format(Locale.ROOT, "NG%03d", i),
                    "Ground Floor"
            );
        }

        // Ground Floor other locations
        addLocationOption("CAFE", "Cafe");

        addLocationOption("NGT1", "Ground Floor - Female WC");
        addLocationOption("NGT2", "Ground Floor - Male WC");
        addLocationOption("NGT3", "Ground Floor - WC");
        addLocationOption("NGT4", "Ground Floor - Male WC");
        addLocationOption("NGT5", "Ground Floor - Female WC");
        addLocationOption("NGT6", "Ground Floor - Female WC");
        addLocationOption("NGT7", "Ground Floor - Male WC");

        // First Floor classrooms and laboratories
        for (int i = 101; i <= 112; i++) {
            addLocationOption(
                    String.format(Locale.ROOT, "N%03d", i),
                    "First Floor"
            );
        }

        // First Floor offices NF001-NF021
        for (int i = 1; i <= 21; i++) {
            addLocationOption(
                    String.format(Locale.ROOT, "NF%03d", i),
                    "First Floor"
            );
        }

        // Special First Floor offices
        addLocationOption("NF022", "Faculty General Office");
        addLocationOption("NF022A", "First Floor");
        addLocationOption("NF022B", "First Floor");
        addLocationOption("NF022C", "First Floor");
        addLocationOption("NF022D", "First Floor");
        addLocationOption("NF023", "Meeting Room");

        // First Floor offices NF024-NF042
        for (int i = 24; i <= 42; i++) {
            addLocationOption(
                    String.format(Locale.ROOT, "NF%03d", i),
                    "First Floor"
            );
        }

        // First Floor pantry
        addLocationOption("NFP1", "Pantry 1");

        // First Floor toilets
        addLocationOption("NFT1", "First Floor - Female WC");
        addLocationOption("NFT2", "First Floor - Male WC");
        addLocationOption("NFT3", "First Floor - WC");
        addLocationOption("NFT4", "First Floor - Male WC");
        addLocationOption("NFT5", "First Floor - Female WC");
        addLocationOption("NFT6", "First Floor - Female WC");
        addLocationOption("NFT7", "First Floor - Male WC");

        // Staircases
        for (int i = 1; i <= 4; i++) {

            addLocationOption(
                    "G_STAIR_" + i,
                    "Ground Floor - Staircase " + i
            );

            addLocationOption(
                    "F_STAIR_" + i,
                    "First Floor - Staircase " + i
            );
        }

        // Slopes
        addLocationOption("G_SLOPE", "Ground Floor - Slope");
        addLocationOption("F_SLOPE", "First Floor - Slope");

        locationAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                locations
        );

        locationAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerStart.setAdapter(locationAdapter);
        spinnerDestination.setAdapter(locationAdapter);
    }

    // =================================
    // ADD LOCATION OPTION
    // =================================

    private void addLocationOption(String id, String description) {

        locations.add(id + " - " + description);
    }

    // =================================
    // GET LOCATION ID FROM SPINNER
    // =================================

    private void selectLocation(Spinner spinner, String id) {
        for (int i = 0; i < locations.size(); i++) {
            if (locations.get(i).startsWith(id + " - ")) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private String getSelectedLocationId(Spinner spinner) {

        Object selectedItem = spinner.getSelectedItem();

        if (selectedItem == null) {
            return null;
        }

        String selectedLocation = selectedItem.toString();

        return selectedLocation.split(" - ", 2)[0].trim();
    }

    // =================================
    // FIND ROUTE
    // =================================

    private void findRoute() {

        String startId = getSelectedLocationId(spinnerStart);

        String destinationId =
                getSelectedLocationId(spinnerDestination);

        if (startId == null || destinationId == null) {

            Toast.makeText(
                    this,
                    "Please select a starting point and destination.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        routeSubmitted = true;

        // Select navigation mode
        int selectedMode =
                radioNavigationMode.getCheckedRadioButtonId();

        if (selectedMode == R.id.radioStepFree) {

            navigationManager.setNavigationMode(
                    NavigationManager.NavigationMode.STEP_FREE
            );

        } else {

            navigationManager.setNavigationMode(
                    NavigationManager.NavigationMode.SHORTEST
            );
        }

        // Set starting point and destination
        if (!navigationManager.setStartingPoint(startId)
                || !navigationManager.setDestination(destinationId)) {
            showNoRoute("One of the locations is missing from the floor map.");
            return;
        }

        // Calculate route using Dijkstra
        List<NavigationNode> route =
                navigationManager.calculateRoute();

        if (route.isEmpty()) {
            showNoRoute(selectedMode == R.id.radioStepFree
                    ? "No step-free route is available between these locations."
                    : "No route is available between these locations.");
            return;
        }

        currentRoute = new ArrayList<>(route);
        instructions = NavigationInstructions.generateInstructions(currentRoute, navigationGraph);
        findViewById(R.id.routeSteps).setVisibility(View.VISIBLE);
        showStep(0);
    }

    private void showNoRoute(String message) {
        currentRoute = null;
        ivFloorMap.clearRoute();
        findViewById(R.id.routeSteps).setVisibility(View.VISIBLE);
        routeInstruction.setText(message);
        previousStep.setEnabled(false);
        nextStep.setEnabled(false);
    }

    private void showStep(int index) {
        if (currentRoute == null || index < 0 || index >= currentRoute.size()) return;
        step = index;
        NavigationNode start = currentRoute.get(0);
        NavigationNode end = currentRoute.get(currentRoute.size() - 1);
        NavigationNode position = currentRoute.get(step);
        showFloor(position.getFloor());
        routeInstruction.setText(start.getId() + " → " + end.getId()
                + "  ·  " + floorName(position.getFloor()) + "\n"
                + (step + 1) + "/" + instructions.size() + "  " + instructions.get(step));
        previousStep.setEnabled(step > 0);
        nextStep.setEnabled(step + 1 < instructions.size());
    }

    private void drawRouteOnCurrentFloor(int floor) {
        if (currentRoute == null) {
            ivFloorMap.clearRoute();
            return;
        }

        List<List<PointF>> segments = new ArrayList<>();
        List<PointF> transitions = new ArrayList<>();
        List<PointF> segment = null;
        for (int i = 0; i < currentRoute.size(); i++) {
            NavigationNode node = currentRoute.get(i);
            if (node.getFloor() != floor) {
                segment = null;
                continue;
            }
            if (segment == null) {
                segment = new ArrayList<>();
                segments.add(segment);
            }
            segment.add(point(node));
            if ((i > 0 && currentRoute.get(i - 1).getFloor() != floor)
                    || (i + 1 < currentRoute.size() && currentRoute.get(i + 1).getFloor() != floor)) {
                transitions.add(point(node));
            }
        }

        NavigationNode start = currentRoute.get(0);
        NavigationNode end = currentRoute.get(currentRoute.size() - 1);
        ivFloorMap.setRoute(segments, transitions,
                start.getFloor() == floor ? point(start) : null,
                end.getFloor() == floor ? point(end) : null);
    }

    private static PointF point(NavigationNode node) {
        return new PointF(node.getX(), node.getY());
    }
}
