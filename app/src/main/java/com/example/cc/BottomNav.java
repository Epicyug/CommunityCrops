package com.example.cc;

import android.app.Activity;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

/**
 * Bottom nav bar for the buyer screens: settings, cart, home, search, account.
 * Also colors the icon of the tab that is selected.
 */
public final class BottomNav {

    public interface Listener {
        void onTab(int tab);
    }

    private static final int[] ICONS = {
            R.id.id_settings, R.id.id_cart, R.id.id_home, R.id.id_search, R.id.id_account
    };

    private BottomNav() {
    }

    public static void setup(Activity activity, Listener listener) {
        for (int i = 0; i < ICONS.length; i++) {
            int tab = i;
            ImageView icon = activity.findViewById(ICONS[i]);
            if (icon != null) {
                icon.setOnClickListener(v -> listener.onTab(tab));
            }
        }
    }

    public static void highlight(Activity activity, int selected) {
        for (int i = 0; i < ICONS.length; i++) {
            ImageView icon = activity.findViewById(ICONS[i]);
            if (icon == null) {
                continue;
            }
            if (i == selected) {
                icon.setColorFilter(ContextCompat.getColor(activity, R.color.farm_amber));
            } else {
                icon.clearColorFilter();
            }
        }
    }
}
