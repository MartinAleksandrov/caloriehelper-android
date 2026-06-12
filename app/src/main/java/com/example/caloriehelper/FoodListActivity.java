package com.example.caloriehelper;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.caloriehelper.data.dto.FoodResponse;
import com.example.caloriehelper.data.repository.ApiCallback;
import com.example.caloriehelper.data.repository.FoodRepository;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FoodListActivity extends AppCompatActivity {

    private TextView emptyStateText;
    private RecyclerView foodsRecyclerView;
    private FloatingActionButton addNewFoodFab;

    private FoodRepository foodRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_list);

        emptyStateText = findViewById(R.id.emptyStateText);
        foodsRecyclerView = findViewById(R.id.foodsRecyclerView);
        addNewFoodFab = findViewById(R.id.addNewFoodFab);

        foodRepository = new FoodRepository(this);

        addNewFoodFab.setOnClickListener(v -> {
            startActivity(new Intent(this, AddNewFoodActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFoods();
    }

    private void loadFoods() {
        emptyStateText.setText("Loading...");
        emptyStateText.setVisibility(View.VISIBLE);
        foodsRecyclerView.setVisibility(View.GONE);

        foodRepository.getAllFoods(null, new ApiCallback<List<FoodResponse>>() {
            @Override
            public void onSuccess(List<FoodResponse> result) {
                if (result.isEmpty()) {
                    emptyStateText.setText("No foods yet. Tap + to add some!");
                } else {
                    List<String> lines = new ArrayList<>();
                    for (FoodResponse food : result) {
                        lines.add(String.format(Locale.getDefault(),
                                "• %s — %.0f kcal/100g", food.getName(), food.getCaloriesPer100g()));
                    }
                    emptyStateText.setText(TextUtils.join("\n", lines));
                }
            }

            @Override
            public void onError(String message) {
                emptyStateText.setText("Error: " + message);
                Toast.makeText(FoodListActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}