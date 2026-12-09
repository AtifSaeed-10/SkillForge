package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class OverallProgressDto {
    @SerializedName("enrolled_roadmaps")
    private int enrolledRoadmaps;

    @SerializedName("completed_roadmaps")
    private int completedRoadmaps;

    private List<EnrolledRoadmapDto> roadmaps = new ArrayList<>();

    public int getEnrolledRoadmaps() {
        return enrolledRoadmaps;
    }

    public int getCompletedRoadmaps() {
        return completedRoadmaps;
    }

    public List<EnrolledRoadmapDto> getRoadmaps() {
        return roadmaps;
    }
}
