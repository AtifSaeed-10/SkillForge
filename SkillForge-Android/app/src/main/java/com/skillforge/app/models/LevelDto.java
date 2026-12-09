package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class LevelDto {
    @SerializedName("level_id")
    private long levelId;

    private String name;
    private String description;

    public long getLevelId() {
        return levelId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
