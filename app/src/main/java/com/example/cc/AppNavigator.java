package com.example.cc;

import android.app.Activity;
import android.content.Intent;

import com.example.cc.data.SupabaseClient;

/**
 * Decides where to send the user after login based on their role
 * (buyer goes to MainPage, farmer goes to farmerHomePage).
 */
public final class AppNavigator {

    private AppNavigator() {
    }

    public static void goHome(Activity from) {
        boolean farmer = SupabaseClient.getInstance(from).getSession().isFarmer();
        Intent intent = new Intent(from, farmer ? farmerHomePage.class : MainPage.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        from.startActivity(intent);
        from.finish();
    }

    public static void goToLogin(Activity from) {
        Intent intent = new Intent(from, loginPage.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        from.startActivity(intent);
        from.finish();
    }

    public static void logOut(Activity from) {
        SupabaseClient.getInstance(from).signOut();
        goToLogin(from);
    }
}
