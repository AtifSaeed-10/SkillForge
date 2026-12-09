package com.skillforge.app.data;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Keeps the login session and UI preferences in SharedPreferences.
 *
 * When the FastAPI backend is connected, the JWT access token will also be stored here
 * (ideally in encrypted storage backed by the Android Keystore).
 */
public class SessionManager {

    private static final String PREFS_NAME = "skillforge_session";
    private static final String KEY_LOGGED_IN = "logged_in";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_TOKEN = "jwt_token";
    private static final String KEY_NIGHT_MODE = "night_mode";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(User user) {
        saveSession(user, null, 0, user != null ? user.getUsername() : "");
    }

    public void saveSession(User user, String token, long userId, String username) {
        SharedPreferences.Editor editor = prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_NAME, user != null ? user.getName() : "")
                .putString(KEY_EMAIL, user != null ? user.getEmail() : "")
                .putString(KEY_USERNAME, username != null ? username : (user != null ? user.getUsername() : ""))
                .putLong(KEY_USER_ID, userId);
        if (token != null) {
            editor.putString(KEY_TOKEN, token);
        }
        editor.apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false) && prefs.getString(KEY_EMAIL, null) != null;
    }

    public String getAuthToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public long getUserId() {
        return prefs.getLong(KEY_USER_ID, 0);
    }

    public String getUsername() {
        return prefs.getString(KEY_USERNAME, "");
    }

    /** @return the signed-in user, or null when nobody is logged in. */
    public User getUser() {
        if (!isLoggedIn()) {
            return null;
        }
        return new User(prefs.getString(KEY_NAME, ""), prefs.getString(KEY_EMAIL, ""));
    }

    /** Clears the login session but keeps UI preferences such as dark mode. */
    public void clearSession() {
        prefs.edit()
                .remove(KEY_LOGGED_IN)
                .remove(KEY_NAME)
                .remove(KEY_EMAIL)
                .remove(KEY_USERNAME)
                .remove(KEY_USER_ID)
                .remove(KEY_TOKEN)
                .apply();
    }

    public int getNightMode() {
        return prefs.getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    public void setNightMode(int mode) {
        prefs.edit().putInt(KEY_NIGHT_MODE, mode).apply();
    }
}
