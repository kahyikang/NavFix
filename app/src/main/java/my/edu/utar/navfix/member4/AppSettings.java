package my.edu.utar.navfix.member4;

public final class AppSettings {
    // Keep this true while testing with the local SQLite demonstration database.
    public static final boolean DEMO_MODE = false;

    // Set DEMO_MODE to false only after creating your Supabase tables and test accounts.
    public static final String SUPABASE_URL = "https://lgrcbdtajstkrffctoqa.supabase.co";
    public static final String SUPABASE_PUBLISHABLE_KEY = "sb_publishable_QM5iGITEQoz0tvA24Q_uDg_5z_1JTEl";

    // The report status names must match the database check constraint.
    public static final String PENDING = "Pending";
    public static final String UNDER_REVIEW = "Under Review";
    public static final String IN_PROGRESS = "In Progress";
    public static final String RESOLVED = "Resolved";

    private AppSettings() {
    }

    public static boolean isConfigured() {
        return SUPABASE_URL.startsWith("https://")
                && !SUPABASE_URL.contains("YOUR_PROJECT_REF")
                && !SUPABASE_PUBLISHABLE_KEY.contains("YOUR_PUBLISHABLE_KEY");
    }
}
