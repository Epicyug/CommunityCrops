package com.example.cc;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cc.data.SupabaseClient;

/**
 * Splash screen. Sends the user to login, or straight to their home screen
 * if they are already logged in.
 */
public class loadingScreen extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.loading_screen);

        new Handler(Looper.getMainLooper()).postDelayed(this::route, 1500);
    }

    private void route() {
        SupabaseClient client = SupabaseClient.getInstance(this);
        if (!client.getSession().isLoggedIn()) {
            AppNavigator.goToLogin(this);
            return;
        }
        client.loadProfile(new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                AppNavigator.goHome(loadingScreen.this);
            }

            @Override
            public void onError(String message) {
                client.getSession().clear();
                AppNavigator.goToLogin(loadingScreen.this);
            }
        });
    }
}
