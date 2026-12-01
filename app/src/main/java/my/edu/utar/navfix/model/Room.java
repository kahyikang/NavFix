package my.edu.utar.navfix.model;

import java.util.List;

public class Room {
    public final String code;      // "N109"
    public final String name;      // "Final Year Project Laboratory"
    public final int drawableRes;  // R.drawable.room_n109
    public final List<Facility> facilities;

    public Room(String code, String name, int drawableRes, List<Facility> facilities) {
        this.code = code; this.name = name;
        this.drawableRes = drawableRes; this.facilities = facilities;
    }
}