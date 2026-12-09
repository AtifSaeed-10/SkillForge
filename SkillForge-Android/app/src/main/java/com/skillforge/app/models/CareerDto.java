package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class CareerDto {
    @SerializedName("career_id")
    private long careerId;

    private String title;
    private String slug;
    private String description;
    private String icon;

    public long getCareerId() {
        return careerId;
    }

    public String getTitle() {
        return title;
    }

    public String getSlug() {
        return slug;
    }

    public String getDescription() {
        return description;
    }

    public String getIcon() {
        return icon;
    }
}
