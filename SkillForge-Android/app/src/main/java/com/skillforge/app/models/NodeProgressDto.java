package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class NodeProgressDto {
    @SerializedName("node_id")
    private long nodeId;

    @SerializedName("roadmap_id")
    private long roadmapId;

    private String status;

    @SerializedName("started_at")
    private String startedAt;

    @SerializedName("completed_at")
    private String completedAt;

    @SerializedName("updated_at")
    private String updatedAt;

    public long getNodeId() {
        return nodeId;
    }

    public long getRoadmapId() {
        return roadmapId;
    }

    public String getStatus() {
        return status;
    }

    public String getStartedAt() {
        return startedAt;
    }

    public String getCompletedAt() {
        return completedAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}
