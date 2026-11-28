package my.edu.utar.navfix.member4.auth;

public final class SessionManager {
    private static final SessionManager INSTANCE = new SessionManager();
    private String accessToken = "";
    private String userId = "";

    private SessionManager() {
    }

    public static SessionManager get() {
        return INSTANCE;
    }

    // Keep the JWT only in memory for this prototype instead of writing it in plain text.
    public synchronized void setSession(String token, String uid) {
        accessToken = token;
        userId = uid;
    }

    public synchronized String getAccessToken() {
        return accessToken;
    }

    public synchronized String getUserId() {
        return userId;
    }

    public synchronized boolean isSignedIn() {
        return !accessToken.isEmpty() && !userId.isEmpty();
    }

    // Signing out clears the in-memory session immediately.
    public synchronized void signOut() {
        accessToken = "";
        userId = "";
    }
}
