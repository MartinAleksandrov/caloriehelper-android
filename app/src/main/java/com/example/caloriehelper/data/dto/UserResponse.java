package com.example.caloriehelper.data.dto;

public class UserResponse {
    private String id;
    private String username;
    private String email;
    private String createdAt;

    public UserResponse() {}

    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getCreatedAt() { return createdAt; }
}