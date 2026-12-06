package com.example.cc;

import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.example.cc.data.AppSettings;
import com.example.cc.data.SupabaseClient;

public class settingsPage extends AppCompatActivity {

    private LinearLayout sections;

    private final ActivityResultLauncher<String[]> askLocation = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                boolean granted = AppSettings.hasLocationPermission(this);
                AppSettings.setUseLocation(granted);
                if (!granted) {
                    new AlertDialog.Builder(this)
                            .setMessage("Location access was not allowed, so distances are measured from "
                                    + AppSettings.DEFAULT_PLACE + ".")
                            .setPositiveButton("OK", null)
                            .show();
                }
                render();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings_page);
        BottomNav.setup(this, R.id.id_settings);

        LinearLayout list = findViewById(R.id.settingsList);
        sections = new LinearLayout(this);
        sections.setOrientation(LinearLayout.VERTICAL);
        list.addView(sections, 0);

        findViewById(R.id.id_logout).setOnClickListener(v -> AppNavigator.logOut(this));
        ((TextView) findViewById(R.id.settingsVersion)).setText("CommunityCrops " + BuildConfig.VERSION_NAME);
        render();
    }

    private void render() {
        sections.removeAllViews();

        LinearLayout appearance = section("Appearance");
        choiceRow(appearance, "Theme", AppSettings.theme().label,
                AppSettings.Theme.values(), t -> t.label, AppSettings.theme(), AppSettings::setTheme);

        LinearLayout shopping = section("Shopping");
        AppSettings.Currency currency = AppSettings.currency();
        choiceRow(shopping, "Currency", currency == AppSettings.Currency.USD ? currency.label
                        : currency.label + " · approximate, you still pay in US dollars",
                AppSettings.Currency.values(), c -> c.label + " (" + c.name() + ")", currency, AppSettings::setCurrency);
        switchRow(shopping, "Deliver by default",
                AppSettings.deliverByDefault() ? "Farms in your cart start as delivery" : "Farms in your cart start as pickup",
                AppSettings.deliverByDefault(), AppSettings::setDeliverByDefault);

        LinearLayout farms = section("Farms near you");
        Integer[] distances = new Integer[AppSettings.DISTANCE_CHOICES.length];
        for (int i = 0; i < distances.length; i++) {
            distances[i] = AppSettings.DISTANCE_CHOICES[i];
        }
        choiceRow(farms, "Show farms within", AppSettings.distanceLabel(AppSettings.maxDistance()),
                distances, AppSettings::distanceLabel, AppSettings.maxDistance(), AppSettings::setMaxDistance);
        choiceRow(farms, "Distance unit", AppSettings.unit().label,
                AppSettings.Unit.values(), u -> u.label, AppSettings.unit(), AppSettings::setUnit);
        boolean located = AppSettings.useLocation() && AppSettings.hasLocationPermission(this);
        switchRow(farms, "Use my location",
                located ? "Distances are measured from where you are"
                        : "Distances are measured from " + AppSettings.DEFAULT_PLACE,
                located, this::setUseLocation);

        LinearLayout account = section("Account");
        String name = SupabaseClient.getInstance(this).getSession().getFullName();
        View signedIn = row(account, "Signed in as", name == null || name.isEmpty() ? "Buyer" : name);
        signedIn.setClickable(false);
        signedIn.setBackground(null);
    }

    private void setUseLocation(boolean use) {
        if (use && !AppSettings.hasLocationPermission(this)) {
            askLocation.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION});
            return;
        }
        AppSettings.setUseLocation(use);
    }

    private LinearLayout section(String title) {
        TextView header = new TextView(this);
        header.setText(title);
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        header.setTextColor(getColor(R.color.text_primary));
        header.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        header.setPadding(dp(4), sections.getChildCount() == 0 ? 0 : dp(20), 0, dp(8));
        sections.addView(header);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.rounded_card_bg);
        card.setElevation(dp(1));
        card.setClipToOutline(true);
        sections.addView(card);
        return card;
    }

    private View row(LinearLayout card, String title, String value) {
        if (card.getChildCount() > 0) {
            View divider = new View(this);
            divider.setBackgroundColor(getColor(R.color.divider));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, dp(1) / 2));
            params.setMarginStart(dp(16));
            card.addView(divider, params);
        }
        View row = LayoutInflater.from(this).inflate(R.layout.settings_row, card, false);
        ((TextView) row.findViewById(R.id.settingTitle)).setText(title);
        ((TextView) row.findViewById(R.id.settingValue)).setText(value);
        card.addView(row);
        return row;
    }

    private interface Pick<T> {
        void accept(T item);
    }

    private interface Label<T> {
        String of(T item);
    }

    private <T> void choiceRow(LinearLayout card, String title, String value, T[] choices,
                               Label<T> label, T current, Pick<T> onPick) {
        View row = row(card, title, value);
        row.setOnClickListener(v -> {
            String[] names = new String[choices.length];
            int selected = 0;
            for (int i = 0; i < choices.length; i++) {
                names[i] = label.of(choices[i]);
                if (choices[i].equals(current)) {
                    selected = i;
                }
            }
            new AlertDialog.Builder(this)
                    .setTitle(title)
                    .setSingleChoiceItems(names, selected, (dialog, which) -> {
                        dialog.dismiss();
                        onPick.accept(choices[which]);
                        render();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void switchRow(LinearLayout card, String title, String value, boolean checked, Pick<Boolean> onChange) {
        View row = row(card, title, value);
        SwitchCompat toggle = row.findViewById(R.id.settingSwitch);
        toggle.setVisibility(View.VISIBLE);
        toggle.setChecked(checked);
        toggle.setClickable(false);
        row.setOnClickListener(v -> {
            onChange.accept(!toggle.isChecked());
            render();
        });
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        BottomNav.onNewIntent(this, intent);
    }
}
