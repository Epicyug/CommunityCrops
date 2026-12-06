package com.example.cc.data;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;

import java.util.Locale;

/** Preferences from the settings page, kept on this device. */
public final class AppSettings {

    public enum Theme {
        SYSTEM("Match system", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM),
        LIGHT("Light", AppCompatDelegate.MODE_NIGHT_NO),
        DARK("Dark", AppCompatDelegate.MODE_NIGHT_YES);

        public final String label;
        final int nightMode;

        Theme(String label, int nightMode) {
            this.label = label;
            this.nightMode = nightMode;
        }
    }

    /** Prices are stored and charged in US dollars; other currencies are shown at a fixed approximate rate. */
    public enum Currency {
        USD("US dollar", "$", 1.0),
        CAD("Canadian dollar", "CA$", 1.38),
        EUR("Euro", "€", 0.92),
        GBP("British pound", "£", 0.79),
        MXN("Mexican peso", "MX$", 18.0),
        INR("Indian rupee", "₹", 84.0);

        public final String label;
        final String symbol;
        final double perDollar;

        Currency(String label, String symbol, double perDollar) {
            this.label = label;
            this.symbol = symbol;
            this.perDollar = perDollar;
        }
    }

    public enum Unit {
        MILES("Miles", "mi", 1.609344),
        KILOMETERS("Kilometers", "km", 1.0);

        public final String label;
        public final String shortLabel;
        final double km;

        Unit(String label, String shortLabel, double km) {
            this.label = label;
            this.shortLabel = shortLabel;
            this.km = km;
        }
    }

    /** Choices for the farm distance limit, in the chosen unit; 0 means no limit. */
    public static final int[] DISTANCE_CHOICES = {5, 10, 25, 50, 100, 0};

    /** Distances are measured from here when the device location is off or unknown. */
    public static final double DEFAULT_LAT = 40.4237;
    public static final double DEFAULT_LON = -86.9212;
    public static final String DEFAULT_PLACE = "Lafayette, IN";

    private static final String PREFS = "community_crops_settings";
    private static final String KEY_THEME = "theme";
    private static final String KEY_CURRENCY = "currency";
    private static final String KEY_UNIT = "distance_unit";
    private static final String KEY_MAX_DISTANCE = "max_distance";
    private static final String KEY_USE_LOCATION = "use_location";
    private static final String KEY_DELIVERY = "deliver_by_default";

    private static SharedPreferences prefs;

    private AppSettings() {
    }

    public static void init(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        AppCompatDelegate.setDefaultNightMode(theme().nightMode);
    }

    public static Theme theme() {
        return read(Theme.class, KEY_THEME, Theme.SYSTEM);
    }

    public static void setTheme(Theme theme) {
        prefs.edit().putString(KEY_THEME, theme.name()).apply();
        AppCompatDelegate.setDefaultNightMode(theme.nightMode);
    }

    public static Currency currency() {
        return read(Currency.class, KEY_CURRENCY, Currency.USD);
    }

    public static void setCurrency(Currency currency) {
        prefs.edit().putString(KEY_CURRENCY, currency.name()).apply();
    }

    public static Unit unit() {
        return read(Unit.class, KEY_UNIT, Unit.MILES);
    }

    public static void setUnit(Unit unit) {
        prefs.edit().putString(KEY_UNIT, unit.name()).apply();
    }

    /** The farm distance limit in the chosen unit, or 0 for no limit. */
    public static int maxDistance() {
        return prefs == null ? 0 : prefs.getInt(KEY_MAX_DISTANCE, 0);
    }

    public static void setMaxDistance(int distance) {
        prefs.edit().putInt(KEY_MAX_DISTANCE, distance).apply();
    }

    public static boolean useLocation() {
        return prefs != null && prefs.getBoolean(KEY_USE_LOCATION, false);
    }

    public static void setUseLocation(boolean use) {
        prefs.edit().putBoolean(KEY_USE_LOCATION, use).apply();
    }

    public static boolean deliverByDefault() {
        return prefs != null && prefs.getBoolean(KEY_DELIVERY, false);
    }

    public static void setDeliverByDefault(boolean delivery) {
        prefs.edit().putBoolean(KEY_DELIVERY, delivery).apply();
    }

    public static String money(double dollars) {
        Currency currency = currency();
        return String.format(Locale.US, "%s%.2f", currency.symbol, dollars * currency.perDollar);
    }

    public static String distanceLabel(int distance) {
        return distance == 0 ? "Any distance" : distance + " " + unit().shortLabel;
    }

    public static boolean hasLocationPermission(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** The device's last known position, or null when location is off, not allowed or unknown. */
    @SuppressLint("MissingPermission")
    public static Location deviceLocation(Context context) {
        if (!useLocation() || !hasLocationPermission(context)) {
            return null;
        }
        LocationManager manager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        if (manager == null) {
            return null;
        }
        Location best = null;
        for (String provider : manager.getProviders(true)) {
            Location found = manager.getLastKnownLocation(provider);
            if (found != null && (best == null || found.getTime() > best.getTime())) {
                best = found;
            }
        }
        return best;
    }

    /** True when a farm at this position is inside the distance limit, measured from the reference point. */
    public static boolean withinLimit(Context context, double lat, double lon) {
        int limit = maxDistance();
        if (limit == 0) {
            return true;
        }
        Location here = deviceLocation(context);
        float[] meters = new float[1];
        Location.distanceBetween(here != null ? here.getLatitude() : DEFAULT_LAT,
                here != null ? here.getLongitude() : DEFAULT_LON, lat, lon, meters);
        return meters[0] / 1000.0 <= limit * unit().km;
    }

    private static <E extends Enum<E>> E read(Class<E> type, String key, E fallback) {
        if (prefs == null) {
            return fallback;
        }
        try {
            return Enum.valueOf(type, prefs.getString(key, fallback.name()));
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }
}
