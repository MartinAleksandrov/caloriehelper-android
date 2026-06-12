package com.example.caloriehelper.data.repository;

public interface ApiCallback<T> {
    void onSuccess(T result);
    void onError(String message);
}