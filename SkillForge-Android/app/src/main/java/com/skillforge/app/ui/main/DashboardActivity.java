package com.skillforge.app.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayoutMediator;
import com.skillforge.app.R;
import com.skillforge.app.data.SessionManager;
import com.skillforge.app.data.User;
import com.skillforge.app.databinding.ActivityDashboardBinding;
import com.skillforge.app.ui.auth.LoginActivity;
import com.skillforge.app.ui.career.CareersActivity;
import com.skillforge.app.ui.goals.WeeklyGoalsActivity;
import com.skillforge.app.ui.progress.ProgressActivity;

public class DashboardActivity extends AppCompatActivity {

    private ActivityDashboardBinding binding;
    private SessionManager sessionManager;
    private DashboardPagerAdapter pagerAdapter;
    private ActionBarDrawerToggle drawerToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        User user = sessionManager.getUser();
        if (user == null) {
            performLogout();
            return;
        }

        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        setupDrawer(user);
        setupTabs();
    }

    private void setupDrawer(User user) {
        drawerToggle = new ActionBarDrawerToggle(
                this,
                binding.drawerLayout,
                binding.toolbar,
                R.string.cd_profile,
                R.string.cd_profile
        );
        binding.drawerLayout.addDrawerListener(drawerToggle);
        drawerToggle.syncState();

        View headerView = binding.navigationView.getHeaderView(0);
        if (headerView != null) {
            TextView nameText = headerView.findViewById(R.id.navHeaderName);
            TextView emailText = headerView.findViewById(R.id.navHeaderEmail);
            TextView avatarText = headerView.findViewById(R.id.navHeaderAvatar);

            if (nameText != null) nameText.setText(user.getName());
            if (emailText != null) emailText.setText(user.getEmail());
            if (avatarText != null) avatarText.setText(user.getInitial());
        }

        binding.navigationView.setNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            binding.drawerLayout.closeDrawer(GravityCompat.START);

            if (itemId == R.id.nav_dashboard) {
                binding.viewPager.setCurrentItem(0, true);
                return true;
            } else if (itemId == R.id.nav_careers) {
                binding.viewPager.setCurrentItem(1, true);
                return true;
            } else if (itemId == R.id.nav_progress) {
                binding.viewPager.setCurrentItem(2, true);
                return true;
            } else if (itemId == R.id.nav_weekly_goals) {
                startActivity(new Intent(this, WeeklyGoalsActivity.class));
                return true;
            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            } else if (itemId == R.id.nav_logout) {
                confirmLogout();
                return true;
            }
            return false;
        });
    }

    private void setupTabs() {
        pagerAdapter = new DashboardPagerAdapter(this);
        binding.viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("Overview");
                    tab.setIcon(R.drawable.ic_logo_mark);
                    break;
                case 1:
                    tab.setText("Careers");
                    tab.setIcon(R.drawable.ic_module_career);
                    break;
                case 2:
                    tab.setText("Progress");
                    tab.setIcon(R.drawable.ic_module_progress);
                    break;
            }
        }).attach();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (drawerToggle.onOptionsItemSelected(item)) {
            return true;
        }

        int itemId = item.getItemId();
        if (itemId == R.id.action_refresh) {
            int currentTab = binding.viewPager.getCurrentItem();
            pagerAdapter.reloadTabContent(currentTab);
            Toast.makeText(this, "Refreshed current view", Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.action_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (itemId == R.id.action_settings) {
            showSettingsDialog();
            return true;
        } else if (itemId == R.id.action_logout) {
            confirmLogout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void showSettingsDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("SkillForge Settings")
                .setMessage("Application Version: 1.0.0 (Assignment 3)\nAPI Backend: FastAPI + PostgreSQL\nTarget SDK: 34\nSession: Active (" + (sessionManager.getUser() != null ? sessionManager.getUser().getEmail() : "Guest") + ")")
                .setPositiveButton("OK", null)
                .show();
    }

    private void confirmLogout() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out of SkillForge?")
                .setPositiveButton("Logout", (dialog, which) -> performLogout())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void performLogout() {
        sessionManager.clearSession();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
