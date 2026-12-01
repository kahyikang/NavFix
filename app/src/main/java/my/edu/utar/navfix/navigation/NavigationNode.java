package my.edu.utar.navfix.navigation;

public class NavigationNode {

    private String id;
    private String name;
    private int floor;
    private float x;
    private float y;

    public NavigationNode(String id, String name,
                          int floor, float x, float y) {
        this.id = id;
        this.name = name;
        this.floor = floor;
        this.x = x;
        this.y = y;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getFloor() {
        return floor;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }
}
