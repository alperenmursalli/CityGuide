package com.example.cityguide;

import android.app.Application;
import android.content.Context;

import com.example.cityguide.data.MockRepository;

// app class, loads saved data when the app starts
public class CityGuideApp extends Application {

    private static Context appContext;

    @Override
    public void onCreate() {
        super.onCreate();
        appContext = getApplicationContext();
        // load places and users from storage
        MockRepository.load(appContext);
    }

    public static Context getAppContext() {
        return appContext;
    }
}
