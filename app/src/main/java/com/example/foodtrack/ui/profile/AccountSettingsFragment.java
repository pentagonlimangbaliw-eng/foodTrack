package com.example.foodtrack.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.foodtrack.R;
import com.example.foodtrack.ui.base.BaseFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class AccountSettingsFragment extends BaseFragment {

    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnSave;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_account_settings, container, false);

        etEmail = root.findViewById(R.id.etEmail);
        etPassword = root.findViewById(R.id.etPassword);
        btnSave = root.findViewById(R.id.btnSave);

        // Save button click
        btnSave.setOnClickListener(v -> {
            String password = etPassword.getText().toString().trim();

            if (password.isEmpty()) {
                Toast.makeText(getContext(), "Password cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // TODO: Implement Firebase password update logic
            Toast.makeText(getContext(), "Changes saved", Toast.LENGTH_SHORT).show();
        });

        return root;
    }
}
