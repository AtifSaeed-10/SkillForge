package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class EnrolledRoadmapDto {
    @SerializedName("enrollment_id")
    private long enrollmentId;

    private String status;

    @SerializedName("enrolled_at")
    private String enrolledAt;

    @SerializedName("completed_at")
    private String completedAt;

    private RoadmapSummaryDto roadmap;
    private ProgressSummaryDto progress;

    public long getEnrollmentId() {
        return enrollmentId;
    }

    public String getStatus() {
        return status;
    }

    public String getEnrolledAt() {
        return enrolledAt;
    }

    public String getCompletedAt() {
        return completedAt;
    }

    public RoadmapSummaryDto getRoadmap() {
        return roadmap;
    }

    public ProgressSummaryDto getProgress() {
        return progress;
    }
}
