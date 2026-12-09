package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class NodeProgressUpdateDto {
    private NodeProgressDto node;

    @SerializedName("roadmap_progress")
    private ProgressSummaryDto roadmapProgress;

    public NodeProgressDto getNode() {
        return node;
    }

    public ProgressSummaryDto getRoadmapProgress() {
        return roadmapProgress;
    }
}
