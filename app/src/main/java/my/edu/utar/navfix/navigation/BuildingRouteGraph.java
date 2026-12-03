package my.edu.utar.navfix.navigation;

import java.util.HashMap;
import java.util.Map;

import my.edu.utar.navfix.Room;
import my.edu.utar.navfix.RoomRepository;

public final class BuildingRouteGraph {
    private static final float REFERENCE_WIDTH = 1542f;
    private BuildingRouteGraph() { }

    // Adapt the detailed corridor topology from NavigationGraphFactory to the
    // IDs and floor-plan image dimensions used by the integrated NavFix app.
    public static NavigationGraph create() {
        NavigationGraph source = NavigationGraphFactory.createGraph();
        NavigationGraph graph = new NavigationGraph();
        Map<String, Room> rooms = new HashMap<>();
        for (int floor = 0; floor < 2; floor++) {
            for (Room room : RoomRepository.byFloor(floor)) {
                rooms.put(room.id, room);
            }
        }

        Map<String, String> ids = new HashMap<>();
        for (NavigationNode node : source.getNodes().values()) {
            String adaptedId = canonicalId(node.getId());
            if (graph.containsNode(adaptedId)) {
                throw new IllegalStateException("Duplicate navigation ID: " + adaptedId);
            }
            ids.put(node.getId(), adaptedId);
            Room room = rooms.get(adaptedId);
            float[] point = position(node, room);
            graph.addNode(new NavigationNode(adaptedId,
                    room == null ? node.getName() : room.name,
                    node.getFloor(), point[0], point[1]));
        }

        // Copy each directed corridor and floor link exactly once.
        // Staircases stay excluded in Step-Free mode; the slope is provisional.
        for (NavigationNode sourceStart : source.getNodes().values()) {
            NavigationNode start = graph.getNode(ids.get(sourceStart.getId()));
            for (NavigationEdge edge : source.getEdgesFrom(sourceStart.getId())) {
                NavigationNode end = graph.getNode(ids.get(edge.getEndNode().getId()));
                double cost = routeCost(edge, start, end);
                graph.addDirectedEdge(new NavigationEdge(start, end, cost,
                        edge.isStepFreeAccessible(), edge.getConnectionType()));
            }
        }

        // Make additional rooms from the app directory navigable, without
        // losing the detailed corridor and junction network above.
        for (Room room : rooms.values()) {
            if (graph.containsNode(room.id)) continue;
            float[] point = roomDoor(room);
            NavigationNode entrance = new NavigationNode(room.id, room.name,
                    room.floor, point[0], point[1]);
            graph.addNode(entrance);
            NavigationNode anchor = stairAnchor(graph, room);
            if (anchor == null) anchor = nearestCorridor(graph, entrance);
            if (anchor != null) {
                graph.addBidirectionalEdge(entrance, anchor,
                        Math.max(1.0, distance(entrance, anchor)),
                        !room.id.startsWith("STAIRS-"), "ROOM_ACCESS");
            }
        }
        return graph;
    }

    // The teammate uses NG001/NF022A, while the map directory uses NG-001/NF-022A.
    // Existing toilet IDs such as NGT1 and NFT5 remain unchanged.
    private static String canonicalId(String id) {
        if (id.equals("CAFE")) return "OLIVE-0";
        if (id.matches("NG[0-9]{3}") || id.matches("NF[0-9]{3}[A-D]?")) {
            return id.substring(0, 2) + "-" + id.substring(2);
        }
        return id;
    }

    // Room doors use the current floor-map rectangles, not the teammate's
    // differently sized map. This avoids route markers appearing inside rooms.
    private static float[] roomDoor(Room room) {
        float x = room.x + room.w / 2f;
        float y;
        if (room.type == Room.Type.OFFICE && room.x >= 1490f && room.y < 325f) {
            // The east office wing has a vertical corridor on its inner side.
            return new float[]{room.x, room.y + room.h / 2f};
        }
        if (room.y < 160f) y = room.y + room.h;
        else if (room.y > 240f) y = room.y;
        else y = room.y + room.h / 2f;
        return new float[]{x, y};
    }

