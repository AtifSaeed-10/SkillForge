package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class RoadmapDetailDto {
    @SerializedName("roadmap_id")
    private long roadmapId;

    private String title;
    private String description;

    @SerializedName("estimated_hours")
    private Integer estimatedHours;

    @SerializedName("node_count")
    private int nodeCount;

    private CareerDto career;
    private LevelDto level;

    public long getRoadmapId() {
        return roadmapId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Integer getEstimatedHours() {
        return estimatedHours;
    }

    public int getNodeCount() {
        return nodeCount;
    }

    public CareerDto getCareer() {
        return career;
    }

    public LevelDto getLevel() {
        return level;
    }
}
