package com.example.caloriehelper.data.api;

import androidx.annotation.NonNull;

import com.example.caloriehelper.data.auth.TokenStorage;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {

    private final TokenStorage tokenStorage;

    public AuthInterceptor(TokenStorage tokenStorage) {
        this.tokenStorage = tokenStorage;
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request originalRequest = chain.request();

        // Skip adding token for auth endpoints (login/register don't need a token)
        String path = originalRequest.url().encodedPath();
        if (path.contains("/api/auth/")) {
            return chain.proceed(originalRequest);
        }

        // For all other requests, add the JWT if we have one
        String token = tokenStorage.getToken();
        if (token == null) {
            return chain.proceed(originalRequest);
        }

        Request authenticatedRequest = originalRequest.newBuilder()
                .header("Authorization", "Bearer " + token)
                .build();

        return chain.proceed(authenticatedRequest);
    }
}