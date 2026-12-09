package com.skillforge.app.models;

import com.google.gson.annotations.SerializedName;

public class ResetPasswordRequest {
    private String token;

    @SerializedName("new_password")
    private String newPassword;

    public ResetPasswordRequest(String token, String newPassword) {
        this.token = token;
        this.newPassword = newPassword;
    }

    public String getToken() {
        return token;
    }

    public String getNewPassword() {
        return newPassword;
    }
}
