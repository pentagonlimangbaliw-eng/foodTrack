package com.example.foodtrack.ui.notifications;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.foodtrack.R;

import java.util.List;

public class SavedMealsAdapter extends RecyclerView.Adapter<SavedMealsAdapter.MealViewHolder> {

    private List<Meal> meals;
    private OnMealActionListener listener;

    // Interface to handle edit and delete actions
    public interface OnMealActionListener {
        void onEdit(Meal meal);
        void onDelete(Meal meal);
    }

    public SavedMealsAdapter(List<Meal> meals, OnMealActionListener listener) {
        this.meals = meals;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_saved_meal, parent, false);
        return new MealViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        Meal meal = meals.get(position);

        // Bind data
        holder.tvFoodName.setText(meal.getName());
        holder.tvCalories.setText("Calories: " + meal.getCalories());
        holder.tvMealType.setText("Meal Type: " + meal.getType());

        // Format Timestamp to hh:mm a
        String formattedTime = "";
        if (meal.getTime() != null) {
            java.util.Date date = meal.getTime().toDate();
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault());
            formattedTime = sdf.format(date);
        }
        holder.tvTime.setText("Time: " + formattedTime);

        holder.tvNotes.setText("Notes: " + meal.getNotes());

        // Button click actions
        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(meal);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(meal);
        });
    }

    @Override
    public int getItemCount() {
        return meals.size();
    }

    // Update the list dynamically
    public void setMeals(List<Meal> meals) {
        this.meals = meals;
        notifyDataSetChanged();
    }

    // ViewHolder class
    static class MealViewHolder extends RecyclerView.ViewHolder {
        TextView tvFoodName, tvCalories, tvMealType, tvTime, tvNotes;
        Button btnEdit, btnDelete;

        public MealViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFoodName = itemView.findViewById(R.id.tvFoodName);
            tvCalories = itemView.findViewById(R.id.tvCalories);
            tvMealType = itemView.findViewById(R.id.tvMealType);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvNotes = itemView.findViewById(R.id.tvNotes);
            btnEdit = itemView.findViewById(R.id.btnEditMeal);   // Add Button in XML
            btnDelete = itemView.findViewById(R.id.btnDeleteMeal); // Add Button in XML
        }
    }
}
