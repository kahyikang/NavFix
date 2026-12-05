package my.edu.utar.navfix.data;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import my.edu.utar.navfix.R;
import my.edu.utar.navfix.model.Facility;
import my.edu.utar.navfix.model.FacilityIds;
import my.edu.utar.navfix.model.Room;

public class RoomRepository {

    private enum Kind { LAB, LECTURE, TOILET, OFFICE }

    // Codes that look like offices but are something else
    private static final Set<String> NOT_OFFICES =
            new HashSet<>(Arrays.asList("NF-013", "NF-022", "NF-023"));

    private static String normalize(String code) {
        return code == null ? "" : code.replace(" ", "").toUpperCase();
    }

    private static Kind kindOf(String id) {
        if (id.matches("N00[1-7]|N10[1-7]")) return Kind.LECTURE;
        if (id.matches("N00[89]|N01[0-2]|N10[89]|N11[0-2]")) return Kind.LAB;
        if (id.matches("N[GF]T[124567]")) return Kind.TOILET;
        if (id.matches("N[GF]-\\d{3}[A-D]?") && !NOT_OFFICES.contains(id)) return Kind.OFFICE;
        return null;
    }

    public static boolean hasLayout(String code) {
        return kindOf(normalize(code)) != null;
    }

    public static Room get(String code, String name) {
        String id = normalize(code);
        Kind k = kindOf(id);
        if (k == null) return null;
        switch (k) {
            case LAB:     return lab(id, name != null ? name : "Laboratory");
            case LECTURE: return lectureRoom(id, name != null ? name : "Lecture Room");
            case TOILET:  return toilet(id, name != null ? name : "WC");
            default:      return office(id, name != null ? name : "Lecturer Office");
        }
    }

    private static Room finish(Room room) {
        for (Facility f : room.facilities) f.notWorking = ReportStore.isReported(f.id);
        return room;
    }

    // ---------------- Laboratory (template: fyplab) ----------------
    private static Room lab(String r, String name) {
        List<Facility> list = new ArrayList<>();

        // Teacher desk = seat 1
        list.add(new Facility(FacilityIds.seat(r, 1, "PC"), "Computer",
                0.470f, 0.135f, 0.120f, 0.075f));
        list.add(new Facility(FacilityIds.seat(r, 1, "KB"), "Keyboard",
                0.420f, 0.215f, 0.160f, 0.055f));
        list.add(new Facility(FacilityIds.seat(r, 1, "MS"), "Mouse",
                0.385f, 0.140f, 0.060f, 0.075f));

        // Student desks: seats 2-5
        addSeat(list, r, 2, 0.224f, 0.328f);
        addSeat(list, r, 3, 0.575f, 0.328f);
        addSeat(list, r, 4, 0.224f, 0.620f);
        addSeat(list, r, 5, 0.575f, 0.620f);

        list.add(new Facility(FacilityIds.of(r, "AC", 1), "Air Conditioner",
                0.039f, 0.240f, 0.055f, 0.127f));
        list.add(new Facility(FacilityIds.of(r, "AC", 2), "Air Conditioner",
                0.039f, 0.604f, 0.055f, 0.127f));
        list.add(new Facility(FacilityIds.of(r, "WN", 1), "Window",
                0.090f, 0.000f, 0.257f, 0.055f));
        list.add(new Facility(FacilityIds.of(r, "WN", 2), "Window",
                0.692f, 0.000f, 0.257f, 0.055f));

        return finish(new Room(r, name, R.drawable.fyplab, list));
    }

    private static void addSeat(List<Facility> list, String room, int seat, float x, float y) {
        list.add(new Facility(FacilityIds.seat(room, seat, "MN"), "Monitor",
                x, y, 0.236f, 0.070f));
        list.add(new Facility(FacilityIds.seat(room, seat, "KB"), "Keyboard",
                x, y + 0.075f, 0.170f, 0.074f));
        list.add(new Facility(FacilityIds.seat(room, seat, "MS"), "Mouse",
                x + 0.170f, y + 0.075f, 0.060f, 0.074f));
        list.add(new Facility(FacilityIds.seat(room, seat, "CH"), "Chair",
                x + 0.04f, y + 0.150f, 0.15f, 0.055f));
    }

