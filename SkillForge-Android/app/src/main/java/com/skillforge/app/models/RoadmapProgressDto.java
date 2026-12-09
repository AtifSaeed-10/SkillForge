package com.skillforge.app.models;

import java.util.ArrayList;
import java.util.List;

public class RoadmapProgressDto {
    private ProgressSummaryDto summary;
    private List<NodeProgressDto> nodes = new ArrayList<>();

    public ProgressSummaryDto getSummary() {
        return summary;
    }

    public List<NodeProgressDto> getNodes() {
        return nodes;
    }
}
