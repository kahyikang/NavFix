package my.edu.utar.navfix.navigation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NavigationInstructions {

    public static List<String> generateInstructions(
            List<NavigationNode> route,
            NavigationGraph graph) {

        List<String> instructions = new ArrayList<>();

        if (route == null || route.isEmpty() || graph == null) {
            instructions.add("No route available.");
            return instructions;
        }

        if (route.size() == 1) {
            instructions.add("You are already at your destination.");
            return instructions;
        }

        for (int i = 0; i < route.size() - 1; i++) {

            NavigationNode current = route.get(i);
            NavigationNode next = route.get(i + 1);

            NavigationEdge edge = findEdge(
                    graph, current.getId(), next.getId()
            );

            if (edge == null) {
                continue;
            }

            // Check floor transition
            if (current.getFloor() != next.getFloor()) {

                String type = edge.getConnectionType();

                if ("STAIRCASE".equalsIgnoreCase(type)) {
                    instructions.add("Take the stairs to Floor "
                            + next.getFloor());

                } else if ("SLOPE".equalsIgnoreCase(type)) {
                    instructions.add("Use the slope to Floor "
                            + next.getFloor());

                } else {
                    instructions.add("Move to Floor "
                            + next.getFloor());
                }

                continue;
            }

            // Check direction using three consecutive nodes
            if (i + 2 < route.size()) {

                NavigationNode afterNext = route.get(i + 2);

                if (next.getFloor() == afterNext.getFloor()) {

                    double direction = getTurnDirection(
                            current, next, afterNext
                    );

                    if (direction > 30) {
                        instructions.add("Turn right at "
                                + next.getName());

                    } else if (direction < -30) {
                        instructions.add("Turn left at "
                                + next.getName());

                    } else {
                        instructions.add("Continue straight");
                    }
                }
            }
        }

        NavigationNode destination =
                route.get(route.size() - 1);

        instructions.add("Arrived at "
                + destination.getName());

        return Collections.unmodifiableList(instructions);
    }

    private static NavigationEdge findEdge(
            NavigationGraph graph,
            String startId,
            String endId) {

        for (NavigationEdge edge : graph.getEdgesFrom(startId)) {

            if (edge.getEndNode().getId().equals(endId)) {
                return edge;
            }
        }

        return null;
    }

    private static double getTurnDirection(
            NavigationNode first,
            NavigationNode middle,
            NavigationNode last) {

        double dx1 = middle.getX() - first.getX();
        double dy1 = middle.getY() - first.getY();

        double dx2 = last.getX() - middle.getX();
        double dy2 = last.getY() - middle.getY();

        double crossProduct = dx1 * dy2 - dy1 * dx2;

        return Math.toDegrees(
                Math.atan2(
                        crossProduct,
                        dx1 * dx2 + dy1 * dy2
                )
        );
    }
}
