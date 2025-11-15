package com.example.foodtrack.ui.base;

import android.os.Bundle;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

public abstract class BaseFragment extends Fragment {

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        requireActivity().getOnBackPressedDispatcher().addCallback(
                this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {

                        NavController navController =
                                NavHostFragment.findNavController(BaseFragment.this);

                        // Try to navigate back using Navigation Component
                        boolean didPop = navController.popBackStack();

                        if (!didPop) {
                            // No more fragments in nav graph → close the app
                            requireActivity().finish();
                        }
                    }
                }
        );
    }
}
