package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class UserOutDto {
    @SerializedName("user_id")
    private long userId;

    @SerializedName("full_name")
    private String fullName;

    private String username;
    private String email;

    @SerializedName("created_at")
    private String createdAt;

    public long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
