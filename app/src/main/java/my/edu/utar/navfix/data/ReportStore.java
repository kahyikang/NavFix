package my.edu.utar.navfix.data;

import android.content.Context;

import java.util.HashSet;
import java.util.Set;

public class ReportStore {
    private static final Set<String> reported = new HashSet<>();

    // Offline fallback: facility IDs from reports submitted on this phone
    public static void refresh(Context context) {
        reported.clear();
        reported.addAll(AppDatabase.get(context).reportDao().submittedFacilityIds());
    }

    // Shared dots from Supabase
    public static void setReported(Set<String> ids) {
        reported.clear();
        reported.addAll(ids);
    }

    public static boolean isReported(String facilityId) {
        return reported.contains(facilityId);
    }
}