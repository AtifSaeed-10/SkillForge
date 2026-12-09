package com.skillforge.app.ui.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.skillforge.app.data.SessionManager;
import com.skillforge.app.databinding.ActivitySplashBinding;
import com.skillforge.app.ui.auth.LoginActivity;
import com.skillforge.app.ui.main.DashboardActivity;

/**
 * Screen 1: shows the logo and name, then routes with an explicit Intent:
 * already logged in -> Dashboard, otherwise -> Login.
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY_MS = 1800L;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable navigateRunnable = this::navigateNext;

    private ActivitySplashBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Gentle entrance animation for the logo
        binding.logoImage.setAlpha(0f);
        binding.logoImage.setScaleX(0.8f);
        binding.logoImage.setScaleY(0.8f);
        binding.logoImage.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(700L)
                .start();

        handler.postDelayed(navigateRunnable, SPLASH_DELAY_MS);
    }

    private void navigateNext() {
        SessionManager sessionManager = new SessionManager(this);
        Class<?> target = sessionManager.isLoggedIn() ? DashboardActivity.class : LoginActivity.class;
        startActivity(new Intent(this, target));
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(navigateRunnable);
        super.onDestroy();
    }
}
