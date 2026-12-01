package my.edu.utar.navfix.navigation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import my.edu.utar.navfix.Room;
import my.edu.utar.navfix.RoomRepository;

public final class BuildingRouteGraph {
    private static final float[] CORRIDOR_Y = {195f, 198f};

    private BuildingRouteGraph() { }

    public static NavigationGraph create() {
        NavigationGraph graph = new NavigationGraph();
        Map<String, NavigationNode> stairs = new HashMap<>();
        NavigationNode[] slopes = new NavigationNode[2];

        for (int floor = 0; floor < 2; floor++) {
            List<NavigationNode> corridor = new ArrayList<>();
            float corridorY = CORRIDOR_Y[floor];

            for (Room room : RoomRepository.byFloor(floor)) {
                float x = room.x + room.w / 2f;
                NavigationNode corridorPoint = new NavigationNode(
                        "H_" + floor + "_" + room.id,
                        "Corridor near " + room.id, floor, x, corridorY);
                graph.addNode(corridorPoint);
                corridor.add(corridorPoint);

                // Door coordinates touch the edge facing the central corridor.
                // Door locations are approximate until checked in Block N.
                float doorY = room.y + room.h / 2f < corridorY ? room.y + room.h : room.y;
                NavigationNode entrance = new NavigationNode(room.id, room.name,
                        floor, x, doorY);
                graph.addNode(entrance);
                boolean isStair = room.id.startsWith("STAIRS-");
                graph.addBidirectionalEdge(entrance, corridorPoint,
                        Math.max(1.0, Math.abs(corridorY - doorY)),
                        !isStair, "ROOM_ACCESS");
                if (isStair) stairs.put(room.id, entrance);
            }

            // The floor plans show a central sloped passage on both levels.
            // This is modelled as step-free, but wheelchair suitability is NOT verified.
            float slopeX = floor == 0 ? 516f : 782f;
            NavigationNode slope = new NavigationNode("SLOPE-" + floor,
                    "Sloped passage", floor, slopeX, corridorY);
            graph.addNode(slope);
            corridor.add(slope);
            slopes[floor] = slope;

            // Keep corridor travel on the corridor, instead of drawing routes through
            // the centres of the laboratories and lecture rooms.
            corridor.sort(Comparator.comparingDouble(NavigationNode::getX));
            for (int i = 0; i + 1 < corridor.size(); i++) {
                NavigationNode a = corridor.get(i);
                NavigationNode b = corridor.get(i + 1);
                graph.addBidirectionalEdge(a, b,
                        Math.max(1.0, Math.abs(b.getX() - a.getX())), true, "CORRIDOR");
            }
        }

        for (char letter = 'A'; letter <= 'D'; letter++) {
            NavigationNode ground = stairs.get("STAIRS-0" + letter);
            NavigationNode first = stairs.get("STAIRS-1" + letter);
            if (ground != null && first != null) {
                graph.addBidirectionalEdge(ground, first, 110.0, false, "STAIRCASE");
            }
        }

        // The visible slope joins the floors without a staircase.
        // Do not claim that it meets wheelchair accessibility requirements.
        // A larger provisional cost reflects the longer sloped path, not measured metres.
        // Replace this weight and staircase costs with surveyed distances.
        graph.addBidirectionalEdge(slopes[0], slopes[1], 580.0, true, "SLOPE");
        return graph;
    }
}
