package com.example.caloriehelper.data.dto;

public class MealResponse {
    private String id;
    private String foodId;
    private String foodName;
    private Double portionGrams;
    private Double calories;
    private Double protein;
    private Double carbs;
    private Double fat;
    private String consumedAt;
    private String mealType;

    public MealResponse() {}

    public String getId() { return id; }
    public String getFoodId() { return foodId; }
    public String getFoodName() { return foodName; }
    public Double getPortionGrams() { return portionGrams; }
    public Double getCalories() { return calories; }
    public Double getProtein() { return protein; }
    public Double getCarbs() { return carbs; }
    public Double getFat() { return fat; }
    public String getConsumedAt() { return consumedAt; }
    public String getMealType() { return mealType; }
}