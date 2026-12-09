package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class ProgressSummaryDto {
    @SerializedName("roadmap_id")
    private long roadmapId;

    @SerializedName("total_nodes")
    private int totalNodes;

    @SerializedName("completed_nodes")
    private int completedNodes;

    @SerializedName("started_nodes")
    private int startedNodes;

    @SerializedName("not_started_nodes")
    private int notStartedNodes;

    @SerializedName("remaining_nodes")
    private int remainingNodes;

    @SerializedName("required_nodes")
    private int requiredNodes;

    @SerializedName("required_completed")
    private int requiredCompleted;

    @SerializedName("completion_percentage")
    private double completionPercentage;

    @SerializedName("estimated_hours_total")
    private int estimatedHoursTotal;

    @SerializedName("estimated_hours_completed")
    private int estimatedHoursCompleted;

    @SerializedName("enrollment_status")
    private String enrollmentStatus;

    public long getRoadmapId() {
        return roadmapId;
    }

    public int getTotalNodes() {
        return totalNodes;
    }

    public int getCompletedNodes() {
        return completedNodes;
    }

    public int getStartedNodes() {
        return startedNodes;
    }

    public int getNotStartedNodes() {
        return notStartedNodes;
    }

    public int getRemainingNodes() {
        return remainingNodes;
    }

    public int getRequiredNodes() {
        return requiredNodes;
    }

    public int getRequiredCompleted() {
        return requiredCompleted;
    }

    public double getCompletionPercentage() {
        return completionPercentage;
    }

    public int getEstimatedHoursTotal() {
        return estimatedHoursTotal;
    }

    public int getEstimatedHoursCompleted() {
        return estimatedHoursCompleted;
    }

    public String getEnrollmentStatus() {
        return enrollmentStatus;
    }
}
