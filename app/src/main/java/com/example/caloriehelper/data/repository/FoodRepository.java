package com.example.caloriehelper.data.repository;

import android.content.Context;

import com.example.caloriehelper.data.api.FoodService;
import com.example.caloriehelper.data.api.RetrofitClient;
import com.example.caloriehelper.data.dto.CreateFoodRequest;
import com.example.caloriehelper.data.dto.FoodResponse;

import java.io.IOException;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FoodRepository {

    private final FoodService foodService;

    public FoodRepository(Context context) {
        this.foodService = RetrofitClient.getInstance(context).getFoodService();
    }

    public void getAllFoods(String search, ApiCallback<List<FoodResponse>> callback) {
        foodService.getAllFoods(search).enqueue(new Callback<List<FoodResponse>>() {
            @Override
            public void onResponse(Call<List<FoodResponse>> call, Response<List<FoodResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to load foods (code " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<List<FoodResponse>> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    public void createFood(String name, Double calories, Double protein, Double carbs, Double fat,
                           ApiCallback<FoodResponse> callback) {
        CreateFoodRequest request = new CreateFoodRequest(name, calories, protein, carbs, fat);
        foodService.createFood(request).enqueue(new Callback<FoodResponse>() {
            @Override
            public void onResponse(Call<FoodResponse> call, Response<FoodResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(parseError(response));
                }
            }

            @Override
            public void onFailure(Call<FoodResponse> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    private String parseError(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                String errorJson = response.errorBody().string();
                if (errorJson.contains("\"error\"")) {
                    int start = errorJson.indexOf("\"error\"") + 10;
                    int end = errorJson.indexOf("\"", start);
                    if (end > start) return errorJson.substring(start, end);
                }
                return errorJson;
            }
        } catch (IOException e) {
            // ignore
        }
        return "Request failed (code " + response.code() + ")";
    }
}