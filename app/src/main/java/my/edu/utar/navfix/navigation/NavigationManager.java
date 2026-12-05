package my.edu.utar.navfix.navigation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NavigationManager {
    public enum NavigationMode {
        SHORTEST,
        STEP_FREE
    }

    private final NavigationGraph graph;

    private String startNodeId;
    private String destinationNodeId;

    private NavigationMode navigationMode;

    private List<NavigationNode> currentRoute;

    public NavigationManager(NavigationGraph graph) {
        if (graph == null) {
            throw new IllegalArgumentException("Navigation graph cannot be null");
        }

        this.graph = graph;
        this.navigationMode = NavigationMode.SHORTEST;
        this.currentRoute = new ArrayList<>();
    }

    public boolean setStartingPoint(String nodeId) {
        if (!graph.containsNode(nodeId)) {
            return false;
        }

        this.startNodeId = nodeId;
        currentRoute.clear();

        return true;
    }

    public boolean setDestination(String nodeId) {
        if (!graph.containsNode(nodeId)) {
            return false;
        }

        this.destinationNodeId = nodeId;
        currentRoute.clear();

        return true;
    }

    public void setNavigationMode(NavigationMode mode) {
        if (mode == null) {
            throw new IllegalArgumentException("Navigation mode cannot be null");
        }

        this.navigationMode = mode;
        currentRoute.clear();
    }

    // Both modes use Dijkstra; Step-Free limits the connections it can follow.
    public List<NavigationNode> calculateRoute() {
        if (startNodeId == null
                || destinationNodeId == null) {
            return Collections.emptyList();
        }

        boolean stepFreeOnly = navigationMode == NavigationMode.STEP_FREE;

        currentRoute = DijkstraAlgorithm.findShortestPath(
                graph, startNodeId, destinationNodeId, stepFreeOnly);

        return Collections.unmodifiableList(currentRoute);
    }

    public List<NavigationNode> getCurrentRoute() {
        return Collections.unmodifiableList(currentRoute);
    }

    public double getTotalDistance() {
        if (currentRoute.size() < 2) {
            return 0.0;
        }

        double totalDistance = 0.0;

        for (int i = 0; i < currentRoute.size() - 1; i++) {
            String currentId = currentRoute.get(i).getId();

            String nextId = currentRoute.get(i + 1).getId();

            double edgeDistance = Double.POSITIVE_INFINITY;

            for (NavigationEdge edge : graph.getEdgesFrom(currentId)) {
                if (edge.getEndNode().getId().equals(nextId)) {
                    if (navigationMode == NavigationMode.STEP_FREE
                            && !edge.isStepFreeAccessible()) {
                        continue;
                    }

                    edgeDistance = Math.min(edgeDistance, edge.getDistance());
                }
            }

            if (edgeDistance == Double.POSITIVE_INFINITY) {
                return -1.0;
            }

            totalDistance += edgeDistance;
        }

        return totalDistance;
    }

    public String getStartingPoint() {
        return startNodeId;
    }

    public String getDestination() {
        return destinationNodeId;
    }

    public NavigationMode getNavigationMode() {
        return navigationMode;
    }

    public boolean hasRoute() {
        return !currentRoute.isEmpty();
    }
}
