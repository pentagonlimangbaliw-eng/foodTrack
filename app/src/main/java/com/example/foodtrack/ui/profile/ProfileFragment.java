package com.example.foodtrack.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;
import com.example.foodtrack.R;
import com.example.foodtrack.ui.base.BaseFragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileFragment extends BaseFragment {

    private View cardAccount, cardPersonal, cardOther;
    private Switch switchDarkMode;
    private ImageView ivProfilePic;
    private TextView tvUserEmail;

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private NavController navController;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        View root = inflater.inflate(R.layout.fragment_profile, container, false);

        // Bind views
        cardAccount = root.findViewById(R.id.cardAccount);
        cardPersonal = root.findViewById(R.id.cardPersonal);
        cardOther = root.findViewById(R.id.cardOther);
        switchDarkMode = root.findViewById(R.id.switchDarkMode);
        ivProfilePic = root.findViewById(R.id.ivProfilePic);
        tvUserEmail = root.findViewById(R.id.tvUserEmail);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Load user info
        loadUserInfo();

        // Initialize NavController
        navController = NavHostFragment.findNavController(ProfileFragment.this);

        // Navigation click listeners (proper navigation)
        cardAccount.setOnClickListener(v ->
                navController.navigate(R.id.action_profileFragment_to_accountSettingsFragment));

        cardPersonal.setOnClickListener(v ->
                navController.navigate(R.id.action_profileFragment_to_personalInfoFragment));

        cardOther.setOnClickListener(v ->
                navController.navigate(R.id.action_profileFragment_to_otherSettingsFragment));

        // Dark mode toggle
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (getContext() == null) return;

            AppCompatDelegate.setDefaultNightMode(
                    isChecked ?
                            AppCompatDelegate.MODE_NIGHT_YES :
                            AppCompatDelegate.MODE_NIGHT_NO
            );
        });

        return root;
    }

    private void loadUserInfo() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return;

        // Email
        tvUserEmail.setText(user.getEmail() != null ? user.getEmail() : "No Email");

        // Load profile image from Firestore
        db.collection("users").document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;

                    String url = doc.getString("profileImage");
                    if (url != null && !url.isEmpty()) {
                        Glide.with(this)
                                .load(url)
                                .placeholder(R.drawable.profile_circle_svgrepo_com)
                                .circleCrop()
                                .into(ivProfilePic);
                    }
                })
                .addOnFailureListener(Throwable::printStackTrace);
    }
}
