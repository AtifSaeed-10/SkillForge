package com.skillforge.app.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.skillforge.app.R;
import com.skillforge.app.data.SessionManager;
import com.skillforge.app.data.User;
import com.skillforge.app.databinding.ActivityDashboardBinding;
import com.skillforge.app.ui.auth.LoginActivity;
import com.skillforge.app.ui.career.CareersActivity;
import com.skillforge.app.ui.goals.WeeklyGoalsActivity;
import com.skillforge.app.ui.progress.ProgressActivity;

import java.util.Calendar;

/** Screen 6: main modules shown as cards in a GridLayout, each with an icon and text. */
public class DashboardActivity extends AppCompatActivity {

    private ActivityDashboardBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager sessionManager = new SessionManager(this);
        User user = sessionManager.getUser();
        if (user == null) {
            // Not logged in (e.g. session cleared): go back to Login
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.greetingText.setText(greetingForNow());
        binding.userNameText.setText(user.getName());
        binding.avatarText.setText(user.getInitial());
        binding.avatarText.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        // Phase 1 modules: screens are built feature by feature, so for now each card
        // gives feedback instead of pretending to be finished.
        binding.cardCareer.setOnClickListener(v ->
                startActivity(new Intent(this, CareersActivity.class)));
        binding.cardTree.setOnClickListener(v ->
                startActivity(new Intent(this, CareersActivity.class)));
        binding.cardResources.setOnClickListener(v ->
                startActivity(new Intent(this, CareersActivity.class)));
        binding.cardProgress.setOnClickListener(v ->
                startActivity(new Intent(this, ProgressActivity.class)));
        binding.cardGoals.setOnClickListener(v ->
                startActivity(new Intent(this, WeeklyGoalsActivity.class)));
        setupModule(binding.cardProjects, R.string.module_projects);
    }

    private void setupModule(View card, @StringRes final int titleRes) {
        card.setOnClickListener(v -> Snackbar.make(
                binding.getRoot(),
                getString(R.string.module_coming_soon, getString(titleRes)),
                Snackbar.LENGTH_SHORT).show());
    }

    @StringRes
    private int greetingForNow() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        if (hour < 12) {
            return R.string.greeting_morning;
        } else if (hour < 18) {
            return R.string.greeting_afternoon;
        }
        return R.string.greeting_evening;
    }
}
