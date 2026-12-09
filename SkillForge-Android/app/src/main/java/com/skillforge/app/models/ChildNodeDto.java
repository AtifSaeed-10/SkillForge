package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class ChildNodeDto {
    @SerializedName("node_id")
    private long nodeId;

    @SerializedName("node_code")
    private String nodeCode;

    private String title;

    @SerializedName("node_type")
    private String nodeType;

    @SerializedName("sort_order")
    private int sortOrder;

    @SerializedName("estimated_hours")
    private Integer estimatedHours;

    @SerializedName("is_required")
    private boolean isRequired;

    public long getNodeId() {
        return nodeId;
    }

    public String getNodeCode() {
        return nodeCode;
    }

    public String getTitle() {
        return title;
    }

    public String getNodeType() {
        return nodeType;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public Integer getEstimatedHours() {
        return estimatedHours;
    }

    public boolean isRequired() {
        return isRequired;
    }
}
