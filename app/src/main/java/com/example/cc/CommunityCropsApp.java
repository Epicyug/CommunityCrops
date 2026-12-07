package com.example.cc;

import android.app.Application;

import com.example.cc.data.AppSettings;

/**
 * Application class. Applies the saved theme (light, dark or system) when the app starts.
 */
public class CommunityCropsApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        AppSettings.init(this);
    }
}
