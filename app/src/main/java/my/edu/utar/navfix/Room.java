package my.edu.utar.navfix;

/** One selectable area on a floor map (lecture room, laboratory, office or facility). */
public class Room {

    public enum Type {
        LECTURE_ROOM("Lecture Room"), LABORATORY("Laboratory"), OFFICE("Office"), FACILITY("Facility");

        public final String title;
        Type(String title) { this.title = title; }
    }

    public final String id;        // unique code, e.g. "N109"
    public final String label;     // short text for the map and list badge
    public final String name;      // full name, e.g. "Final Year Project Laboratory"
    public final Type type;
    public final int floor;        // 0 = Ground, 1 = First
    public final String occupant;  // lecturer name or null
    public final float x, y, w, h; // position on the floor plan image, in pixels

    public Room(String id, String label, String name, Type type, int floor, String occupant,
                float x, float y, float w, float h) {
        this.id = id;
        this.label = label;
        this.name = name;
        this.type = type;
        this.floor = floor;
        this.occupant = occupant;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }

    public boolean contains(float px, float py) {
        return px >= x && px <= x + w && py >= y && py <= y + h;
    }

    public String floorName() {
        return floor == 0 ? "Ground Floor" : "First Floor";
    }
}
