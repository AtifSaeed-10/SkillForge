package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class NodeRefDto {
    @SerializedName("node_id")
    private long nodeId;

    @SerializedName("node_code")
    private String nodeCode;

    private String title;

    @SerializedName("node_type")
    private String nodeType;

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
}
