package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class RoadmapSummaryDto {
    @SerializedName("roadmap_id")
    private long roadmapId;

    @SerializedName("career_id")
    private long careerId;

    @SerializedName("career_title")
    private String careerTitle;

    @SerializedName("level_id")
    private long levelId;

    @SerializedName("level_name")
    private String levelName;

    private String title;
    private String description;

    @SerializedName("estimated_hours")
    private Integer estimatedHours;

    @SerializedName("node_count")
    private int nodeCount;

    public long getRoadmapId() {
        return roadmapId;
    }

    public long getCareerId() {
        return careerId;
    }

    public String getCareerTitle() {
        return careerTitle;
    }

    public long getLevelId() {
        return levelId;
    }

    public String getLevelName() {
        return levelName;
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
}
