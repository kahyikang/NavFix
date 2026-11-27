package my.edu.utar.navfix.data;

import java.util.ArrayList;
import java.util.List;
import my.edu.utar.navfix.R;
import my.edu.utar.navfix.model.Facility;
import my.edu.utar.navfix.model.FacilityIds;
import my.edu.utar.navfix.model.Room;

public class RoomRepository {

    public static Room get(String code) {
        String c = code == null ? "" : code.replace(" ", "");
        if ("N109".equals(c)) return n109();
        if ("NF-001".equals(c)) return nf001();
        if ("NFT5".equals(c)) return nft5();
        return null;
    }

    private static Room n109() {
        String r = "N109";
        List<Facility> list = new ArrayList<>();

        // Teacher desk = seat 1
        list.add(new Facility(FacilityIds.seat(r, 1, "PC"), "Computer",
                0.420f, 0.215f, 0.160f, 0.055f));   // monitor / PC (top)
        list.add(new Facility(FacilityIds.seat(r, 1, "KB"), "Keyboard",
                0.470f, 0.135f, 0.120f, 0.075f));   // keyboard (bottom)
        list.add(new Facility(FacilityIds.seat(r, 1, "MS"), "Mouse",
                0.385f, 0.140f, 0.060f, 0.075f));   // mouse (left)

        // Student desks: seats 2-5 (S03 = top-right, matches your mockup)
        addSeat(list, r, 2, 0.224f, 0.328f); // top-left
        addSeat(list, r, 3, 0.575f, 0.328f); // top-right
        addSeat(list, r, 4, 0.224f, 0.620f); // bottom-left
        addSeat(list, r, 5, 0.575f, 0.620f); // bottom-right

        // Air conditioners (left wall)
        list.add(new Facility(FacilityIds.of(r, "AC", 1), "Air Conditioner",
                0.039f, 0.240f, 0.055f, 0.127f));
        list.add(new Facility(FacilityIds.of(r, "AC", 2), "Air Conditioner",
                0.039f, 0.604f, 0.055f, 0.127f));

        // Windows (top wall)
        list.add(new Facility(FacilityIds.of(r, "WN", 1), "Window",
                0.090f, 0.000f, 0.257f, 0.055f));
        list.add(new Facility(FacilityIds.of(r, "WN", 2), "Window",
                0.692f, 0.000f, 0.257f, 0.055f));

        for (Facility f : list) {
            f.notWorking = ReportStore.isReported(f.id);
        }

        return new Room(r, "Final Year Project Laboratory", R.drawable.fyplab, list);
    }

    private static Room nf001() {
        String r = "NF-001";
        List<Facility> list = new ArrayList<>();

        list.add(new Facility(FacilityIds.of(r, "AC", 1), "Air Conditioner",
                0.410f, 0.000f, 0.180f, 0.083f));
        list.add(new Facility(FacilityIds.of(r, "WN", 1), "Window",
                0.000f, 0.347f, 0.035f, 0.245f));

        // Computer set on the big desk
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

        for (Facility f : list) f.notWorking = ReportStore.isReported(f.id);
        return new Room(r, "Lecturer Room", R.drawable.lectureroom, list);
    }

    private static Room nft5() {
        String r = "NFT5";
        List<Facility> list = new ArrayList<>();

        // Toilets (top to bottom)
        list.add(new Facility(FacilityIds.of(r, "TL", 1), "Toilet",
                0.705f, 0.040f, 0.295f, 0.095f));
        list.add(new Facility(FacilityIds.of(r, "TL", 2), "Toilet",
                0.705f, 0.210f, 0.295f, 0.095f));
        list.add(new Facility(FacilityIds.of(r, "TL", 3), "Toilet",
                0.705f, 0.380f, 0.295f, 0.095f));

        // Sinks (top to bottom)
        list.add(new Facility(FacilityIds.of(r, "SK", 1), "Sink",
                0.817f, 0.547f, 0.183f, 0.090f));
        list.add(new Facility(FacilityIds.of(r, "SK", 2), "Sink",
                0.817f, 0.696f, 0.183f, 0.090f));
        list.add(new Facility(FacilityIds.of(r, "SK", 3), "Sink",
                0.817f, 0.845f, 0.183f, 0.090f));

        for (Facility f : list) f.notWorking = ReportStore.isReported(f.id);
        return new Room("NFT 5", "Female WC", R.drawable.femalewc, list);
    }

    private static void addSeat(List<Facility> list, String room, int seat, float x, float y) {
        list.add(new Facility(FacilityIds.seat(room, seat, "MN"), "Monitor",
                x, y, 0.236f, 0.070f));
        list.add(new Facility(FacilityIds.seat(room, seat, "KB"), "Keyboard",
                x, y + 0.075f, 0.170f, 0.074f));
        list.add(new Facility(FacilityIds.seat(room, seat, "MS"), "Mouse",
                x + 0.170f, y + 0.075f, 0.060f, 0.074f));
        list.add(new Facility(FacilityIds.seat(room, seat, "CH"), "Chair",
                x + 0.04f, y + 0.144f, 0.15f, 0.055f));
    }
}