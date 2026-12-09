package com.skillforge.app;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.skillforge.app.data.SessionManager;

/**
 * Application class: runs once when the app process starts.
 * Used here to re-apply the user's saved light/dark theme before any screen is shown.
 */
public class SkillForgeApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        SessionManager sessionManager = new SessionManager(this);
        AppCompatDelegate.setDefaultNightMode(sessionManager.getNightMode());
    }
}
