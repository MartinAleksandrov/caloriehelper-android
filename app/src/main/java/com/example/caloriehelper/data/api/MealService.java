package com.example.caloriehelper.data.api;

import com.example.caloriehelper.data.dto.DailySummaryResponse;
import com.example.caloriehelper.data.dto.LogMealRequest;
import com.example.caloriehelper.data.dto.MealResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface MealService {

    @POST("/api/meals")
    Call<MealResponse> logMeal(@Body LogMealRequest request);

    @GET("/api/meals")
    Call<List<MealResponse>> getMealsForDate(@Query("date") String date);

    @GET("/api/meals/today")
    Call<List<MealResponse>> getTodaysMeals();

    @GET("/api/meals/summary")
    Call<DailySummaryResponse> getDailySummary(@Query("date") String date);

    @DELETE("/api/meals/{id}")
    Call<Void> deleteMeal(@Path("id") String id);
}
