package com.example.foodtrack.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.foodtrack.R;
import com.example.foodtrack.ui.notifications.Meal;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class AddFragment extends Fragment {

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_add, container, false);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        EditText etFoodName = root.findViewById(R.id.etFoodName);
        EditText etCalories = root.findViewById(R.id.etCalories);
        Spinner spinnerMealType = root.findViewById(R.id.spinnerMealType);
        TimePicker timePicker = root.findViewById(R.id.timePickerMeal);
        timePicker.setIs24HourView(true);
        EditText etNotes = root.findViewById(R.id.etNotes);
        Button btnSaveMeal = root.findViewById(R.id.btnSaveMeal);

        // Spinner setup
        String[] mealOptions = {"Breakfast", "Lunch", "Dinner", "Snack"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, mealOptions);
        spinnerMealType.setAdapter(adapter);

        btnSaveMeal.setOnClickListener(v -> {
            String name = etFoodName.getText().toString().trim();
            String caloriesStr = etCalories.getText().toString().trim();
            String type = spinnerMealType.getSelectedItem().toString();
            int hour = timePicker.getHour();
            int minute = timePicker.getMinute();
            String notes = etNotes.getText().toString().trim();

            if (name.isEmpty() || caloriesStr.isEmpty()) {
                Toast.makeText(requireContext(), "Please fill in required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int calories;
            try {
                calories = Integer.parseInt(caloriesStr);
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Calories must be a number", Toast.LENGTH_SHORT).show();
                return;
            }

            String currentUid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
            if (currentUid == null) {
                Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show();
                return;
            }

            // Convert TimePicker values to Timestamp
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, hour);
            calendar.set(Calendar.MINUTE, minute);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            Timestamp timestamp = new Timestamp(calendar.getTime());

            // Create Meal object (without mealID, Firestore auto-generates)
            Meal meal = new Meal(name, calories, type, timestamp, notes, currentUid);

            db.collection("meals")
                    .add(meal)
                    .addOnSuccessListener(documentReference -> {
                        String mealID = documentReference.getId(); // auto-generated ID

                        // Activity log
                        Map<String, Object> activity = new HashMap<>();
                        activity.put("type", "Add Meal");
                        activity.put("timestamp", Timestamp.now());
                        activity.put("userID", currentUid);

                        Map<String, Object> details = new HashMap<>();
                        details.put("mealID", mealID);
                        details.put("name", name);       // maps to "name"
                        details.put("calories", calories);
                        details.put("type", type);       // maps to "type"
                        details.put("time", timestamp);  // store Timestamp
                        details.put("notes", notes);

                        activity.put("details", details);

                        db.collection("activities")
                                .add(activity)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(requireContext(), "Meal saved & activity logged!", Toast.LENGTH_SHORT).show();

                                    // Clear inputs
                                    etFoodName.setText("");
                                    etCalories.setText("");
                                    etNotes.setText("");
                                    spinnerMealType.setSelection(0);
                                    timePicker.setHour(0);
                                    timePicker.setMinute(0);
                                })
                                .addOnFailureListener(e -> Toast.makeText(requireContext(),
                                        "Failed to log activity: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    })
                    .addOnFailureListener(e -> Toast.makeText(requireContext(),
                            "Failed to save meal: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        return root;
    }
}
