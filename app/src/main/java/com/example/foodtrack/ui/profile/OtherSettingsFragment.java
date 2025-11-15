package com.example.foodtrack.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.foodtrack.R;
import com.example.foodtrack.ui.base.BaseFragment;

public class OtherSettingsFragment extends BaseFragment {

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        // Inflate a simple layout for other settings
        return inflater.inflate(R.layout.fragment_other_settings, container, false);
    }
}
