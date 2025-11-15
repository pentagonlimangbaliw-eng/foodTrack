package com.example.foodtrack;

import android.app.Application;
import com.cloudinary.android.MediaManager;
import java.util.HashMap;
import java.util.Map;

public class MyApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        Map<String, String> config = new HashMap<>();
        config.put("cloud_name", "dgh5kadjq");
        config.put("api_key", "551624325467498");
        config.put("api_secret", "pemncSGA3gRwKZAbedmjB-h6OeU");

        MediaManager.init(this, config);
    }
}
