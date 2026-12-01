package my.edu.utar.navfix.navigation;

public class NavigationEdge {

    private NavigationNode startNode;
    private NavigationNode endNode;
    private double distance;
    private boolean stepFreeAccessible;
    private String connectionType;

    public NavigationEdge(NavigationNode startNode,
                          NavigationNode endNode,
                          double distance,
                          boolean stepFreeAccessible,
                          String connectionType) {

        if (distance <= 0) {
            throw new IllegalArgumentException(
                    "Distance must be greater than zero"
            );
        }

        this.startNode = startNode;
        this.endNode = endNode;
        this.distance = distance;
        this.stepFreeAccessible = stepFreeAccessible;
        this.connectionType = connectionType;
    }

    public NavigationNode getStartNode() {
        return startNode;
    }

    public NavigationNode getEndNode() {
        return endNode;
    }

    public double getDistance() {
        return distance;
    }

    public boolean isStepFreeAccessible() {
        return stepFreeAccessible;
    }

    public String getConnectionType() {
        return connectionType;
    }
}
