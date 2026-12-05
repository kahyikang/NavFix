package my.edu.utar.navfix.member4.auth;

import android.content.Context;
import android.content.SharedPreferences;

public final class SessionManager {
    private static final SessionManager INSTANCE = new SessionManager();
    private static final String PREFS = "navfix_guest_session";
    private String accessToken = "";
    private String refreshToken = "";
    private String userId = "";
    private long expiresAtMs;
    private boolean restored;

    private SessionManager() { }

    public static SessionManager get() { return INSTANCE; }

    // Restore the same anonymous Supabase identity after closing the app.
    public synchronized void restore(Context context) {
        if (restored) return;
        SharedPreferences prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        accessToken = prefs.getString("access", "");
        refreshToken = prefs.getString("refresh", "");
        userId = prefs.getString("user", "");
        expiresAtMs = prefs.getLong("expiry", 0L);
        restored = true;
    }

    // Save the guest identity locally, so My Reports belongs to this installation.
    public synchronized void setGuestSession(Context context, String access,
                                             String refresh, String uid, long expiresInSeconds) {
        accessToken = access;
        refreshToken = refresh;
        userId = uid;
        // Refresh one minute early to allow for network delays near token expiry.
        expiresAtMs = System.currentTimeMillis() + Math.max(0, expiresInSeconds - 60) * 1000L;
        restored = true;
        context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString("access", accessToken).putString("refresh", refreshToken)
                .putString("user", userId).putLong("expiry", expiresAtMs).apply();
    }

    // A token can expire even while the guest identity is saved.
    public synchronized boolean hasValidAccessToken() {
        return isSignedIn() && System.currentTimeMillis() < expiresAtMs;
    }

    public synchronized String getAccessToken() { return accessToken; }
    public synchronized String getRefreshToken() { return refreshToken; }
    public synchronized String getUserId() { return userId; }
    public synchronized boolean isSignedIn() {
        return !accessToken.isEmpty() && !userId.isEmpty();
    }

    // Users do not need to sign out; clearing application data removes this guest identity.
    public synchronized void signOut() {
        accessToken = "";
        refreshToken = "";
        userId = "";
        expiresAtMs = 0L;
        restored = false;
    }
}
