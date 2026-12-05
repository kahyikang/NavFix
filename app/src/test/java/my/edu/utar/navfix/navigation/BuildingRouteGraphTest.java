package my.edu.utar.navfix.navigation;

import org.junit.Test;
import static org.junit.Assert.*;

public class BuildingRouteGraphTest {
    // Verify that routing recognizes room IDs from the shared floor-map directory.
    @Test
    public void roomIdsAreMapped() {
        NavigationGraph graph = BuildingRouteGraph.create();
        assertTrue(graph.containsNode("N004"));
        assertTrue(graph.containsNode("N109"));
    }

    // Same-floor corridors remain available when step-free routing is selected.
    @Test
    public void sameFloorStepFreeRouteExists() {
        NavigationGraph graph = BuildingRouteGraph.create();
        assertFalse(DijkstraAlgorithm.findShortestPath(graph, "N004", "N005", true).isEmpty());
    }

    // Cross-floor step-free routes use the central slope rather than staircases.
    @Test
    public void crossFloorStepFreeUsesSlope() {
        NavigationGraph graph = BuildingRouteGraph.create();
        java.util.List<NavigationNode> route = DijkstraAlgorithm.findShortestPath(
                graph, "N004", "N109", true);
        assertFalse(route.isEmpty());
        boolean slopeFound = false;
        for (int i = 0; i + 1 < route.size(); i++) {
            for (NavigationEdge edge : graph.getEdgesFrom(route.get(i).getId())) {
                if (edge.getEndNode().getId().equals(route.get(i + 1).getId())) {
                    assertTrue(edge.isStepFreeAccessible());
                    if ("SLOPE".equals(edge.getConnectionType())) slopeFound = true;
                }
            }
        }
        assertTrue(slopeFound);
    }

    // Bad start-room codes should not crash navigation.
    @Test
    public void unknownRoomReturnsNoRoute() {
        NavigationGraph graph = BuildingRouteGraph.create();
        assertTrue(DijkstraAlgorithm.findShortestPath(graph, "UNKNOWN", "N109", false).isEmpty());
    }
}
