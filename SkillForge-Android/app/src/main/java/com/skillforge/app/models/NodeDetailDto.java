package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class NodeDetailDto {
    @SerializedName("node_id")
    private long nodeId;

    @SerializedName("roadmap_id")
    private long roadmapId;

    @SerializedName("roadmap_title")
    private String roadmapTitle;

    @SerializedName("node_code")
    private String nodeCode;

    private String title;
    private String description;

    @SerializedName("node_type")
    private String nodeType;

    @SerializedName("sort_order")
    private int sortOrder;

    @SerializedName("estimated_hours")
    private Integer estimatedHours;

    @SerializedName("is_required")
    private boolean isRequired;

    private NodeRefDto parent;
    private List<ChildNodeDto> children = new ArrayList<>();
    private List<NodeRefDto> prerequisites = new ArrayList<>();
    private List<ResourceDto> resources = new ArrayList<>();

    @SerializedName("user_status")
    private String userStatus;

    public long getNodeId() {
        return nodeId;
    }

    public long getRoadmapId() {
        return roadmapId;
    }

    public String getRoadmapTitle() {
        return roadmapTitle;
    }

    public String getNodeCode() {
        return nodeCode;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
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

    public NodeRefDto getParent() {
        return parent;
    }

    public List<ChildNodeDto> getChildren() {
        return children;
    }

    public List<NodeRefDto> getPrerequisites() {
        return prerequisites;
    }

    public List<ResourceDto> getResources() {
        return resources;
    }

    public String getUserStatus() {
        return userStatus;
    }
}
