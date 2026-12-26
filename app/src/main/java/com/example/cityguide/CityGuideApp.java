package com.example.cityguide;

import android.app.Application;
import android.content.Context;

import com.example.cityguide.data.MockRepository;

// runs once when the app starts, before any screen opens
public class CityGuideApp extends Application {

    private static Context appContext;

    @Override
    public void onCreate() {
        super.onCreate();
        appContext = getApplicationContext();
        // load the saved users and places from shared preferences
        MockRepository.load(appContext);
    }

    public static Context getAppContext() {
        return appContext;
    }
}
