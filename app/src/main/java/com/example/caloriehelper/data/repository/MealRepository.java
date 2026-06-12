package com.example.caloriehelper.data.repository;

import android.content.Context;

import com.example.caloriehelper.data.api.MealService;
import com.example.caloriehelper.data.api.RetrofitClient;
import com.example.caloriehelper.data.dto.DailySummaryResponse;
import com.example.caloriehelper.data.dto.LogMealRequest;
import com.example.caloriehelper.data.dto.MealResponse;

import java.io.IOException;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MealRepository {

    private final MealService mealService;

    public MealRepository(Context context) {
        this.mealService = RetrofitClient.getInstance(context).getMealService();
    }

    public void logMeal(String foodId, Double portionGrams, String mealType,
                        ApiCallback<MealResponse> callback) {
        // consumedAt = null lets the server use Instant.now()
        LogMealRequest request = new LogMealRequest(foodId, portionGrams, null, mealType);
        mealService.logMeal(request).enqueue(new Callback<MealResponse>() {
            @Override
            public void onResponse(Call<MealResponse> call, Response<MealResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError(parseError(response));
                }
            }

            @Override
            public void onFailure(Call<MealResponse> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    public void getTodaysMeals(ApiCallback<List<MealResponse>> callback) {
        mealService.getTodaysMeals().enqueue(new Callback<List<MealResponse>>() {
            @Override
            public void onResponse(Call<List<MealResponse>> call, Response<List<MealResponse>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to load meals (code " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<List<MealResponse>> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    public void getDailySummary(ApiCallback<DailySummaryResponse> callback) {
        // null date = today on server side
        mealService.getDailySummary(null).enqueue(new Callback<DailySummaryResponse>() {
            @Override
            public void onResponse(Call<DailySummaryResponse> call, Response<DailySummaryResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to load summary (code " + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<DailySummaryResponse> call, Throwable t) {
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