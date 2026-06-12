package com.example.caloriehelper.data.api;

import android.content.Context;

import com.example.caloriehelper.data.auth.TokenStorage;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // ⚠️ REPLACE WITH YOUR ACTUAL RENDER URL
    private static final String BASE_URL = "https://caloriehelper-api.onrender.com/";

    private static RetrofitClient instance;
    private final Retrofit retrofit;
    private final TokenStorage tokenStorage;

    // Services
    private final AuthService authService;
    private final UserService userService;
    private final FoodService foodService;
    private final MealService mealService;

    private RetrofitClient(Context context) {
        this.tokenStorage = new TokenStorage(context);

        // Logging interceptor (logs HTTP traffic to logcat — great for debugging)
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // Auth interceptor (attaches JWT to every protected request)
        AuthInterceptor authInterceptor = new com.example.caloriehelper.data.api.AuthInterceptor(tokenStorage);

        // OkHttp client with both interceptors + reasonable timeouts
        OkHttpClient httpClient = new OkHttpClient.Builder()
                .addInterceptor(authInterceptor)
                .addInterceptor(loggingInterceptor)
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();

        // Retrofit instance
        retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(httpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        // Create service implementations
        authService = retrofit.create(AuthService.class);
        userService = retrofit.create(UserService.class);
        foodService = retrofit.create(FoodService.class);
        mealService = retrofit.create(MealService.class);
    }

    public static synchronized RetrofitClient getInstance(Context context) {
        if (instance == null) {
            instance = new RetrofitClient(context);
        }
        return instance;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public UserService getUserService() {
        return userService;
    }

    public FoodService getFoodService() {
        return foodService;
    }

    public MealService getMealService() {
        return mealService;
    }

    public TokenStorage getTokenStorage() {
        return tokenStorage;
    }
}