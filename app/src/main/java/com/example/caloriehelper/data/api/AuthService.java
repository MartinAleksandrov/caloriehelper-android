package com.example.caloriehelper.data.api;

import com.example.caloriehelper.data.dto.AuthResponse;
import com.example.caloriehelper.data.dto.LoginRequest;
import com.example.caloriehelper.data.dto.RegisterRequest;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthService {

    @POST("/api/auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("/api/auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

}
