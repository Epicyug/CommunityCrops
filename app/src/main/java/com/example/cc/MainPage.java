package com.example.cc;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

/**
 * The buyer's main screen: one bottom nav bar that stays still, with the tab pages swapped above
 * it. Moving to a tab on the right slides the pages left; moving to one on the left slides them
 * right.
 */
public class MainPage extends AppCompatActivity {

    public static final int SETTINGS = 0;
    public static final int CART = 1;
    public static final int HOME = 2;
    public static final int SEARCH = 3;
    public static final int ACCOUNT = 4;

    private static final int[] TITLES = {
            R.string.title_activity_settings, R.string.title_activity_shopping_cart,
            R.string.title_activity_main, R.string.title_activity_search, R.string.title_activity_account
    };
    private static final String EXTRA_TAB = "tab";
    private static final String STATE_TAB = "current_tab";

    private int current = HOME;

    /** Shows a tab: directly when already in MainPage, otherwise by returning to it. */
    public static void openTab(Activity from, int tab) {
        if (from instanceof MainPage) {
            ((MainPage) from).showTab(tab);
            return;
        }
        Intent intent = new Intent(from, MainPage.class);
        intent.putExtra(EXTRA_TAB, tab);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        from.startActivity(intent);
        from.finish();
        // The page on top fades away; the nav bar underneath is in the same place, so it stays still.
        from.overridePendingTransition(0, android.R.anim.fade_out);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_tabs);

        if (savedInstanceState != null) {
            current = savedInstanceState.getInt(STATE_TAB, HOME);
        } else {
            current = getIntent().getIntExtra(EXTRA_TAB, HOME);
            getSupportFragmentManager().beginTransaction()
                    .add(R.id.tabContainer, create(current), tag(current))
                    .commit();
        }
        BottomNav.setup(this, this::showTab);
        showSelected();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (current == HOME) {
                    moveTaskToBack(true);
                } else {
                    showTab(HOME);
                }
            }
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent.hasExtra(EXTRA_TAB)) {
            switchTo(intent.getIntExtra(EXTRA_TAB, HOME), false);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_TAB, current);
    }

    public void showTab(int tab) {
        switchTo(tab, true);
    }

    private void switchTo(int tab, boolean animate) {
        FragmentManager fragments = getSupportFragmentManager();
        if (fragments.isStateSaved()) {
            return;
        }
        Fragment from = fragments.findFragmentByTag(tag(current));
        Fragment to = fragments.findFragmentByTag(tag(tab));
        if (tab == current) {
            if (to instanceof TabFragment) {
                ((TabFragment) to).refresh();
            }
            return;
        }

        FragmentTransaction transaction = fragments.beginTransaction().setReorderingAllowed(true);
        if (animate) {
            boolean towardsRight = tab > current;
            transaction.setCustomAnimations(
                    towardsRight ? R.anim.slide_in_right : R.anim.slide_in_left,
                    towardsRight ? R.anim.slide_out_left : R.anim.slide_out_right);
        }
        if (to == null) {
            transaction.add(R.id.tabContainer, create(tab), tag(tab));
        } else {
            transaction.show(to);
        }
        if (from != null) {
            transaction.hide(from);
        }
        transaction.commit();

        current = tab;
        showSelected();
    }

    private void showSelected() {
        BottomNav.highlight(this, current);
        setTitle(TITLES[current]);
    }

    private static String tag(int tab) {
        return "tab_" + tab;
    }

    private static Fragment create(int tab) {
        switch (tab) {
            case SETTINGS:
                return new SettingsTab();
            case CART:
                return new CartTab();
            case SEARCH:
                return new SearchTab();
            case ACCOUNT:
                return new AccountTab();
            default:
                return new HomeTab();
        }
    }
}
