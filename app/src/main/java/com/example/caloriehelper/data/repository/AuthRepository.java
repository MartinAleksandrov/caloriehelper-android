package com.example.caloriehelper.data.repository;

import android.content.Context;

import com.example.caloriehelper.data.api.AuthService;
import com.example.caloriehelper.data.api.RetrofitClient;
import com.example.caloriehelper.data.auth.TokenStorage;
import com.example.caloriehelper.data.dto.AuthResponse;
import com.example.caloriehelper.data.dto.LoginRequest;
import com.example.caloriehelper.data.dto.RegisterRequest;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {

    private final AuthService authService;
    private final TokenStorage tokenStorage;

    public AuthRepository(Context context) {
        RetrofitClient client = RetrofitClient.getInstance(context);
        this.authService = client.getAuthService();
        this.tokenStorage = client.getTokenStorage();
    }

    public void register(String username, String email, String password,
                         ApiCallback<AuthResponse> callback) {
        RegisterRequest request = new RegisterRequest(username, email, password);
        authService.register(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse auth = response.body();
                    tokenStorage.saveAuth(auth.getToken(), auth.getUserId(), auth.getUsername());
                    callback.onSuccess(auth);
                } else {
                    callback.onError(parseError(response));
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    public void login(String username, String password, ApiCallback<AuthResponse> callback) {
        LoginRequest request = new LoginRequest(username, password);
        authService.login(request).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse auth = response.body();
                    tokenStorage.saveAuth(auth.getToken(), auth.getUserId(), auth.getUsername());
                    callback.onSuccess(auth);
                } else if (response.code() == 401) {
                    callback.onError("Invalid username or password");
                } else {
                    callback.onError(parseError(response));
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    public void logout() {
        tokenStorage.clearAuth();
    }

    public boolean isLoggedIn() {
        return tokenStorage.isLoggedIn();
    }

    private String parseError(Response<?> response) {
        try {
            if (response.errorBody() != null) {
                String errorJson = response.errorBody().string();
                // Server returns: {"error": "..."}  or {"error": "...", "details": {...}}
                if (errorJson.contains("\"error\"")) {
                    int start = errorJson.indexOf("\"error\"") + 10;
                    int end = errorJson.indexOf("\"", start);
                    if (end > start) {
                        return errorJson.substring(start, end);
                    }
                }
                return errorJson;
            }
        } catch (IOException e) {
            // ignore
        }
        return "Request failed (code " + response.code() + ")";
    }
}