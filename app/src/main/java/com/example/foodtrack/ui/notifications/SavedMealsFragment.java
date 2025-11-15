package com.example.foodtrack.ui.notifications;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.foodtrack.R;
import com.example.foodtrack.databinding.FragmentSavedMealsBinding;
import com.example.foodtrack.ui.base.BaseFragment;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class SavedMealsFragment extends BaseFragment {

    private FragmentSavedMealsBinding binding;
    private SavedMealsAdapter adapter;
    private List<Meal> savedMeals;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentSavedMealsBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        savedMeals = new ArrayList<>();
        adapter = new SavedMealsAdapter(savedMeals, new SavedMealsAdapter.OnMealActionListener() {
            @Override
            public void onEdit(Meal meal) {
                showEditMealDialog(meal);
            }

            @Override
            public void onDelete(Meal meal) {
                db.collection("meals").document(meal.getMealID())
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            savedMeals.remove(meal);
                            adapter.notifyDataSetChanged();
                            Toast.makeText(getContext(), "Meal deleted", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to delete: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });

        binding.rvSavedMeals.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));
        binding.rvSavedMeals.setAdapter(adapter);

        loadSavedMeals();

        return root;
    }

    private void loadSavedMeals() {
        String currentUid = auth.getCurrentUser().getUid();

        db.collection("meals")
                .whereEqualTo("userID", currentUid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        savedMeals.clear();
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            String mealID = doc.getId();
                            String name = doc.getString("name");
                            int calories = doc.getLong("calories") != null ? doc.getLong("calories").intValue() : 0;
                            String type = doc.getString("type");
                            String notes = doc.getString("notes");
                            Timestamp time = doc.getTimestamp("time");
                            String userID = doc.getString("userID");

                            savedMeals.add(new Meal(mealID, name, calories, type, time, notes, userID));
                        }
                        adapter.notifyDataSetChanged();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(),
                        "Failed to load meals: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void showEditMealDialog(Meal meal) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext(), R.style.CustomAlertDialog);
        builder.setTitle("Edit Meal");

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 40, 60, 10);
        layout.setBackgroundResource(R.drawable.dialog_bg);
        layout.setClipToOutline(true);

        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        inputParams.setMargins(0, 25, 0, 0);

        TextInputLayout nameLayout = new TextInputLayout(getContext());
        nameLayout.setHint("Meal Name");
        nameLayout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_FILLED);
        nameLayout.setBoxCornerRadii(20, 20, 20, 20);
        nameLayout.setLayoutParams(inputParams);
        TextInputEditText inputName = new TextInputEditText(getContext());
        inputName.setText(meal.getName());
        nameLayout.addView(inputName);
        layout.addView(nameLayout);

        TextInputLayout caloriesLayout = new TextInputLayout(getContext());
        caloriesLayout.setHint("Calories");
        caloriesLayout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_FILLED);
        caloriesLayout.setBoxCornerRadii(20, 20, 20, 20);
        caloriesLayout.setLayoutParams(inputParams);
        TextInputEditText inputCalories = new TextInputEditText(getContext());
        inputCalories.setInputType(InputType.TYPE_CLASS_NUMBER);
        inputCalories.setText(String.valueOf(meal.getCalories()));
        caloriesLayout.addView(inputCalories);
        layout.addView(caloriesLayout);

        TextInputLayout typeLayout = new TextInputLayout(getContext());
        typeLayout.setHint("Meal Type");
        typeLayout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_FILLED);
        typeLayout.setBoxCornerRadii(20, 20, 20, 20);
        typeLayout.setLayoutParams(inputParams);
        TextInputEditText inputType = new TextInputEditText(getContext());
        inputType.setText(meal.getType());
        typeLayout.addView(inputType);
        layout.addView(typeLayout);

        TextInputLayout notesLayout = new TextInputLayout(getContext());
        notesLayout.setHint("Notes");
        notesLayout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_FILLED);
        notesLayout.setBoxCornerRadii(20, 20, 20, 20);
        notesLayout.setLayoutParams(inputParams);
        TextInputEditText inputNotes = new TextInputEditText(getContext());
        inputNotes.setText(meal.getNotes());
        notesLayout.addView(inputNotes);
        layout.addView(notesLayout);

        builder.setView(layout);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String newName = inputName.getText().toString().trim();
            int newCalories = Integer.parseInt(inputCalories.getText().toString().trim());
            String newType = inputType.getText().toString().trim();
            String newNotes = inputNotes.getText().toString().trim();

            meal.setName(newName);
            meal.setCalories(newCalories);
            meal.setType(newType);
            meal.setNotes(newNotes);

            db.collection("meals").document(meal.getMealID())
                    .set(meal)
                    .addOnSuccessListener(aVoid -> {
                        adapter.notifyDataSetChanged();
                        Toast.makeText(getContext(), "Meal updated", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to update: " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(getResources().getColor(R.color.green_500, null));
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(getResources().getColor(R.color.gray_200, null));
    }
}
