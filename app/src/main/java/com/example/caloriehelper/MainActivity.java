package com.example.caloriehelper;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.caloriehelper.data.dto.DailySummaryResponse;
import com.example.caloriehelper.data.repository.ApiCallback;
import com.example.caloriehelper.data.repository.AuthRepository;
import com.example.caloriehelper.data.repository.MealRepository;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView caloriesLabel, proteinLabel, carbsLabel, fatLabel;
    private Button addFoodButton, manageFoodsButton;

    private AuthRepository authRepository;
    private MealRepository mealRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize repositories
        authRepository = new AuthRepository(this);
        mealRepository = new MealRepository(this);

        // Auto-login check: if not logged in, redirect to Login
        if (!authRepository.isLoggedIn()) {
            redirectToLogin();
            return;
        }

        // Setup edge-to-edge insets if you have this code
        EdgeToEdge.enable(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Find views
        caloriesLabel = findViewById(R.id.caloriesLabel);
        proteinLabel = findViewById(R.id.proteinLabel);
        carbsLabel = findViewById(R.id.carbsLabel);
        fatLabel = findViewById(R.id.fatLabel);
        addFoodButton = findViewById(R.id.addFoodButton);
        manageFoodsButton = findViewById(R.id.manageFoodsButton);

        // Set up navigation
        addFoodButton.setOnClickListener(v -> {
            startActivity(new Intent(this, AddFoodActivity.class));
        });
        manageFoodsButton.setOnClickListener(v -> {
            startActivity(new Intent(this, FoodListActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh data every time the screen becomes visible
        // (e.g. after coming back from logging a meal)
        if (authRepository.isLoggedIn()) {
            loadDailySummary();
        }
    }

    private void loadDailySummary() {
        // Show loading state
        caloriesLabel.setText("Today's Calories: ...");
        proteinLabel.setText("Protein: ...");
        carbsLabel.setText("Carbs: ...");
        fatLabel.setText("Fat: ...");

        mealRepository.getDailySummary(new ApiCallback<DailySummaryResponse>() {
            @Override
            public void onSuccess(DailySummaryResponse result) {
                caloriesLabel.setText(String.format(Locale.getDefault(),
                        "Today's Calories: %.0f kcal", result.getTotalCalories()));
                proteinLabel.setText(String.format(Locale.getDefault(),
                        "Protein: %.1fg", result.getTotalProtein()));
                carbsLabel.setText(String.format(Locale.getDefault(),
                        "Carbs: %.1fg", result.getTotalCarbs()));
                fatLabel.setText(String.format(Locale.getDefault(),
                        "Fat: %.1fg", result.getTotalFat()));
            }

            @Override
            public void onError(String message) {
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
                // If unauthorized, the token is invalid — push back to login
                if (message.contains("401") || message.toLowerCase().contains("unauthor")) {
                    authRepository.logout();
                    redirectToLogin();
                }
            }
        });
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}