package my.edu.utar.navfix.model;

public class FacilityIds {
    // N109 + seat 3 + "KB" -> N109-S03-KB
    public static String seat(String room, int seat, String type) {
        return String.format("%s-S%02d-%s", room, seat, type);
    }
    // NF-001 + "AC" + 1 -> NF-001-AC1
    public static String of(String room, String type, int n) {
        return room + "-" + type + n;
    }
}