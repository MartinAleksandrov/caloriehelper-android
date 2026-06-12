package com.example.caloriehelper.data.api;

import com.example.caloriehelper.data.dto.UserResponse;

import retrofit2.Call;
import retrofit2.http.GET;

public interface UserService {

    @GET("/api/users/me")
    Call<UserResponse> getCurrentUser();
}
