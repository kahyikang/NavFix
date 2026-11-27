package my.edu.utar.navfix.data;

import java.util.HashSet;
import java.util.Set;

public class ReportStore {
    private static final Set<String> reported = new HashSet<>();

    public static void markReported(String facilityId) { reported.add(facilityId); }

    public static boolean isReported(String facilityId) { return reported.contains(facilityId); }
}