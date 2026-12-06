package com.example.cc;

import android.app.Application;

import com.example.cc.data.AppSettings;

public class CommunityCropsApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        AppSettings.init(this);
    }
}
