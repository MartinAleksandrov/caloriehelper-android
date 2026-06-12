package com.example.caloriehelper.data.dto;

public class DailySummaryResponse {
    private String date;
    private Double totalCalories;
    private Double totalProtein;
    private Double totalCarbs;
    private Double totalFat;
    private Integer mealCount;

    public DailySummaryResponse() {}

    public String getDate() { return date; }
    public Double getTotalCalories() { return totalCalories; }
    public Double getTotalProtein() { return totalProtein; }
    public Double getTotalCarbs() { return totalCarbs; }
    public Double getTotalFat() { return totalFat; }
    public Integer getMealCount() { return mealCount; }
}