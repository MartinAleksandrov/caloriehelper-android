package com.example.caloriehelper.data.dto;

public class AuthResponse {
    private String token;
    private String userId;
    private String username;
    private String email;

    public AuthResponse() {}

    public String getToken() { return token; }
    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getEmail() { return email; }
}