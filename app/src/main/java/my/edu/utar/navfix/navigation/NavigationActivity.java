package my.edu.utar.navfix.navigation;

import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import my.edu.utar.navfix.FloorMapView;
import my.edu.utar.navfix.R;
import my.edu.utar.navfix.RoomRepository;

public class NavigationActivity extends AppCompatActivity {
    public static final String EXTRA_DESTINATION_ID = "navfix_destination_id";
    public static final String EXTRA_START_ID = "navfix_start_id";
    private static final String STATE_STEP = "navfix_saved_step";
    private static final String STATE_MODE = "navfix_saved_mode";
    private static final String STATE_FLOOR = "navfix_saved_floor";

    private NavigationGraph graph;
    private NavigationManager manager;
    private FloorMapView routeMap;
    private TextView destinationTitle;
    private TextView routeMessage;
    private TextView stepCounter;
    private TextView routeNote;
    private TextView floorLabel;
    private TextView previousButton;
    private TextView nextButton;
    private MaterialButton shortestButton;
    private MaterialButton stepFreeButton;
    private String destinationId;
    private String startId;
    private int currentFloor = -1;
    private int currentStep;
    private boolean usesSlope;
    private boolean stepFreeMode;
    private List<NavigationNode> currentRoute = new ArrayList<>();
    private final List<RouteStep> steps = new ArrayList<>();
    private final Bitmap[] plans = new Bitmap[2];

    // Each instruction has its own floor and map focus point.
    private static final class RouteStep {
        final String instruction;
        final int floor;
        final NavigationNode focus;

        RouteStep(String instruction, int floor, NavigationNode focus) {
            this.instruction = instruction;
            this.floor = floor;
            this.focus = focus;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_navigation);

