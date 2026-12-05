package my.edu.utar.navfix.model;

public class Facility {
    public final String id;      // e.g. "N109-S03-KB"
    public final String label;   // "Keyboard"
    public final float x, y, w, h; // position as fractions (0..1) of the drawing
    public boolean notWorking;

    public Facility(String id, String label, float x, float y, float w, float h) {
        this.id = id;
        this.label = label;
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
    }
}
