package com.example.caloriehelper.data.dto;

public class LogMealRequest {
    private String foodId;
    private Double portionGrams;
    private String consumedAt;  // optional, can be null
    private String mealType;

    public LogMealRequest(String foodId, Double portionGrams, String consumedAt, String mealType) {
        this.foodId = foodId;
        this.portionGrams = portionGrams;
        this.consumedAt = consumedAt;
        this.mealType = mealType;
    }

    public String getFoodId() { return foodId; }
    public Double getPortionGrams() { return portionGrams; }
    public String getConsumedAt() { return consumedAt; }
    public String getMealType() { return mealType; }
}