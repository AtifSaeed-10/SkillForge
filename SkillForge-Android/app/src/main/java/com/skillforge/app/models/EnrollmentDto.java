package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class EnrollmentDto {
    @SerializedName("enrollment_id")
    private long enrollmentId;

    @SerializedName("roadmap_id")
    private long roadmapId;

    private String status;

    @SerializedName("enrolled_at")
    private String enrolledAt;

    @SerializedName("completed_at")
    private String completedAt;

    public long getEnrollmentId() {
        return enrollmentId;
    }

    public long getRoadmapId() {
        return roadmapId;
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
}
