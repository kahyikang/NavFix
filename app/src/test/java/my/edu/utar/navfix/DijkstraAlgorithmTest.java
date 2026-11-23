package my.edu.utar.navfix;

import org.junit.Test;

import java.util.List;

import my.edu.utar.navfix.navigation.NavigationNode;
import my.edu.utar.navfix.navigation.NavigationEdge;
import my.edu.utar.navfix.navigation.NavigationGraph;
import my.edu.utar.navfix.navigation.DijkstraAlgorithm;

import static org.junit.Assert.*;

public class DijkstraAlgorithmTest {

    // Test 1: Find the shortest route
    @Test
    public void testShortestRoute() {

        NavigationGraph graph = new NavigationGraph();

        NavigationNode a = new NavigationNode("A", "Start", 0, 0, 0);
        NavigationNode b = new NavigationNode("B", "Room B", 0, 1, 0);
        NavigationNode c = new NavigationNode("C", "Corridor", 0, 0, 1);
        NavigationNode d = new NavigationNode("D", "Destination", 0, 2, 1);

        graph.addNode(a);
        graph.addNode(b);
        graph.addNode(c);
        graph.addNode(d);

        graph.addBidirectionalEdge(a, b, 4, true, "CORRIDOR");
        graph.addBidirectionalEdge(a, c, 2, true, "CORRIDOR");
        graph.addBidirectionalEdge(c, b, 1, true, "CORRIDOR");
        graph.addBidirectionalEdge(b, d, 5, true, "CORRIDOR");
        graph.addBidirectionalEdge(c, d, 10, true, "CORRIDOR");

        List<NavigationNode> route =
                DijkstraAlgorithm.findShortestPath(
                        graph, "A", "D", false
                );

        assertEquals(4, route.size());
        assertEquals("A", route.get(0).getId());
        assertEquals("C", route.get(1).getId());
        assertEquals("B", route.get(2).getId());
        assertEquals("D", route.get(3).getId());
    }

    // Test 2: Step-free navigation
    @Test
    public void testStepFreeRoute() {

        NavigationGraph graph = new NavigationGraph();

        NavigationNode a = new NavigationNode("A", "Start", 0, 0, 0);
        NavigationNode b = new NavigationNode("B", "Destination", 0, 2, 0);
        NavigationNode c = new NavigationNode("C", "Accessible Corridor", 0, 1, 1);

        graph.addNode(a);
        graph.addNode(b);
        graph.addNode(c);

        graph.addBidirectionalEdge(a, b, 2, false, "STAIRCASE");
        graph.addBidirectionalEdge(a, c, 5, true, "CORRIDOR");
        graph.addBidirectionalEdge(c, b, 2, true, "CORRIDOR");

        List<NavigationNode> route =
                DijkstraAlgorithm.findShortestPath(
                        graph, "A", "B", true
                );

        assertEquals(3, route.size());
        assertEquals("A", route.get(0).getId());
        assertEquals("C", route.get(1).getId());
        assertEquals("B", route.get(2).getId());
    }

    // Test 3: Unreachable destination
    @Test
    public void testUnreachableDestination() {

        NavigationGraph graph = new NavigationGraph();

        NavigationNode a = new NavigationNode("A", "Start", 0, 0, 0);
        NavigationNode b = new NavigationNode("B", "Destination", 0, 1, 1);

        graph.addNode(a);
        graph.addNode(b);

        List<NavigationNode> route =
                DijkstraAlgorithm.findShortestPath(
                        graph, "A", "B", false
                );

        assertTrue(route.isEmpty());
    }

    // Test 4: Same starting point and destination
    @Test
    public void testSameStartingPointAndDestination() {

        NavigationGraph graph = new NavigationGraph();

        NavigationNode a = new NavigationNode("A", "Start", 0, 0, 0);

        graph.addNode(a);

        List<NavigationNode> route =
                DijkstraAlgorithm.findShortestPath(
                        graph, "A", "A", false
                );

        assertEquals(1, route.size());
        assertEquals("A", route.get(0).getId());
    }
}
