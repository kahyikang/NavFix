package my.edu.utar.navfix.member4.remote;

import android.content.Context;
import android.net.Uri;

import my.edu.utar.navfix.member4.AppSettings;
import my.edu.utar.navfix.member4.auth.SessionManager;
import my.edu.utar.navfix.member4.model.Report;
import my.edu.utar.navfix.member4.model.ReportEvent;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.UnknownHostException;
import java.net.SocketTimeoutException;
import java.net.ConnectException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SupabaseRestClient {
    private static final int CONNECT_TIMEOUT_MS = 10000;
    private static final int READ_TIMEOUT_MS = 15000;
    private static final int MAX_IMAGE_BYTES = 8 * 1024 * 1024;

    private static String enc(String value) throws Exception {
        return URLEncoder.encode(value, "UTF-8");
    }

    private static String root() {
        if (!AppSettings.isConfigured()) {
            throw new IllegalStateException("Configure Supabase in AppSettings.java before enabling live mode");
        }
        return AppSettings.SUPABASE_URL.replaceAll("/+$", "");
    }

    private static String token() {
        if (!SessionManager.get().isSignedIn()) {
            throw new IllegalStateException("Guest session unavailable. Please connect to the internet and retry");
        }
        return SessionManager.get().getAccessToken();
    }

    // Perform JSON network requests on a worker thread, never on the Android UI thread.
    private String request(String path, String method, JSONObject body, boolean requiresLogin, boolean returnRepresentation) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(root() + path).openConnection();
        try {
            connection.setRequestMethod(method);
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestProperty("apikey", AppSettings.SUPABASE_PUBLISHABLE_KEY);
            connection.setRequestProperty("Accept", "application/json");
            if (requiresLogin) {
                connection.setRequestProperty("Authorization", "Bearer " + token());
            }
            if (returnRepresentation) {
                connection.setRequestProperty("Prefer", "return=representation");
            }
            if (body != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                byte[] bytes = body.toString().getBytes(StandardCharsets.UTF_8);
                try (OutputStream output = connection.getOutputStream()) {
                    output.write(bytes);
                }
            }
            int code = connection.getResponseCode();
            String response = readAll(code >= 400 ? connection.getErrorStream() : connection.getInputStream());
            if (code < 200 || code >= 300) {
                throw new IOException("HTTP " + code + ": " + response);
            }
            return response;
        } catch (UnknownHostException error) {
            // DNS errors usually mean an offline emulator or an incorrect Supabase host.
            throw new IOException("Cannot reach the NavFix server. Check internet access and the Supabase project URL.", error);
        } catch (SocketTimeoutException error) {
            // A slow or disconnected network should not freeze the report screen.
            throw new IOException("Server connection timed out. Check your internet and try again.", error);
        } catch (ConnectException error) {
            throw new IOException("Cannot connect to the NavFix server. Try again when online.", error);
        } finally {
            connection.disconnect();
        }
    }

    private static String readAll(InputStream input) throws IOException {
        if (input == null) {
            return "";
        }
        try (InputStream stream = input; ByteArrayOutputStream bytes = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int length;
            while ((length = stream.read(buffer)) != -1) {
                bytes.write(buffer, 0, length);
            }
            return bytes.toString("UTF-8");
        }
    }

    // Guest access is created silently on first report action, never during map browsing.
    // Supabase Authentication > Providers > Anonymous Sign-Ins must be enabled.
    public void ensureGuestSession(Context context) throws Exception {
        SessionManager session = SessionManager.get();
        session.restore(context);
        if (session.hasValidAccessToken()) return;

        if (!session.getRefreshToken().isEmpty()) {
            try {
                JSONObject refresh = new JSONObject();
                refresh.put("refresh_token", session.getRefreshToken());
                JSONObject result = new JSONObject(request(
                        "/auth/v1/token?grant_type=refresh_token", "POST", refresh, false, false));
                saveGuestResponse(context, result);
                return;
            } catch (Exception error) {
                // Preserve the guest account if the network is temporarily unavailable.
                // Only create another identity when no saved guest session exists.
                throw new IOException("Guest session refresh failed. Connect to the internet and retry: "
                        + error.getMessage(), error);
            }
        }

        // An empty sign-up body creates an anonymous Supabase user.
        JSONObject result = new JSONObject(request("/auth/v1/signup", "POST",
                new JSONObject(), false, false));
        saveGuestResponse(context, result);
    }

    private void saveGuestResponse(Context context, JSONObject json) throws Exception {
        String access = json.getString("access_token");
        String refresh = json.getString("refresh_token");
        String uid = json.getJSONObject("user").getString("id");
        long expires = json.optLong("expires_in", 3600);
        SessionManager.get().setGuestSession(context, access, refresh, uid, expires);
    }

    public List<Report> getMyReports() throws Exception {
        String uid = SessionManager.get().getUserId();
        String path = "/rest/v1/reports?select=*&user_id=eq." + enc(uid) + "&order=created_at.desc";
        return parseReports(request(path, "GET", null, true, false));
    }

    // Administrators can read all reports only when database RLS authorizes them.
    public List<Report> getAllReports() throws Exception {
        return parseReports(request("/rest/v1/reports?select=*&order=created_at.desc", "GET", null, true, false));
    }

    private static List<Report> parseReports(String response) throws Exception {
        List<Report> result = new ArrayList<>();
        JSONArray json = new JSONArray(response);
        for (int i = 0; i < json.length(); i++) {
            result.add(Report.fromJson(json.getJSONObject(i)));
        }
        return result;
    }

    public Report createReport(Report report) throws Exception {
        String response = request("/rest/v1/reports?select=*", "POST", report.toSubmissionJson(), true, true);
        JSONArray values = new JSONArray(response);
        if (values.length() != 1) {
            throw new IOException("No report was returned after submission");
        }
        return Report.fromJson(values.getJSONObject(0));
    }

    public Report getReport(String reportId) throws Exception {
        String path = "/rest/v1/reports?select=*&id=eq." + enc(reportId);
        JSONArray result = new JSONArray(request(path, "GET", null, true, false));
        return result.length() == 0 ? null : Report.fromJson(result.getJSONObject(0));
    }

    public List<ReportEvent> getHistory(String reportId) throws Exception {
        String path = "/rest/v1/report_status_events?select=report_id,status,changed_at&report_id=eq." + enc(reportId) + "&order=changed_at.asc";
        JSONArray json = new JSONArray(request(path, "GET", null, true, false));
        List<ReportEvent> result = new ArrayList<>();
        for (int i = 0; i < json.length(); i++) {
            result.add(ReportEvent.fromJson(json.getJSONObject(i)));
        }
        return result;
    }

    public boolean isAdmin() throws Exception {
        String path = "/rest/v1/app_admins?select=user_id&user_id=eq." + enc(SessionManager.get().getUserId());
        return new JSONArray(request(path, "GET", null, true, false)).length() > 0;
    }

    // Status changes happen on the server; a database trigger writes the history event.
    public Report updateStatus(String reportId, String status) throws Exception {
        JSONObject body = new JSONObject();
        body.put("p_report_id", reportId);
        body.put("p_new_status", status);
        // Use a secured PostgREST RPC so HttpURLConnection only needs GET and POST.
        String response = request("/rest/v1/rpc/navfix_update_report_status", "POST", body, true, false);
        JSONArray results = new JSONArray(response);
        if (results.length() != 1) {
            throw new SecurityException("Not authorized to update the selected report");
        }
        return Report.fromJson(results.getJSONObject(0));
    }

    // Return aggregate counts, not other users' personal descriptions or photos.
    public Map<String, Integer> getRoomOpenCounts() throws Exception {
        JSONArray json = new JSONArray(request("/rest/v1/room_issue_counts?select=room_id,open_count", "GET", null, false, false));
        Map<String, Integer> counts = new HashMap<>();
        for (int i = 0; i < json.length(); i++) {
            JSONObject item = json.getJSONObject(i);
            counts.put(item.getString("room_id"), item.getInt("open_count"));
        }
        return counts;
    }

    // Each key combines room and facility IDs so reused templates remain independent.
    public Map<String, Integer> getFacilityOpenCounts() throws Exception {
        JSONArray json = new JSONArray(request("/rest/v1/facility_issue_counts?select=room_id,facility_id,open_count", "GET", null, false, false));
        Map<String, Integer> counts = new HashMap<>();
        for (int i = 0; i < json.length(); i++) {
            JSONObject item = json.getJSONObject(i);
            counts.put(item.getString("room_id") + "|" + item.getString("facility_id"), item.getInt("open_count"));
        }
        return counts;
    }

    // Upload photo evidence to a private Storage bucket and return its database path.
    public String uploadPhoto(Context context, Uri selectedUri) throws Exception {
        if (selectedUri == null) {
            return "";
        }
        String mime = context.getContentResolver().getType(selectedUri);
        if (mime == null || !mime.startsWith("image/")) {
            throw new IllegalArgumentException("Please choose an image file");
        }
        String extension = "jpeg";
        if ("image/png".equals(mime)) {
            extension = "png";
        } else if ("image/webp".equals(mime)) {
            extension = "webp";
        } else if (!"image/jpeg".equals(mime)) {
            throw new IllegalArgumentException("Supported images: JPEG, PNG, and WebP");
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (InputStream input = context.getContentResolver().openInputStream(selectedUri)) {
            if (input == null) {
                throw new IOException("Cannot open the selected photo");
            }
            byte[] buffer = new byte[4096];
            int length;
            while ((length = input.read(buffer)) != -1) {
                bytes.write(buffer, 0, length);
                if (bytes.size() > MAX_IMAGE_BYTES) {
                    throw new IOException("Photo is larger than 8 MB");
                }
            }
        }
        String path = SessionManager.get().getUserId() + "/" + UUID.randomUUID() + "." + extension;
        HttpURLConnection connection = (HttpURLConnection) new URL(root() + "/storage/v1/object/navfix-photos/" + path).openConnection();
        try {
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(READ_TIMEOUT_MS);
            connection.setRequestProperty("apikey", AppSettings.SUPABASE_PUBLISHABLE_KEY);
            connection.setRequestProperty("Authorization", "Bearer " + token());
            connection.setRequestProperty("Content-Type", mime);
            connection.setDoOutput(true);
            try (OutputStream output = connection.getOutputStream()) {
                bytes.writeTo(output);
            }
            int status = connection.getResponseCode();
            String response = readAll(status >= 400 ? connection.getErrorStream() : connection.getInputStream());
            if (status < 200 || status >= 300) {
                throw new IOException("Photo upload failed (HTTP " + status + "): " + response);
            }
            return path;
        } catch (UnknownHostException error) {
            throw new IOException("Cannot reach the NavFix server. Check internet access and the Supabase project URL.", error);
        } catch (SocketTimeoutException error) {
            throw new IOException("Photo upload timed out. Check your internet and try again.", error);
        } catch (ConnectException error) {
            throw new IOException("Cannot connect to the NavFix server. Try again when online.", error);
        } finally {
            connection.disconnect();
        }
    }
}
