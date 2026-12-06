package com.example.cc;

import android.app.Activity;
import android.content.Intent;
import android.widget.ImageView;

import androidx.activity.ComponentActivity;
import androidx.activity.OnBackPressedCallback;
import androidx.core.content.ContextCompat;

public final class BottomNav {

    /** Tab icons in the order they appear in the bar, left to right. */
    private static final int[] TABS = {
            R.id.id_settings, R.id.id_cart, R.id.id_home, R.id.id_search, R.id.id_account
    };
    private static final Class<?>[] PAGES = {
            settingsPage.class, shoppingCartPage.class, MainPage.class, searchPage.class, accountPage.class
    };
    private static final int HOME = 2;
    private static final String EXTRA_TOWARDS_RIGHT = "bottom_nav_towards_right";

    private BottomNav() {
    }

    /**
     * Wires up the bar. currentId is the tab of this page, or 0 for a page reached from home
     * (such as a farm page), which counts as sitting at the home position.
     */
    public static void setup(Activity activity, int currentId) {
        int current = indexOf(currentId);
        for (int i = 0; i < TABS.length; i++) {
            bind(activity, i, current, TABS[i] == currentId);
        }
        if (currentId != 0 && activity instanceof ComponentActivity) {
            handleBack((ComponentActivity) activity, current);
        }
    }

    private static void bind(Activity activity, int target, int current, boolean selected) {
        ImageView icon = activity.findViewById(TABS[target]);
        if (icon == null) {
            return;
        }
        if (selected) {
            icon.setColorFilter(ContextCompat.getColor(activity, R.color.farm_amber));
            return;
        }
        icon.setOnClickListener(v -> open(activity, target, current));
    }

    /** Back on a tab goes to home (home itself leaves the app), sliding the same way as the bar. */
    private static void handleBack(ComponentActivity activity, int current) {
        activity.getOnBackPressedDispatcher().addCallback(activity, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (current == HOME) {
                    activity.moveTaskToBack(true);
                } else {
                    open(activity, HOME, current);
                }
            }
        });
    }

    private static void open(Activity activity, int target, int current) {
        Intent intent = new Intent(activity, PAGES[target]);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        intent.putExtra(EXTRA_TOWARDS_RIGHT, target > current);
        activity.startActivity(intent);
        slide(activity, target > current);
    }

    /**
     * Android skips the animation passed with startActivity when an already open page is brought
     * back to the front, so a tab page calls this from onNewIntent to apply the slide itself.
     */
    public static void onNewIntent(Activity activity, Intent intent) {
        if (intent.hasExtra(EXTRA_TOWARDS_RIGHT)) {
            slide(activity, intent.getBooleanExtra(EXTRA_TOWARDS_RIGHT, true));
        }
    }

    /**
     * towardsRight: the new page is to the right of the old one in the bar, so both pages
     * move left (the new one comes in from the right edge). Otherwise both move right.
     */
    public static void slide(Activity activity, boolean towardsRight) {
        if (towardsRight) {
            activity.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        } else {
            activity.overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        }
    }

    private static int indexOf(int tabId) {
        for (int i = 0; i < TABS.length; i++) {
            if (TABS[i] == tabId) {
                return i;
            }
        }
        return HOME;
    }
}
