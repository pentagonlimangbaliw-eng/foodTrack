package com.example.foodtrack.ui.notifications;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.IgnoreExtraProperties;

@IgnoreExtraProperties
public class Meal {

    public String mealID;
    public String name;
    public int calories;
    public String type;
    public Timestamp time; // changed from String to Timestamp
    public String notes;
    public String userID;

    public Meal() {} // Default constructor required by Firestore

    // Constructor without mealID (for new meals)
    public Meal(String name, int calories, String type, Timestamp time, String notes, String userID) {
        this.name = name;
        this.calories = calories;
        this.type = type;
        this.time = time;
        this.notes = notes;
        this.userID = userID;
    }

    // Constructor with mealID (for existing meals)
    public Meal(String mealID, String name, int calories, String type, Timestamp time, String notes, String userID) {
        this.mealID = mealID;
        this.name = name;
        this.calories = calories;
        this.type = type;
        this.time = time;
        this.notes = notes;
        this.userID = userID;
    }

    // Getters and setters
    public String getMealID() { return mealID; }
    public void setMealID(String mealID) { this.mealID = mealID; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCalories() { return calories; }
    public void setCalories(int calories) { this.calories = calories; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Timestamp getTime() { return time; }
    public void setTime(Timestamp time) { this.time = time; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getUserID() { return userID; }
    public void setUserID(String userID) { this.userID = userID; }
}
