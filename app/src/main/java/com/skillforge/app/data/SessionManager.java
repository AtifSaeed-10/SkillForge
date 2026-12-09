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
    private static final String KEY_NIGHT_MODE = "night_mode";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(User user) {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_NAME, user.getName())
                .putString(KEY_EMAIL, user.getEmail())
                .apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false) && prefs.getString(KEY_EMAIL, null) != null;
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
                .apply();
    }

    public int getNightMode() {
        return prefs.getInt(KEY_NIGHT_MODE, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
    }

    public void setNightMode(int mode) {
        prefs.edit().putInt(KEY_NIGHT_MODE, mode).apply();
    }
}