    private static float[] position(NavigationNode node, Room room) {
        if (room != null) {
            // Stairs use their visible map location; other rooms use entrance edges.
            if (room.id.startsWith("STAIRS-")) {
                return new float[]{room.x + room.w / 2f, room.y + room.h / 2f};
            }
            return roomDoor(room);
        }
        String id = node.getId();
        int floor = node.getFloor();
        float x = node.getX() * RoomRepository.PLAN_W[floor] / REFERENCE_WIDTH;
        float y = node.getY() * RoomRepository.PLAN_H[floor] / 385f;

        if (id.matches("[GF]_STAIR_[1-4]")) {
            char letter = (char) ('A' + (id.charAt(id.length() - 1) - '1'));
            String roomId = "STAIRS-" + floor + letter;
            Room stair = roomById(floor, roomId);
            if (stair != null) return new float[]{stair.x + stair.w / 2f,
                    stair.y + stair.h / 2f};
        }
        if (id.contains("LAB_COR") || id.contains("TOILET_JUNCTION")) {
            y = floor == 0 ? 195f : 198f;
        } else if (id.startsWith("G_COR_") || id.contains("CLASS_COR")) {
            y = floor == 0 ? 222f : 225f;
        } else if (id.contains("SLOPE")) {
            y = floor == 0 ? 195f : 198f;
        } else if (id.contains("OFFICE_COR") || id.contains("OFFICE_WEST")
                || id.contains("OFFICE_EAST") || id.contains("OFFICE_LOWER")
                || id.contains("OFFICE_TOP")) {
            if (node.getY() < 120f) y = 90f;
            else if (node.getY() > 250f) y = floor == 0 ? 306f : 308f;
            else if (node.getY() > 213f) y = 244f;
            else y = 194f;
        } else if (id.contains("WEST_BRIDGE") || id.contains("MAIN_WEST")
                || id.contains("MAIN_CENTRE") || id.contains("CAFE_COR")
                || id.contains("EAST_BRIDGE") || id.contains("EAST_CLASS")
                || id.contains("WEST_CLASS")) {
            y = floor == 0 ? 218f : 220f;
        }
        return new float[]{Math.max(0f, Math.min(x, RoomRepository.PLAN_W[floor] - 1f)),
                Math.max(0f, Math.min(y, RoomRepository.PLAN_H[floor] - 1f))};
    }

    private static Room roomById(int floor, String id) {
        for (Room room : RoomRepository.byFloor(floor)) {
            if (room.id.equals(id)) return room;
        }
        return null;
    }

    private static NavigationNode stairAnchor(NavigationGraph graph, Room room) {
        if (!room.id.startsWith("STAIRS-")) return null;
        String key = (room.floor == 0 ? "G_STAIR_" : "F_STAIR_")
                + (room.id.charAt(room.id.length() - 1) - 'A' + 1);
        return graph.getNode(key);
    }

    private static NavigationNode nearestCorridor(NavigationGraph graph, NavigationNode room) {
        NavigationNode nearest = null;
        double best = Double.MAX_VALUE;
        for (NavigationNode candidate : graph.getNodes().values()) {
            if (candidate.getFloor() != room.getFloor()) continue;
            String id = candidate.getId();
            // Only connect to established corridor/landing points, never a room.
            if (!(id.startsWith("G_") || id.startsWith("F_"))) continue;
            if (id.contains("STAIR") || id.contains("SLOPE")) continue;
            double dist = distance(candidate, room);
            if (dist < best) { best = dist; nearest = candidate; }
        }
        return nearest;
    }

    private static double distance(NavigationNode a, NavigationNode b) {
        return Math.hypot(a.getX() - b.getX(), a.getY() - b.getY());
    }

    private static double routeCost(NavigationEdge edge, NavigationNode a, NavigationNode b) {
        if (!a.getId().equals(b.getId()) && a.getFloor() != b.getFloor()) {
            // Distances and route accessibility must be checked on site.
            return "SLOPE".equalsIgnoreCase(edge.getConnectionType()) ? 580.0 : 110.0;
        }
        return Math.max(1.0, distance(a, b));
    }
}
