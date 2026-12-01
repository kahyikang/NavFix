
package my.edu.utar.navfix.navigation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class DijkstraAlgorithm {

    private static class NodeDistance {
        String nodeId;
        double distance;

        NodeDistance(String nodeId, double distance) {
            this.nodeId = nodeId;
            this.distance = distance;
        }
    }

    public static List<NavigationNode> findShortestPath(
            NavigationGraph graph,
            String startId,
            String destinationId,
            boolean stepFreeOnly) {

        if (graph == null
                || !graph.containsNode(startId)
                || !graph.containsNode(destinationId)) {
            return Collections.emptyList();
        }

        if (startId.equals(destinationId)) {
            return Collections.singletonList(
                    graph.getNode(startId)
            );
        }

        Map<String, Double> distances = new HashMap<>();
        Map<String, String> previousNodes = new HashMap<>();

        PriorityQueue<NodeDistance> queue =
                new PriorityQueue<>(
                        Comparator.comparingDouble(
                                node -> node.distance
                        )
                );

        // Initialize distances
        for (String nodeId : graph.getNodes().keySet()) {
            distances.put(nodeId, Double.POSITIVE_INFINITY);
        }

        distances.put(startId, 0.0);
        queue.add(new NodeDistance(startId, 0.0));

        // Dijkstra's algorithm
        while (!queue.isEmpty()) {

            NodeDistance current = queue.poll();

            String currentId = current.nodeId;

            if (current.distance > distances.get(currentId)) {
                continue;
            }

            if (currentId.equals(destinationId)) {
                break;
            }

            for (NavigationEdge edge :
                    graph.getEdgesFrom(currentId)) {

                // Filter inaccessible routes
                if (stepFreeOnly
                        && !edge.isStepFreeAccessible()) {
                    continue;
                }

                String nextId = edge.getEndNode().getId();

                double newDistance =
                        distances.get(currentId)
                                + edge.getDistance();

                if (newDistance < distances.get(nextId)) {

                    distances.put(nextId, newDistance);

                    previousNodes.put(nextId, currentId);

                    queue.add(
                            new NodeDistance(nextId, newDistance)
                    );
                }
            }
        }

        // Check whether destination is reachable
        if (distances.get(destinationId)
                == Double.POSITIVE_INFINITY) {
            return Collections.emptyList();
        }

        // Reconstruct shortest path
        List<NavigationNode> path = new ArrayList<>();

        String currentId = destinationId;

        while (currentId != null) {

            path.add(graph.getNode(currentId));

            if (currentId.equals(startId)) {
                break;
            }

            currentId = previousNodes.get(currentId);
        }

        Collections.reverse(path);

        return path;
    }
}
