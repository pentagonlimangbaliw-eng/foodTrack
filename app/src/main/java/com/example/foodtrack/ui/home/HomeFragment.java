package com.example.foodtrack.ui.home;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.foodtrack.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class HomeFragment extends Fragment {

    private TextView tvTotalCalories, tvGoalCalories;
    private TextView tvBreakfastCalories, tvLunchCalories, tvSnackCalories, tvDinnerCalories;
    private LinearLayout recentCaloriesContainer;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private int totalCalories = 0;
    private int goalCalories = 0;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_home, container, false);

        // Bind all TextViews
        tvTotalCalories = root.findViewById(R.id.tvTotalCalories);
        tvGoalCalories = root.findViewById(R.id.tvGoalCalories);
        tvBreakfastCalories = root.findViewById(R.id.tvBreakfastCalories);
        tvLunchCalories = root.findViewById(R.id.tvLunchCalories);
        tvSnackCalories = root.findViewById(R.id.tvSnackCalories);
        tvDinnerCalories = root.findViewById(R.id.tvDinnerCalories);
        recentCaloriesContainer = root.findViewById(R.id.recentCaloriesContainer);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        loadUserGoal();
        loadMeals();

        return root;
    }

    private void loadUserGoal() {
        String uid = auth.getCurrentUser().getUid();

        db.collection("users").document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Double goal = documentSnapshot.getDouble("caloriesGoal");
                        goalCalories = goal != null ? goal.intValue() : 0;
                        tvGoalCalories.setText("Goal: " + goalCalories + " kcal");
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(),
                        "Failed to load goal: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void loadMeals() {
        String uid = auth.getCurrentUser().getUid();

        db.collection("meals")
                .whereEqualTo("userID", uid)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    totalCalories = 0;
                    recentCaloriesContainer.removeAllViews();

                    // Initialize meal type totals
                    Map<String, Integer> mealTypeCalories = new HashMap<>();
                    mealTypeCalories.put("Breakfast", 0);
                    mealTypeCalories.put("Lunch", 0);
                    mealTypeCalories.put("Snack", 0);
                    mealTypeCalories.put("Dinner", 0);

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        String type = doc.getString("type");
                        Long caloriesLong = doc.getLong("calories");
                        int calories = caloriesLong != null ? caloriesLong.intValue() : 0;

                        totalCalories += calories;

                        // Add to meal type total
                        if (type != null && mealTypeCalories.containsKey(type)) {
                            mealTypeCalories.put(type, mealTypeCalories.get(type) + calories);
                        }

                        // Add recent intake
                        String foodName = doc.getString("name");
                        String timeText = "";
                        if (doc.getTimestamp("time") != null) {
                            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
                            timeText = sdf.format(doc.getTimestamp("time").toDate());
                        }
                        addRecentIntake(foodName, calories, timeText);
                    }

                    // Update total calories
                    tvTotalCalories.setText(String.valueOf(totalCalories));

                    // Update meal cards, default to 0 if no meal
                    tvBreakfastCalories.setText(mealTypeCalories.get("Breakfast") + " kcal");
                    tvLunchCalories.setText(mealTypeCalories.get("Lunch") + " kcal");
                    tvSnackCalories.setText(mealTypeCalories.get("Snack") + " kcal");
                    tvDinnerCalories.setText(mealTypeCalories.get("Dinner") + " kcal");

                })
                .addOnFailureListener(e -> Toast.makeText(getContext(),
                        "Failed to load meals: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void addRecentIntake(String foodName, int calories, String timeText) {

        LinearLayout card = new LinearLayout(getContext());
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setPadding(16, 16, 16, 16);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackgroundResource(R.drawable.meal_card_bg);
        card.setElevation(8f);

        // Food name + time
        TextView tvFood = new TextView(getContext());
        tvFood.setText(foodName + " (" + timeText + ")");
        tvFood.setTextColor(getResources().getColor(R.color.green_500, null));
        tvFood.setTextSize(16f);
        tvFood.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1
        ));

        // Calories
        TextView tvCalories = new TextView(getContext());
        tvCalories.setText(calories + " kcal");
        tvCalories.setTextColor(getResources().getColor(R.color.green_200, null));
        tvCalories.setTextSize(16f);

        card.addView(tvFood);
        card.addView(tvCalories);

        // Margin for spacing
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 16);
        card.setLayoutParams(params);

        // Add card to container
        recentCaloriesContainer.addView(card);
    }

}
