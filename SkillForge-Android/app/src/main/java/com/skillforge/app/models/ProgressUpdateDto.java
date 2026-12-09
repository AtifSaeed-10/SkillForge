package com.skillforge.app.models;

public class ProgressUpdateDto {
    private String status;

    public ProgressUpdateDto(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
