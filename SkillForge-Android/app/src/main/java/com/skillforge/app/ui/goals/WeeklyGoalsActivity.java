package com.skillforge.app.ui.goals;

import android.os.Bundle;
import android.text.InputType;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.skillforge.app.R;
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

        // Register for Context Menu (Requirement D)
        registerForContextMenu(binding.goalsHistoryRecyclerView);

        // Popup Menu listener (Requirement E)
        goalAdapter.setOnGoalListener(new GoalAdapter.OnGoalListener() {
            @Override
            public void onViewDetails(GoalDto goal) {
                showGoalDetailsDialog(goal);
            }

            @Override
            public void onEditGoal(GoalDto goal) {
                showEditGoalDialog(goal);
            }

            @Override
            public void onDeleteGoal(GoalDto goal) {
                confirmDeleteGoal(goal);
            }
        });

        binding.setGoalButton.setOnClickListener(v -> showSetGoalDialog());

        loadCurrentGoal();
        loadGoalsHistory();
    }

    // Context Menu implementation (Requirement D)
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.goal_context_menu, menu);

        int pos = goalAdapter.getContextMenuPosition();
        GoalDto selectedGoal = goalAdapter.getGoalAt(pos);
        if (selectedGoal != null) {
            menu.setHeaderTitle("Goal: Week of " + selectedGoal.getWeekStart());
        } else {
            menu.setHeaderTitle("Goal Options");
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int pos = goalAdapter.getContextMenuPosition();
        GoalDto selectedGoal = goalAdapter.getGoalAt(pos);
        if (selectedGoal == null) {
            return super.onContextItemSelected(item);
        }

        int itemId = item.getItemId();
        if (itemId == R.id.action_context_view_details) {
            showGoalDetailsDialog(selectedGoal);
            return true;
        } else if (itemId == R.id.action_context_edit) {
            showEditGoalDialog(selectedGoal);
            return true;
        } else if (itemId == R.id.action_context_delete) {
            confirmDeleteGoal(selectedGoal);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void showGoalDetailsDialog(GoalDto goal) {
        String details = String.format(Locale.getDefault(),
                "Week Starting: %s\nTarget Hours: %.1f hrs\nCompleted Hours: %.1f hrs\nProgress: %.1f%%\nStatus: %s",
                goal.getWeekStart(),
                goal.getTargetHours(),
                goal.getCompletedHours(),
                goal.getProgressPercentage(),
                goal.getProgressPercentage() >= 100.0 ? "Completed 🎉" : "In Progress 📈"
        );

        new MaterialAlertDialogBuilder(this)
                .setTitle("Goal Details")
                .setMessage(details)
                .setPositiveButton("Close", null)
                .setNeutralButton("Edit Goal", (dialog, which) -> showEditGoalDialog(goal))
                .show();
    }

    private void showEditGoalDialog(GoalDto goal) {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setText(String.valueOf(goal.getTargetHours()));

        new MaterialAlertDialogBuilder(this)
                .setTitle("Edit Goal Target")
                .setMessage("Update target hours for week of " + goal.getWeekStart() + ":")
                .setView(input)
                .setPositiveButton("Update", (dialog, which) -> {
                    String value = input.getText().toString().trim();
                    if (!value.isEmpty()) {
                        try {
                            double targetHours = Double.parseDouble(value);
                            updateSpecificGoal(goal.getGoalId(), targetHours);
                        } catch (NumberFormatException e) {
                            Toast.makeText(WeeklyGoalsActivity.this, "Invalid number format", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDeleteGoal(GoalDto goal) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Goal")
                .setMessage("Are you sure you want to delete the goal for week of " + goal.getWeekStart() + "?")
                .setPositiveButton("Delete", (dialog, which) -> deleteSpecificGoal(goal.getGoalId()))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateSpecificGoal(long goalId, double targetHours) {
        binding.progressIndicator.setVisibility(View.VISIBLE);
        goalsRepository.updateGoal(goalId, targetHours, new GoalsRepository.ApiCallback<GoalDto>() {
            @Override
            public void onSuccess(GoalDto result) {
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(WeeklyGoalsActivity.this, "Goal updated successfully!", Toast.LENGTH_SHORT).show();
                loadCurrentGoal();
                loadGoalsHistory();
            }

            @Override
            public void onError(String message) {
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(WeeklyGoalsActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void deleteSpecificGoal(long goalId) {
        binding.progressIndicator.setVisibility(View.VISIBLE);
        goalsRepository.deleteGoal(goalId, new GoalsRepository.ApiCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(WeeklyGoalsActivity.this, "Goal deleted successfully!", Toast.LENGTH_SHORT).show();
                loadCurrentGoal();
                loadGoalsHistory();
            }

            @Override
            public void onError(String message) {
                binding.progressIndicator.setVisibility(View.GONE);
                Toast.makeText(WeeklyGoalsActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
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
