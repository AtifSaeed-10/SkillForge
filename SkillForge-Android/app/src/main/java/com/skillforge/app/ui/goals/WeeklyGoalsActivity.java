package com.skillforge.app.ui.goals;

import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.skillforge.app.data.GoalsRepository;
import com.skillforge.app.databinding.ActivityWeeklyGoalsBinding;
import com.skillforge.app.models.GoalDto;

import java.util.List;
import java.util.Locale;

public class WeeklyGoalsActivity extends AppCompatActivity {

    private ActivityWeeklyGoalsBinding binding;
    private GoalsRepository goalsRepository;
    private GoalAdapter goalAdapter;

    private GoalDto currentGoal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWeeklyGoalsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        goalsRepository = new GoalsRepository(this);
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        goalAdapter = new GoalAdapter(this);
        binding.goalsHistoryRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.goalsHistoryRecyclerView.setAdapter(goalAdapter);

        binding.setGoalButton.setOnClickListener(v -> showSetGoalDialog());

        loadCurrentGoal();
        loadGoalsHistory();
    }

    private void loadCurrentGoal() {
        binding.progressIndicator.setVisibility(View.VISIBLE);

        goalsRepository.getCurrentGoal(new GoalsRepository.ApiCallback<GoalDto>() {
            @Override
            public void onSuccess(GoalDto result) {
                binding.progressIndicator.setVisibility(View.GONE);
                currentGoal = result;
                displayCurrentGoal(result);
            }

            @Override
            public void onError(String message) {
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(WeeklyGoalsActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void displayCurrentGoal(GoalDto goal) {
        if (goal != null) {
            binding.weekStartText.setText("Week Starting: " + goal.getWeekStart());
            binding.hoursSummaryText.setText(String.format(Locale.getDefault(), "%.1f / %.1f Hours Completed", goal.getCompletedHours(), goal.getTargetHours()));
            binding.percentageText.setText(String.format(Locale.getDefault(), "%.1f%%", goal.getProgressPercentage()));
            binding.progressBar.setProgress((int) Math.round(goal.getProgressPercentage()));
            binding.setGoalButton.setText("Update Target Hours");
        } else {
            binding.weekStartText.setText("No goal set for this week");
            binding.hoursSummaryText.setText("0.0 Hours Completed");
            binding.percentageText.setText("0.0%");
            binding.progressBar.setProgress(0);
            binding.setGoalButton.setText("Set Target Hours");
        }
    }

    private void loadGoalsHistory() {
        goalsRepository.getGoals(20, 0, new GoalsRepository.ApiCallback<List<GoalDto>>() {
            @Override
            public void onSuccess(List<GoalDto> result) {
                if (result != null && !result.isEmpty()) {
                    goalAdapter.setGoals(result);
                    binding.goalsHistoryRecyclerView.setVisibility(View.VISIBLE);
                    binding.emptyHistoryText.setVisibility(View.GONE);
                } else {
                    binding.goalsHistoryRecyclerView.setVisibility(View.GONE);
                    binding.emptyHistoryText.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onError(String message) {
                // Ignore history load error gracefully
            }
        });
    }

    private void showSetGoalDialog() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("e.g. 10.0");

        if (currentGoal != null) {
            input.setText(String.valueOf(currentGoal.getTargetHours()));
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Set Weekly Target Hours")
                .setMessage("Enter the total study hours you aim to complete this week:")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String value = input.getText().toString().trim();
                    if (!value.isEmpty()) {
                        try {
                            double targetHours = Double.parseDouble(value);
                            saveGoal(targetHours);
                        } catch (NumberFormatException e) {
                            Toast.makeText(WeeklyGoalsActivity.this, "Invalid number format", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveGoal(double targetHours) {
        binding.progressIndicator.setVisibility(View.VISIBLE);

        if (currentGoal != null) {
            goalsRepository.updateGoal(currentGoal.getGoalId(), targetHours, new GoalsRepository.ApiCallback<GoalDto>() {
                @Override
                public void onSuccess(GoalDto result) {
                    binding.progressIndicator.setVisibility(View.GONE);
                    Toast.makeText(WeeklyGoalsActivity.this, "Weekly goal updated!", Toast.LENGTH_SHORT).show();
                    currentGoal = result;
                    displayCurrentGoal(result);
                    loadGoalsHistory();
                }

                @Override
                public void onError(String message) {
                    binding.progressIndicator.setVisibility(View.GONE);
                    Toast.makeText(WeeklyGoalsActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        } else {
            goalsRepository.createGoal(targetHours, null, new GoalsRepository.ApiCallback<GoalDto>() {
                @Override
                public void onSuccess(GoalDto result) {
                    binding.progressIndicator.setVisibility(View.GONE);
                    Toast.makeText(WeeklyGoalsActivity.this, "Weekly goal created!", Toast.LENGTH_SHORT).show();
                    currentGoal = result;
                    displayCurrentGoal(result);
                    loadGoalsHistory();
                }

                @Override
                public void onError(String message) {
                    binding.progressIndicator.setVisibility(View.GONE);
                    Toast.makeText(WeeklyGoalsActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        }
    }
}
