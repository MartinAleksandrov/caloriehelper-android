package com.example.caloriehelper;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.caloriehelper.data.dto.FoodResponse;
import com.example.caloriehelper.data.dto.MealResponse;
import com.example.caloriehelper.data.repository.ApiCallback;
import com.example.caloriehelper.data.repository.FoodRepository;
import com.example.caloriehelper.data.repository.MealRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AddFoodActivity extends AppCompatActivity {

    private Spinner foodSpinner;
    private EditText portionInput;
    private TextView previewCalories, previewProtein, previewCarbs, previewFat;
    private Button logFoodButton;

    private FoodRepository foodRepository;
    private MealRepository mealRepository;

    private List<FoodResponse> loadedFoods = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_food);

        foodSpinner = findViewById(R.id.foodSpinner);
        portionInput = findViewById(R.id.portionInput);
        previewCalories = findViewById(R.id.previewCalories);
        previewProtein = findViewById(R.id.previewProtein);
        previewCarbs = findViewById(R.id.previewCarbs);
        previewFat = findViewById(R.id.previewFat);
        logFoodButton = findViewById(R.id.logFoodButton);

        foodRepository = new FoodRepository(this);
        mealRepository = new MealRepository(this);

        loadFoodsIntoSpinner();

        // Recalculate preview whenever portion input changes
        portionInput.setOnFocusChangeListener((v, hasFocus) -> updatePreview());
        portionInput.setOnEditorActionListener((v, actionId, event) -> {
            updatePreview();
            return false;
        });

        logFoodButton.setOnClickListener(v -> attemptLogMeal());
    }

    private void loadFoodsIntoSpinner() {
        foodRepository.getAllFoods(null, new ApiCallback<List<FoodResponse>>() {
            @Override
            public void onSuccess(List<FoodResponse> result) {
                loadedFoods = result;
                List<String> names = new ArrayList<>();
                for (FoodResponse food : result) {
                    names.add(food.getName());
                }
                if (names.isEmpty()) {
                    names.add("No foods yet — add some first!");
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        AddFoodActivity.this,
                        android.R.layout.simple_spinner_item,
                        names);
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                foodSpinner.setAdapter(adapter);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(AddFoodActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updatePreview() {
        if (loadedFoods.isEmpty()) return;

        int position = foodSpinner.getSelectedItemPosition();
        if (position < 0 || position >= loadedFoods.size()) return;

        String portionStr = portionInput.getText().toString().trim();
        if (portionStr.isEmpty()) return;

        double portion;
        try {
            portion = Double.parseDouble(portionStr);
        } catch (NumberFormatException e) {
            return;
        }

        FoodResponse food = loadedFoods.get(position);
        double factor = portion / 100.0;

        previewCalories.setText(String.format(Locale.getDefault(),
                "Calories: %.0f", food.getCaloriesPer100g() * factor));
        previewProtein.setText(String.format(Locale.getDefault(),
                "Protein: %.1f g", food.getProteinPer100g() * factor));
        previewCarbs.setText(String.format(Locale.getDefault(),
                "Carbs: %.1f g", food.getCarbsPer100g() * factor));
        previewFat.setText(String.format(Locale.getDefault(),
                "Fat: %.1f g", food.getFatPer100g() * factor));
    }

    private void attemptLogMeal() {
        if (loadedFoods.isEmpty()) {
            Toast.makeText(this, "Add some foods to your database first", Toast.LENGTH_LONG).show();
            return;
        }

        int position = foodSpinner.getSelectedItemPosition();
        if (position < 0 || position >= loadedFoods.size()) {
            Toast.makeText(this, "Please select a food", Toast.LENGTH_SHORT).show();
            return;
        }

        String portionStr = portionInput.getText().toString().trim();
        if (portionStr.isEmpty()) {
            Toast.makeText(this, "Enter portion size in grams", Toast.LENGTH_SHORT).show();
            return;
        }

        double portion;
        try {
            portion = Double.parseDouble(portionStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid portion size", Toast.LENGTH_SHORT).show();
            return;
        }

        if (portion <= 0) {
            Toast.makeText(this, "Portion must be greater than 0", Toast.LENGTH_SHORT).show();
            return;
        }

        FoodResponse selectedFood = loadedFoods.get(position);
        logFoodButton.setEnabled(false);

        mealRepository.logMeal(selectedFood.getId(), portion, "LUNCH",
                new ApiCallback<MealResponse>() {
                    @Override
                    public void onSuccess(MealResponse result) {
                        logFoodButton.setEnabled(true);
                        Toast.makeText(AddFoodActivity.this,
                                "Logged: " + result.getFoodName() + " (" + result.getCalories().intValue() + " kcal)",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    }

                    @Override
                    public void onError(String message) {
                        logFoodButton.setEnabled(true);
                        Toast.makeText(AddFoodActivity.this, message, Toast.LENGTH_LONG).show();
                    }
                });
    }
}