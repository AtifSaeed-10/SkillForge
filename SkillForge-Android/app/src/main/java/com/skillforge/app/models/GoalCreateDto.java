package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class GoalCreateDto {
    @SerializedName("target_hours")
    private double targetHours;

    @SerializedName("week_start")
    private String weekStart;

    public GoalCreateDto(double targetHours, String weekStart) {
        this.targetHours = targetHours;
        this.weekStart = weekStart;
    }

    public double getTargetHours() {
        return targetHours;
    }

    public String getWeekStart() {
        return weekStart;
    }
}
