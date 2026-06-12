package com.example.caloriehelper.data.dto;

public class FoodResponse {
    private String id;
    private String name;
    private Double caloriesPer100g;
    private Double proteinPer100g;
    private Double carbsPer100g;
    private Double fatPer100g;
    private String createdAt;

    public FoodResponse() {}

    public String getId() { return id; }
    public String getName() { return name; }
    public Double getCaloriesPer100g() { return caloriesPer100g; }
    public Double getProteinPer100g() { return proteinPer100g; }
    public Double getCarbsPer100g() { return carbsPer100g; }
    public Double getFatPer100g() { return fatPer100g; }
    public String getCreatedAt() { return createdAt; }
}