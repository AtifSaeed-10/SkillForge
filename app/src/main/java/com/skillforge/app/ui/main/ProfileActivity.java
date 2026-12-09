package com.skillforge.app.ui.main;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.skillforge.app.R;
import com.skillforge.app.data.SessionManager;
import com.skillforge.app.data.User;
import com.skillforge.app.databinding.ActivityProfileBinding;
import com.skillforge.app.ui.auth.LoginActivity;

/** Screen 7: shows the user's information, a dark-mode switch and the Logout option. */
public class ProfileActivity extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager = new SessionManager(this);

        User user = sessionManager.getUser();
        if (user == null) {
            goToLogin();
            return;
        }

        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        binding.avatarText.setText(user.getInitial());
        binding.nameText.setText(user.getName());
        binding.emailText.setText(user.getEmail());
        binding.usernameValue.setText(user.getUsername());
        binding.emailValue.setText(user.getEmail());
        binding.accountTypeValue.setText(R.string.profile_account_value);

        setupDarkModeSwitch();
        binding.logoutButton.setOnClickListener(v -> confirmLogout());
    }

    private void setupDarkModeSwitch() {
        int nightFlag = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        // Set the initial state BEFORE attaching the listener so it does not fire
        binding.darkModeSwitch.setChecked(nightFlag == Configuration.UI_MODE_NIGHT_YES);
        binding.darkModeSwitch.setOnCheckedChangeListener((button, isChecked) -> {
            int mode = isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
            sessionManager.setNightMode(mode);
            // Switches the theme (alternative night colours) and recreates the visible screens
            AppCompatDelegate.setDefaultNightMode(mode);
        });
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_logout_title)
                .setMessage(R.string.dialog_logout_message)
                .setPositiveButton(R.string.action_logout, (dialog, which) -> {
                    sessionManager.clearSession();
                    goToLogin();
                })
                .setNegativeButton(R.string.action_cancel, null)
                .show();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
