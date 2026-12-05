package my.edu.utar.navfix.navigation;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;

import my.edu.utar.navfix.RoomRepository;

public final class MarkedRouteGraph {
    private static boolean verified;

    private MarkedRouteGraph() { }

    public static boolean isVerified() { return verified; }

    // Only the points and connections in navfix_routes.json can be used for navigation.
    // Coordinates are exact pixels in plan_ground.png and plan_first.png.
    public static NavigationGraph load(Context context) {
        try {
            JSONObject data = new JSONObject(readAsset(context, "navfix_routes.json"));
            verified = data.optBoolean("verified", false);
            if (data.getInt("version") != 1) {
                throw new IllegalArgumentException("Unsupported route data version");
            }
            validateFloorImages(data.getJSONArray("floorImages"));
            NavigationGraph graph = new NavigationGraph();
            Set<String> roomIds = new HashSet<>();
            for (int floor = 0; floor <= 1; floor++) {
                for (my.edu.utar.navfix.Room room : RoomRepository.byFloor(floor)) {
                    roomIds.add(room.id);
                }
            }
            JSONArray nodes = data.getJSONArray("nodes");
            for (int i = 0; i < nodes.length(); i++) {
                JSONObject node = nodes.getJSONObject(i);
                String id = node.getString("id").trim();
                int floor = node.getInt("floor");
                float x = (float) node.getDouble("x");
                float y = (float) node.getDouble("y");
                String kind = node.optString("kind", "CORRIDOR");
                if (id.isEmpty() || floor < 0 || floor > 1) {
                    throw new IllegalArgumentException("Invalid route node " + id);
                }
                if (x < 0 || y < 0 || x > RoomRepository.PLAN_W[floor]
                        || y > RoomRepository.PLAN_H[floor]) {
                    throw new IllegalArgumentException("Point is outside floor plan: " + id);
                }
                if ("ROOM".equals(kind) && !roomIds.contains(id)) {
                    throw new IllegalArgumentException("Room ID not found in app directory: " + id);
                }
                graph.addNode(new NavigationNode(id, id, floor, x, y));
            }

            JSONArray edges = data.getJSONArray("edges");
            for (int i = 0; i < edges.length(); i++) {
                JSONObject edge = edges.getJSONObject(i);
                if (!edge.optBoolean("enabled", true)) continue;
                String fromId = edge.getString("from");
                String toId = edge.getString("to");
                NavigationNode from = graph.getNode(fromId);
                NavigationNode to = graph.getNode(toId);
                if (from == null || to == null || fromId.equals(toId)) {
                    throw new IllegalArgumentException("Invalid connection " + fromId + " / " + toId);
                }
                String type = edge.getString("type").toUpperCase();
                boolean crossFloor = from.getFloor() != to.getFloor();
                if (crossFloor && !("STAIRS".equals(type) || "SLOPE".equals(type))) {
                    throw new IllegalArgumentException("Floor transition must be marked STAIRS or SLOPE");
                }
                if (!crossFloor && !"WALK".equals(type)) {
                    throw new IllegalArgumentException("Same-floor connection must be WALK: " + fromId);
                }
                // Same-floor length is measured in map pixels, not invented metres.
                // Stair and slope transitions require an explicit survey-adjustable cost.
                double distance = crossFloor ? edge.getDouble("cost")
                        : Math.hypot(to.getX() - from.getX(), to.getY() - from.getY());
                if (!Double.isFinite(distance) || distance <= 0) {
                    throw new IllegalArgumentException("Invalid connection length for " + fromId);
                }
                boolean stepFree = "WALK".equals(type)
                        || ("SLOPE".equals(type) && edge.optBoolean("stepFree", false));
                graph.addBidirectionalEdge(from, to, distance, stepFree, type);
            }
            return graph;
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot load marked routes: " + exception.getMessage(), exception);
        }
    }

    private static void validateFloorImages(JSONArray floors) throws JSONException {
        if (floors.length() != 2) throw new IllegalArgumentException("Expected two floor images");
        for (int i = 0; i < floors.length(); i++) {
            JSONObject floor = floors.getJSONObject(i);
            int level = floor.getInt("floor");
            if (level < 0 || level > 1
                    || floor.getInt("width") != RoomRepository.PLAN_W[level]
                    || floor.getInt("height") != RoomRepository.PLAN_H[level]) {
                throw new IllegalArgumentException("Floor image dimensions differ from current NavFix maps");
            }
        }
    }

    private static String readAsset(Context context, String name) throws Exception {
        try (InputStream stream = context.getAssets().open(name);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int size;
            while ((size = stream.read(buffer)) != -1) {
                output.write(buffer, 0, size);
            }
            return output.toString("UTF-8");
        }
    }
}