        // Navigation is built only from marked walkable segments, never guessed links.
        try {
            graph = MarkedRouteGraph.load(this);
        } catch (IllegalStateException error) {
            android.widget.Toast.makeText(this, error.getMessage(),
                    android.widget.Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        manager = new NavigationManager(graph);
        startId = getIntent().getStringExtra(EXTRA_START_ID);
        destinationId = getIntent().getStringExtra(EXTRA_DESTINATION_ID);
        startId = startId == null ? "" : startId.trim().toUpperCase(Locale.ROOT);
        destinationId = destinationId == null ? "" : destinationId.trim().toUpperCase(Locale.ROOT);

        // The dialog on the map must supply valid room IDs before this page opens.
        if (!manager.setStartingPoint(startId) || !manager.setDestination(destinationId)) {
            Toast.makeText(this, "This room is not mapped yet. Add its entrance and paths in the route editor.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        routeMap = findViewById(R.id.route_floor_map);
        destinationTitle = findViewById(R.id.route_destination);
        routeMessage = findViewById(R.id.route_message);
        routeNote = findViewById(R.id.route_caution);
        floorLabel = findViewById(R.id.route_floor_label);
        stepCounter = findViewById(R.id.route_step_count);
        previousButton = findViewById(R.id.route_previous);
        nextButton = findViewById(R.id.route_next);
        shortestButton = findViewById(R.id.route_mode_shortest_button);
        stepFreeButton = findViewById(R.id.route_mode_stepfree_button);
        destinationTitle.setText(startId + "  →  " + destinationId);

        findViewById(R.id.route_back).setOnClickListener(v -> finish());
        shortestButton.setOnClickListener(v -> setMode(false));
        stepFreeButton.setOnClickListener(v -> setMode(true));
        previousButton.setOnClickListener(v -> showStep(currentStep - 1));
        nextButton.setOnClickListener(v -> {
            if (currentStep == steps.size() - 1 && !steps.isEmpty()) {
                finish();
            } else {
                showStep(currentStep + 1);
            }
        });

        // Restore the route mode, current step, and its floor after activity recreation.
        boolean restoreMode = savedInstanceState != null
                && savedInstanceState.getBoolean(STATE_MODE, false);
        int restoreStep = savedInstanceState == null ? 0
                : savedInstanceState.getInt(STATE_STEP, 0);
        setMode(restoreMode);
        if (savedInstanceState != null && !steps.isEmpty()) {
            showStep(Math.min(restoreStep, steps.size() - 1));
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        // Android can recreate a screen when the device rotates or memory is reclaimed.
        state.putBoolean(STATE_MODE, stepFreeMode);
        state.putInt(STATE_STEP, currentStep);
        state.putInt(STATE_FLOOR, currentFloor);
        super.onSaveInstanceState(state);
    }

    private void setMode(boolean stepFree) {
        stepFreeMode = stepFree;
        styleModeButton(shortestButton, !stepFreeMode);
        styleModeButton(stepFreeButton, stepFreeMode);
        calculate();
    }

    private void styleModeButton(MaterialButton button, boolean selected) {
        int navy = getColor(R.color.navfix_navy);
        int white = getColor(R.color.navfix_white);
        button.setBackgroundTintList(ColorStateList.valueOf(selected ? navy : white));
        button.setTextColor(selected ? white : navy);
        button.setStrokeColor(ColorStateList.valueOf(navy));
        button.setStrokeWidth(selected ? 0 : dp(1));
    }

    private int dp(float value) {
        return (int) (getResources().getDisplayMetrics().density * value + 0.5f);
    }

    // Recalculate the route each time the user changes Shortest or Step-Free.
    private void calculate() {
        manager.setNavigationMode(stepFreeMode
                ? NavigationManager.NavigationMode.STEP_FREE
                : NavigationManager.NavigationMode.SHORTEST);
        currentRoute = manager.calculateRoute();
        steps.clear();
        usesSlope = false;

        if (currentRoute.isEmpty()) {
            showFloor(graph.getNode(startId).getFloor());
            routeMessage.setText("No route available for this mode.");
            routeNote.setVisibility(View.GONE);
            stepCounter.setText("Step");
            previousButton.setEnabled(false);
            nextButton.setEnabled(false);
            previousButton.setAlpha(0.45f);
            nextButton.setAlpha(0.45f);
            return;
        }

        buildSteps();
        // Keep a safety notice visible until the room entrances and routes are surveyed.
        if (!MarkedRouteGraph.isVerified()) {
            routeNote.setText(usesSlope
                    ? "Example route only. Verify the slope and walking connections on site."
                    : "Example route only. Verify the marked walking connections on site.");
            routeNote.setVisibility(View.VISIBLE);
        } else if (usesSlope) {
            routeNote.setText("Confirm slope suitability for your mobility needs.");
            routeNote.setVisibility(View.VISIBLE);
        } else {
            routeNote.setText("");
            routeNote.setVisibility(View.GONE);
        }
        showStep(0);
    }

    // Group graph nodes into clear corridor, floor-transfer and arrival instructions.
    private void buildSteps() {
        NavigationNode first = currentRoute.get(0);
        steps.add(new RouteStep("Start at " + startId, first.getFloor(), first));

        int i = 0;
        while (i < currentRoute.size() - 1) {
            NavigationNode from = currentRoute.get(i);
            NavigationNode next = currentRoute.get(i + 1);
            NavigationEdge edge = findEdge(from, next);
            if (from.getFloor() != next.getFloor()) {
                boolean slope = edge != null && "SLOPE".equalsIgnoreCase(edge.getConnectionType());
                usesSlope |= slope;
                steps.add(new RouteStep(slope
                        ? "Use the sloped passage to " + floorName(next.getFloor())
                        : "Use the staircase to " + floorName(next.getFloor()),
                        next.getFloor(), next));
                i++;
                continue;
            }

            int floor = from.getFloor();
            int j = i + 1;
            while (j < currentRoute.size() - 1
                    && currentRoute.get(j + 1).getFloor() == floor) {
                j++;
            }
            NavigationNode end = currentRoute.get(j);
            String landmark = end.getId().contains("SLOPE") ? "the sloped passage"
                    : end.getId().contains("STAIR") ? "the staircase"
                    : end.getId().equals(destinationId) ? destinationId
                    : "the next corridor junction";
            steps.add(new RouteStep(corridorInstruction(i, j, landmark),
                    floor, end));
            i = j;
        }

        NavigationNode destination = currentRoute.get(currentRoute.size() - 1);
        steps.add(new RouteStep("Arrive at " + destinationId,
                destination.getFloor(), destination));
    }

    // Reuse the teammate's turn-angle approach while keeping one readable step
    // per corridor section, as shown in the proposal's navigation wireframe.
    private String corridorInstruction(int fromIndex, int toIndex, String landmark) {
        String turn = "";
        for (int i = fromIndex + 1; i < toIndex; i++) {
            NavigationNode a = currentRoute.get(i - 1);
            NavigationNode b = currentRoute.get(i);
            NavigationNode c = currentRoute.get(i + 1);
            if (a.getFloor() != b.getFloor() || b.getFloor() != c.getFloor()) continue;
            double ax = b.getX() - a.getX();
            double ay = b.getY() - a.getY();
            double bx = c.getX() - b.getX();
            double by = c.getY() - b.getY();
            double angle = Math.toDegrees(Math.atan2(ax * by - ay * bx,
                    ax * bx + ay * by));
            if (angle > 35.0 && angle < 150.0) { turn = "turn right"; break; }
            if (angle < -35.0 && angle > -150.0) { turn = "turn left"; break; }
        }
        return turn.isEmpty()
                ? "Follow the red route towards " + landmark
                : "Follow the red route, " + turn + " towards " + landmark;
    }

    private NavigationEdge findEdge(NavigationNode from, NavigationNode to) {
        for (NavigationEdge edge : graph.getEdgesFrom(from.getId())) {
            if (edge.getEndNode().getId().equals(to.getId())) return edge;
        }
        return null;
    }

    private String floorName(int floor) {
        return floor == 0 ? "Ground Floor" : "First Floor";
    }

    // Previous and Next display both the corresponding instruction and its floor.
    private void showStep(int index) {
        if (index < 0 || index >= steps.size()) return;
        currentStep = index;
        RouteStep step = steps.get(index);
        showFloor(step.floor);
        routeMessage.setText(step.instruction);
        stepCounter.setText("Step " + (index + 1) + " / " + steps.size());
        previousButton.setEnabled(index > 0);
        nextButton.setEnabled(true);
        nextButton.setAlpha(1f);
        nextButton.setText(index == steps.size() - 1 ? "Done" : "Next");
        previousButton.setAlpha(index > 0 ? 1f : 0.45f);
        if (step.focus != null) {
            routeMap.post(() -> routeMap.centerOnPoint(step.focus.getX(), step.focus.getY()));
        }
    }

    private void showFloor(int floor) {
        if (floor < 0 || floor > 1) return;
        if (plans[floor] == null) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inScaled = false;
            plans[floor] = BitmapFactory.decodeResource(getResources(),
                    floor == 0 ? R.drawable.plan_ground : R.drawable.plan_first, options);
        }
        // Changing steps automatically switches the map image when floors differ.
        if (currentFloor != floor) {
            routeMap.setFloor(plans[floor], RoomRepository.byFloor(floor));
            currentFloor = floor;
        }
        floorLabel.setText(floorName(floor));
        routeMap.setRoute(currentRoute, floor);
        List<String> highlights = new ArrayList<>();
        if (graph.getNode(destinationId).getFloor() == floor) {
            highlights.add(destinationId);
        }
        routeMap.setHighlights(highlights);
    }
}
