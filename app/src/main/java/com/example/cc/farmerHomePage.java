package com.example.cc;

import android.content.Intent;
import android.location.Address;
import android.location.Geocoder;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cc.data.Json;
import com.example.cc.data.Models;
import com.example.cc.data.SessionManager;
import com.example.cc.data.ShopActions;
import com.example.cc.data.SupabaseClient;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Farmer home screen. Lists the farmer's farms and lets them add a new one.
 * The address is turned into map coordinates with Android's Geocoder.
 */
public class farmerHomePage extends AppCompatActivity {

    private TextView status;
    private ListView farmList;
    private List<Models.Farm> farms = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.farmer_home_page);

        SessionManager session = client().getSession();
        ((TextView) findViewById(R.id.farmerWelcome)).setText("Welcome, " + session.getFullName());
        status = findViewById(R.id.farmerStatus);
        farmList = findViewById(R.id.farmerFarmList);

        findViewById(R.id.farmerLogout).setOnClickListener(v -> AppNavigator.logOut(this));
        findViewById(R.id.farmerOrders).setOnClickListener(v -> startActivity(new Intent(this, farmerOrdersPage.class)));
        findViewById(R.id.farmerAddFarm).setOnClickListener(v -> showAddFarm());
        farmList.setOnItemClickListener((parent, view, position, id) ->
                farmerFarmPage.open(this, farms.get(position).farm_id, farms.get(position).farm_name));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFarms();
    }

    private SupabaseClient client() {
        return SupabaseClient.getInstance(this);
    }

    private void loadFarms() {
        String query = "farms?select=*,produce_listings(count)&owner_id=eq." + client().getSession().getUserId()
                + "&order=farm_name";
        client().get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                farms = Json.list(body, Models.Farm.class);
                List<String> lines = new ArrayList<>();
                for (Models.Farm farm : farms) {
                    lines.add(farm.farm_name + "\n" + farm.city + " · " + farm.listingCount() + " listings · tap to manage");
                }
                status.setText(lines.isEmpty() ? "You haven't added a farm yet. Tap \"Add a farm\" to start." : "");
                farmList.setAdapter(new ArrayAdapter<>(farmerHomePage.this,
                        R.layout.main_page_adapter, R.id.id_adapter_left, lines));
            }

            @Override
            public void onError(String message) {
                status.setText(message);
            }
        });
    }

    private void showAddFarm() {
        View form = LayoutInflater.from(this).inflate(R.layout.dialog_farm, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Add a farm")
                .setView(form)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> saveFarm(form, dialog)));
        dialog.show();
    }

    private void saveFarm(View form, AlertDialog dialog) {
        EditText name = form.findViewById(R.id.farmFormName);
        EditText street = form.findViewById(R.id.farmFormStreet);
        EditText city = form.findViewById(R.id.farmFormCity);
        EditText state = form.findViewById(R.id.farmFormState);
        EditText zip = form.findViewById(R.id.farmFormZip);
        String description = ((EditText) form.findViewById(R.id.farmFormDescription)).getText().toString().trim();

        if (text(name).isEmpty()) {
            name.setError("Required");
            return;
        }
        if (text(street).isEmpty()) {
            street.setError("Required");
            return;
        }
        if (text(city).isEmpty()) {
            city.setError("Required");
            return;
        }
        if (text(state).length() != 2) {
            state.setError("2 letters");
            return;
        }
        if (!text(zip).matches("\\d{5}")) {
            zip.setError("5 digits");
            return;
        }

        String fullAddress = text(street) + ", " + text(city) + ", " + text(state).toUpperCase(Locale.US) + " " + text(zip);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
        new Thread(() -> {
            Address location = geocode(fullAddress);
            runOnUiThread(() -> {
                if (location == null) {
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                    street.setError("Couldn't find this address on the map");
                    return;
                }
                JsonObject farm = new JsonObject();
                farm.addProperty("owner_id", client().getSession().getUserId());
                farm.addProperty("farm_name", text(name));
                farm.addProperty("description", description.isEmpty() ? null : description);
                farm.addProperty("street", text(street));
                farm.addProperty("city", text(city));
                farm.addProperty("state", text(state).toUpperCase(Locale.US));
                farm.addProperty("zip", text(zip));
                farm.addProperty("latitude", Math.round(location.getLatitude() * 1e6) / 1e6);
                farm.addProperty("longitude", Math.round(location.getLongitude() * 1e6) / 1e6);
                client().insert("farms", farm, new SupabaseClient.ApiCallback() {
                    @Override
                    public void onSuccess(String body) {
                        dialog.dismiss();
                        ShopActions.toast(farmerHomePage.this, text(name) + " added.");
                        loadFarms();
                    }

                    @Override
                    public void onError(String message) {
                        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                        ShopActions.toast(farmerHomePage.this, message.contains("farm_name")
                                ? "A farm with that name already exists." : message);
                    }
                });
            });
        }).start();
    }

    @SuppressWarnings("deprecation")
    private Address geocode(String address) {
        if (!Geocoder.isPresent()) {
            return null;
        }
        try {
            List<Address> results = new Geocoder(this, Locale.US).getFromLocationName(address, 1);
            return results == null || results.isEmpty() ? null : results.get(0);
        } catch (IOException e) {
            return null;
        }
    }

    private static String text(EditText field) {
        return field.getText().toString().trim();
    }
}
