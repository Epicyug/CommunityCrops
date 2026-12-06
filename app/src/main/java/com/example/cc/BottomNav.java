package com.example.cc;

import android.app.Activity;
import android.content.Intent;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

public final class BottomNav {

    private BottomNav() {
    }

    public static void setup(Activity activity, int currentId) {
        bind(activity, R.id.id_settings, settingsPage.class, currentId);
        bind(activity, R.id.id_cart, shoppingCartPage.class, currentId);
        bind(activity, R.id.id_home, MainPage.class, currentId);
        bind(activity, R.id.id_search, searchPage.class, currentId);
        bind(activity, R.id.id_account, accountPage.class, currentId);
    }

    private static void bind(Activity activity, int viewId, Class<?> target, int currentId) {
        ImageView icon = activity.findViewById(viewId);
        if (icon == null) {
            return;
        }
        if (viewId == currentId) {
            icon.setColorFilter(ContextCompat.getColor(activity, R.color.farm_amber));
            return;
        }
        icon.setOnClickListener(v -> {
            Intent intent = new Intent(activity, target);
            intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            activity.startActivity(intent);
            activity.overridePendingTransition(0, 0);
        });
    }
}
