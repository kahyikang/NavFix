package my.edu.utar.navfix.navigation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class NavigationGraph {

    private final Map<String, NavigationNode> nodes;
    private final Map<String, List<NavigationEdge>> adjacencyList;

    public NavigationGraph() {
        nodes = new LinkedHashMap<>();
        adjacencyList = new LinkedHashMap<>();
    }

    // Add a navigation node
    public void addNode(NavigationNode node) {

        if (node == null) {
            throw new IllegalArgumentException(
                    "Node cannot be null"
            );
        }

        if (nodes.containsKey(node.getId())) {
            throw new IllegalArgumentException(
                    "Duplicate node ID: " + node.getId()
            );
        }

        nodes.put(node.getId(), node);
        adjacencyList.put(node.getId(), new ArrayList<>());
    }

    // Add a one-way connection
    public void addDirectedEdge(NavigationEdge edge) {

        if (edge == null) {
            throw new IllegalArgumentException(
                    "Edge cannot be null"
            );
        }

        String startId = edge.getStartNode().getId();
        String endId = edge.getEndNode().getId();

        if (!nodes.containsKey(startId)
                || !nodes.containsKey(endId)) {
            throw new IllegalArgumentException(
                    "Both nodes must exist in the graph"
            );
        }

        adjacencyList.get(startId).add(edge);
    }

    // Add a two-way connection
    public void addBidirectionalEdge(
            NavigationNode start,
            NavigationNode end,
            double distance,
            boolean stepFreeAccessible,
            String connectionType) {

        NavigationEdge forward = new NavigationEdge(
                start,
                end,
                distance,
                stepFreeAccessible,
                connectionType
        );

        NavigationEdge backward = new NavigationEdge(
                end,
                start,
                distance,
                stepFreeAccessible,
                connectionType
        );

        addDirectedEdge(forward);
        addDirectedEdge(backward);
    }

    // Get a node by its ID
    public NavigationNode getNode(String nodeId) {
        return nodes.get(nodeId);
    }

    // Get all outgoing connections from a node
    public List<NavigationEdge> getEdgesFrom(String nodeId) {

        if (!adjacencyList.containsKey(nodeId)) {
            return Collections.emptyList();
        }

        return Collections.unmodifiableList(
                adjacencyList.get(nodeId)
        );
    }

    // Get all nodes
    public Map<String, NavigationNode> getNodes() {
        return Collections.unmodifiableMap(nodes);
    }

    // Check whether a node exists
    public boolean containsNode(String nodeId) {
        return nodes.containsKey(nodeId);
    }
}
