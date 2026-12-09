package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class GoalUpdateDto {
    @SerializedName("target_hours")
    private double targetHours;

    public GoalUpdateDto(double targetHours) {
        this.targetHours = targetHours;
    }

    public double getTargetHours() {
        return targetHours;
    }
}
