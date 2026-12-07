package com.example.cc.data;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Saves the logged in user's token, id and role in SharedPreferences
 * so they stay logged in after closing the app.
 */
public class SessionManager {

    private static final String PREFS = "community_crops_session";
    private static final String KEY_ACCESS = "access_token";
    private static final String KEY_REFRESH = "refresh_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_ROLE = "role";
    private static final String KEY_NAME = "full_name";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void saveTokens(String accessToken, String refreshToken, String userId) {
        prefs.edit()
                .putString(KEY_ACCESS, accessToken)
                .putString(KEY_REFRESH, refreshToken)
                .putString(KEY_USER_ID, userId)
                .apply();
    }

    public void saveProfile(String fullName, String role) {
        prefs.edit().putString(KEY_NAME, fullName).putString(KEY_ROLE, role).apply();
    }

    public boolean isLoggedIn() {
        return getAccessToken() != null;
    }

    public String getAccessToken() {
        return prefs.getString(KEY_ACCESS, null);
    }

    public String getRefreshToken() {
        return prefs.getString(KEY_REFRESH, null);
    }

    public String getUserId() {
        return prefs.getString(KEY_USER_ID, null);
    }

    public String getRole() {
        return prefs.getString(KEY_ROLE, null);
    }

    public String getFullName() {
        return prefs.getString(KEY_NAME, null);
    }

    public boolean isFarmer() {
        return "FARMER".equals(getRole());
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
