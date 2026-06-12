package com.example.caloriehelper.data.api;

import com.example.caloriehelper.data.dto.CreateFoodRequest;
import com.example.caloriehelper.data.dto.FoodResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface FoodService {

    @GET("/api/foods")
    Call<List<FoodResponse>> getAllFoods(@Query("search") String search);

    @GET("/api/foods/{id}")
    Call<FoodResponse> getFoodById(@Path("id") String id);

    @POST("/api/foods")
    Call<FoodResponse> createFood(@Body CreateFoodRequest request);

    @DELETE("/api/foods/{id}")
    Call<Void> deleteFood(@Path("id") String id);
}
