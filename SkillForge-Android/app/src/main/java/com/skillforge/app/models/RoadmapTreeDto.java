package com.skillforge.app.models;

import java.util.ArrayList;
import java.util.List;

public class RoadmapTreeDto {
    private RoadmapSummaryDto roadmap;
    private List<TreeNodeDto> nodes = new ArrayList<>();

    public RoadmapSummaryDto getRoadmap() {
        return roadmap;
    }

    public List<TreeNodeDto> getNodes() {
        return nodes;
    }
}
