package com.example.foodtrack.ui.profile;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.example.foodtrack.R;
import com.example.foodtrack.ui.base.BaseFragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class PersonalInfoFragment extends BaseFragment {

    private static final int PICK_IMAGE_REQUEST = 101;

    private ImageView ivProfilePic;
    private RadioGroup rgGender;
    private EditText etAge, etWeight, etHeight;
    private Spinner spinnerActivity;
    private Button btnSave;
    private TextView tvResult;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private Uri selectedImageUri;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_personal_info, container, false);

        ivProfilePic = root.findViewById(R.id.ivProfilePic);
        rgGender = root.findViewById(R.id.rgGender);
        etAge = root.findViewById(R.id.etAge);
        etWeight = root.findViewById(R.id.etWeight);
        etHeight = root.findViewById(R.id.etHeight);
        spinnerActivity = root.findViewById(R.id.spinnerActivity);
        btnSave = root.findViewById(R.id.btnCalculate);
        tvResult = root.findViewById(R.id.tvResult);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        setupActivitySpinner();
        loadUserInfo();

        ivProfilePic.setOnClickListener(v -> pickImageFromGallery());
        btnSave.setOnClickListener(v -> saveUserInfo());

        return root;
    }

    private void setupActivitySpinner() {
        String[] activities = {
                "Sedentary (little or no exercise)",
                "Lightly active (1–3 days/week)",
                "Moderately active (3–5 days/week)",
                "Very active (6–7 days/week)"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item, activities);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerActivity.setAdapter(adapter);
    }

    private void pickImageFromGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Profile Image"), PICK_IMAGE_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            ivProfilePic.setImageURI(selectedImageUri);
        }
    }

    private void loadUserInfo() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        db.collection("users").document(user.getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists()) return;

                    String profileImageUrl = documentSnapshot.getString("profileImage");
                    if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                        Glide.with(this)
                                .load(profileImageUrl)
                                .placeholder(R.drawable.profile_circle_svgrepo_com)
                                .circleCrop()
                                .into(ivProfilePic);
                    }

                    String gender = documentSnapshot.getString("gender");
                    Long age = documentSnapshot.getLong("age");
                    Long weight = documentSnapshot.getLong("weight");
                    Long height = documentSnapshot.getLong("height");
                    String activity = documentSnapshot.getString("activityLevel");

                    if (gender != null) {
                        if (gender.equalsIgnoreCase("Male")) rgGender.check(R.id.rbMale);
                        else rgGender.check(R.id.rbFemale);
                    }

                    if (age != null) etAge.setText(String.valueOf(age));
                    if (weight != null) etWeight.setText(String.valueOf(weight));
                    if (height != null) etHeight.setText(String.valueOf(height));

                    if (activity != null) {
                        for (int i = 0; i < spinnerActivity.getCount(); i++) {
                            if (spinnerActivity.getItemAtPosition(i).toString().equals(activity)) {
                                spinnerActivity.setSelection(i);
                                break;
                            }
                        }
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to load user info", Toast.LENGTH_SHORT).show());
    }

    private void saveUserInfo() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            Toast.makeText(getContext(), "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedGenderId = rgGender.getCheckedRadioButtonId();
        if (selectedGenderId == -1) {
            tvResult.setText("Please select gender.");
            return;
        }

        String gender = ((RadioButton) rgGender.findViewById(selectedGenderId)).getText().toString();
        String ageStr = etAge.getText().toString().trim();
        String weightStr = etWeight.getText().toString().trim();
        String heightStr = etHeight.getText().toString().trim();
        String activity = spinnerActivity.getSelectedItem().toString();

        if (ageStr.isEmpty() || weightStr.isEmpty() || heightStr.isEmpty()) {
            tvResult.setText("Please fill all fields.");
            return;
        }

        double dailyCalories = calculateDailyCalories(ageStr, weightStr, heightStr, gender, spinnerActivity.getSelectedItemPosition());
        tvResult.setText(String.format("Your estimated daily calorie need is: %.2f calories", dailyCalories));

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("gender", gender);
        userInfo.put("age", Integer.parseInt(ageStr));
        userInfo.put("weight", Double.parseDouble(weightStr));
        userInfo.put("height", Double.parseDouble(heightStr));
        userInfo.put("activityLevel", activity);
        userInfo.put("caloriesGoal", dailyCalories);

        if (selectedImageUri != null) {
            // Upload image to Cloudinary
            MediaManager.get().upload(selectedImageUri)
                    .option("folder", "profile_images")
                    .callback(new UploadCallback() {
                        @Override
                        public void onStart(String requestId) {}

                        @Override
                        public void onProgress(String requestId, long bytes, long totalBytes) {}

                        @Override
                        public void onSuccess(String requestId, Map resultData) {
                            String url = resultData.get("secure_url").toString();
                            userInfo.put("profileImage", url);
                            updateFirestore(user.getUid(), userInfo);
                        }

                        @Override
                        public void onError(String requestId, ErrorInfo error) {
                            Toast.makeText(getContext(), "Image upload failed: " + error.getDescription(), Toast.LENGTH_SHORT).show();
                        }

                        @Override
                        public void onReschedule(String requestId, ErrorInfo error) {}
                    })
                    .dispatch();
        } else {
            updateFirestore(user.getUid(), userInfo);
        }
    }

    private void updateFirestore(String uid, Map<String, Object> userInfo) {
        db.collection("users").document(uid)
                .set(userInfo, SetOptions.merge())
                .addOnSuccessListener(aVoid -> Toast.makeText(getContext(), "User info updated!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(getContext(), "Failed to update info: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private double calculateDailyCalories(String ageStr, String weightStr, String heightStr, String genderStr, int activityPosition) {
        int age = Integer.parseInt(ageStr);
        double weight = Double.parseDouble(weightStr);
        double height = Double.parseDouble(heightStr);
        char gender = genderStr.charAt(0);

        double activityMultiplier;
        switch (activityPosition + 1) {
            case 1: activityMultiplier = 1.2; break;
            case 2: activityMultiplier = 1.375; break;
            case 3: activityMultiplier = 1.55; break;
            case 4: activityMultiplier = 1.725; break;
            default: activityMultiplier = 1.2; break;
        }

        double bmr = (gender == 'M')
                ? 88.36 + (13.4 * weight) + (4.8 * height) - (5.7 * age)
                : 447.6 + (9.2 * weight) + (3.1 * height) - (4.3 * age);

        return bmr * activityMultiplier;
    }
}