    // ---------------- Lecture room (template: lecturer room) ----------------
    private static Room lectureRoom(String r, String name) {
        List<Facility> list = new ArrayList<>();

        list.add(new Facility(FacilityIds.of(r, "PJ", 1), "Projector",
                0.243f, 0.000f, 0.515f, 0.022f));

        // Lecturer desk set
        list.add(new Facility(FacilityIds.of(r, "PC", 1), "Computer",
                0.762f, 0.040f, 0.062f, 0.078f));
        list.add(new Facility(FacilityIds.of(r, "KB", 1), "Keyboard",
                0.828f, 0.052f, 0.058f, 0.055f));
        list.add(new Facility(FacilityIds.of(r, "MS", 1), "Mouse",
                0.850f, 0.033f, 0.040f, 0.018f));
        list.add(new Facility(FacilityIds.of(r, "CH", 1), "Lecturer Chair",
                0.914f, 0.056f, 0.061f, 0.049f));
        list.add(new Facility(FacilityIds.of(r, "DK", 1), "Lecturer Desk",
                0.762f, 0.118f, 0.153f, 0.043f));

        // Student tables + chairs: 3 rows x 4 columns = 12 seats
        float[] colX   = {0.004f, 0.216f, 0.580f, 0.792f};
        float[] colW   = {0.212f, 0.213f, 0.212f, 0.206f};
        float[] chairX = {0.048f, 0.261f, 0.624f, 0.830f};
        float[] rowY   = {0.2145f, 0.4285f, 0.6425f};
        float[] chairY = {0.322f, 0.536f, 0.750f};

        int seat = 1;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 4; col++) {
                list.add(new Facility(FacilityIds.seat(r, seat, "TB"), "Student Table",
                        colX[col], rowY[row], colW[col], 0.107f));
                list.add(new Facility(FacilityIds.seat(r, seat, "CH"), "Chair",
                        chairX[col], chairY[row], 0.126f, 0.039f));
                seat++;
            }
        }

        return finish(new Room(r, name, R.drawable.lecturerroom, list));
    }

    // ---------------- Toilet (template: femalewc) ----------------
    private static Room toilet(String r, String name) {
        List<Facility> list = new ArrayList<>();

        // Toilet bowls (top to bottom)
        list.add(new Facility(FacilityIds.of(r, "TL", 1), "Toilet",
                0.705f, 0.040f, 0.215f, 0.095f));
        list.add(new Facility(FacilityIds.of(r, "TL", 2), "Toilet",
                0.705f, 0.210f, 0.215f, 0.095f));
        list.add(new Facility(FacilityIds.of(r, "TL", 3), "Toilet",
                0.705f, 0.380f, 0.215f, 0.095f));

        // Flush / cistern
        list.add(new Facility(FacilityIds.of(r, "FL", 1), "Flush",
                0.920f, 0.040f, 0.080f, 0.095f));
        list.add(new Facility(FacilityIds.of(r, "FL", 2), "Flush",
                0.920f, 0.210f, 0.080f, 0.095f));
        list.add(new Facility(FacilityIds.of(r, "FL", 3), "Flush",
                0.920f, 0.380f, 0.080f, 0.095f));

        // Cubicle doors
        list.add(new Facility(FacilityIds.of(r, "SD", 1), "Cubicle Door",
                0.460f, 0.010f, 0.080f, 0.150f));
        list.add(new Facility(FacilityIds.of(r, "SD", 2), "Cubicle Door",
                0.460f, 0.182f, 0.080f, 0.150f));
        list.add(new Facility(FacilityIds.of(r, "SD", 3), "Cubicle Door",
                0.460f, 0.353f, 0.080f, 0.150f));

        // Sinks
        list.add(new Facility(FacilityIds.of(r, "SK", 1), "Sink",
                0.817f, 0.547f, 0.183f, 0.090f));
        list.add(new Facility(FacilityIds.of(r, "SK", 2), "Sink",
                0.817f, 0.696f, 0.183f, 0.090f));
        list.add(new Facility(FacilityIds.of(r, "SK", 3), "Sink",
                0.817f, 0.845f, 0.183f, 0.090f));

        // Main door
        list.add(new Facility(FacilityIds.of(r, "DR", 1), "Main Door",
                0.040f, 0.820f, 0.220f, 0.180f));

        return finish(new Room(r, name, R.drawable.femalewc, list));
    }

    // ---------------- Lecturer office (template: lecturer office) ----------------
    private static Room office(String r, String name) {
        List<Facility> list = new ArrayList<>();

        list.add(new Facility(FacilityIds.of(r, "AC", 1), "Air Conditioner",
                0.410f, 0.000f, 0.180f, 0.083f));
        list.add(new Facility(FacilityIds.of(r, "WN", 1), "Window",
                0.000f, 0.347f, 0.035f, 0.245f));

        list.add(new Facility(FacilityIds.of(r, "PC", 1), "Computer",
                0.710f, 0.340f, 0.190f, 0.080f));
        list.add(new Facility(FacilityIds.of(r, "KB", 1), "Keyboard",
                0.710f, 0.430f, 0.190f, 0.060f));
        list.add(new Facility(FacilityIds.of(r, "MS", 1), "Mouse",
                0.660f, 0.350f, 0.050f, 0.060f));

        list.add(new Facility(FacilityIds.of(r, "CH", 1), "Chair",
                0.744f, 0.185f, 0.150f, 0.070f));
        list.add(new Facility(FacilityIds.of(r, "CH", 2), "Chair",
                0.433f, 0.510f, 0.134f, 0.140f));
        list.add(new Facility(FacilityIds.of(r, "DK", 1), "Desk",
                0.000f, 0.655f, 0.630f, 0.345f));

        return finish(new Room(r, name, R.drawable.lectureroffice, list));
    }
}