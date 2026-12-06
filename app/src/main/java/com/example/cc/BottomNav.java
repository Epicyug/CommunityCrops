package com.example.cc;

import android.app.Activity;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

/** The bottom nav bar: settings, cart, home, search, account, left to right. */
public final class BottomNav {

    public interface Listener {
        void onTab(int tab);
    }

    /** Icon ids in bar order; the index is the tab number used by MainPage. */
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

    /** Colors the selected tab's icon; pass -1 to select none. */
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
