package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class ResourceDto {
    @SerializedName("resource_id")
    private long resourceId;

    private String title;
    private String description;

    @SerializedName("resource_type")
    private String resourceType;

    private String url;
    private String provider;

    @SerializedName("is_free")
    private boolean isFree;

    @SerializedName("sort_order")
    private int sortOrder;

    public long getResourceId() {
        return resourceId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getResourceType() {
        return resourceType;
    }

    public String getUrl() {
        return url;
    }

    public String getProvider() {
        return provider;
    }

    public boolean isFree() {
        return isFree;
    }

    public int getSortOrder() {
        return sortOrder;
    }
}
