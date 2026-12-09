package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class GoalDto {
    @SerializedName("goal_id")
    private long goalId;

    @SerializedName("week_start")
    private String weekStart;

    @SerializedName("target_hours")
    private double targetHours;

    @SerializedName("completed_hours")
    private double completedHours;

    @SerializedName("remaining_hours")
    private double remainingHours;

    @SerializedName("progress_percentage")
    private double progressPercentage;

    @SerializedName("created_at")
    private String createdAt;

    public long getGoalId() {
        return goalId;
    }

    public String getWeekStart() {
        return weekStart;
    }

    public double getTargetHours() {
        return targetHours;
    }

    public double getCompletedHours() {
        return completedHours;
    }

    public double getRemainingHours() {
        return remainingHours;
    }

    public double getProgressPercentage() {
        return progressPercentage;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
