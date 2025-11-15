package com.example.foodtrack.ui.profile;

public class UserProfile {
    public String age;
    public String weight;
    public String height;
    public String gender;
    public String activity;
    public double caloriesGoal;
    public String profileImageUrl; // URL for profile picture

    // Default constructor required for Firebase
    public UserProfile() {}

    // Constructor with all fields
    public UserProfile(String age, String weight, String height, String gender,
                       String activity, double caloriesGoal, String profileImageUrl) {
        this.age = age;
        this.weight = weight;
        this.height = height;
        this.gender = gender;
        this.activity = activity;
        this.caloriesGoal = caloriesGoal;
        this.profileImageUrl = profileImageUrl;
    }
}
