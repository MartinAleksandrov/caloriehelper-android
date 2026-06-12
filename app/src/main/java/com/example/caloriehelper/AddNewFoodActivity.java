package com.example.caloriehelper;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.caloriehelper.data.dto.FoodResponse;
import com.example.caloriehelper.data.repository.ApiCallback;
import com.example.caloriehelper.data.repository.FoodRepository;

public class AddNewFoodActivity extends AppCompatActivity {

    private EditText foodNameInput, caloriesInput, proteinInput, carbsInput, fatInput;
    private Button saveFoodButton;
    private ProgressBar saveProgress;

    private FoodRepository foodRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_new_food);

        foodNameInput = findViewById(R.id.foodNameInput);
        caloriesInput = findViewById(R.id.caloriesInput);
        proteinInput = findViewById(R.id.proteinInput);
        carbsInput = findViewById(R.id.carbsInput);
        fatInput = findViewById(R.id.fatInput);
        saveFoodButton = findViewById(R.id.saveFoodButton);

        // If you don't have saveProgress in your layout, add it or remove these references
        // saveProgress = findViewById(R.id.saveProgress);

        foodRepository = new FoodRepository(this);

        saveFoodButton.setOnClickListener(v -> attemptSave());
    }

    private void attemptSave() {
        String name = foodNameInput.getText().toString().trim();
        String caloriesStr = caloriesInput.getText().toString().trim();
        String proteinStr = proteinInput.getText().toString().trim();
        String carbsStr = carbsInput.getText().toString().trim();
        String fatStr = fatInput.getText().toString().trim();

        if (name.isEmpty() || caloriesStr.isEmpty() || proteinStr.isEmpty()
                || carbsStr.isEmpty() || fatStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Double calories, protein, carbs, fat;
        try {
            calories = Double.parseDouble(caloriesStr);
            protein = Double.parseDouble(proteinStr);
            carbs = Double.parseDouble(carbsStr);
            fat = Double.parseDouble(fatStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        foodRepository.createFood(name, calories, protein, carbs, fat, new ApiCallback<FoodResponse>() {
            @Override
            public void onSuccess(FoodResponse result) {
                setLoading(false);
                Toast.makeText(AddNewFoodActivity.this,
                        "Saved: " + result.getName(), Toast.LENGTH_SHORT).show();
                finish();  // Return to previous screen
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                Toast.makeText(AddNewFoodActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean isLoading) {
        saveFoodButton.setEnabled(!isLoading);
        foodNameInput.setEnabled(!isLoading);
        caloriesInput.setEnabled(!isLoading);
        proteinInput.setEnabled(!isLoading);
        carbsInput.setEnabled(!isLoading);
        fatInput.setEnabled(!isLoading);
    }
}