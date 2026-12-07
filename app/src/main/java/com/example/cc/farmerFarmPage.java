package com.example.cc;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cc.data.Json;
import com.example.cc.data.Models;
import com.example.cc.data.ShopActions;
import com.example.cc.data.SupabaseClient;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Farmer screen for one farm. Lists its produce and lets the farmer
 * add or edit produce and change prices and stock.
 */
public class farmerFarmPage extends AppCompatActivity {

    private static final String EXTRA_FARM_ID = "farm_id";
    private static final String EXTRA_FARM_NAME = "farm_name";
    private static final List<String> CATEGORIES = Arrays.asList("VEGETABLE", "FRUIT", "DAIRY", "EGGS", "HONEY", "OTHER");
    private static final List<String> UNITS = Arrays.asList("LB", "EACH", "DOZEN", "PINT", "BUNCH", "GALLON", "JAR");

    private long farmId;
    private TextView status;
    private ListView listView;
    private List<Models.Listing> listings = new ArrayList<>();

    public static void open(Activity from, long farmId, String farmName) {
        Intent intent = new Intent(from, farmerFarmPage.class);
        intent.putExtra(EXTRA_FARM_ID, farmId);
        intent.putExtra(EXTRA_FARM_NAME, farmName);
        from.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.farmer_farm_page);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        farmId = getIntent().getLongExtra(EXTRA_FARM_ID, -1);
        String farmName = getIntent().getStringExtra(EXTRA_FARM_NAME);
        setTitle(farmName);
        ((TextView) findViewById(R.id.manageTitle)).setText(farmName);
        status = findViewById(R.id.manageStatus);
        listView = findViewById(R.id.manageListings);

        findViewById(R.id.manageAdd).setOnClickListener(v -> showForm(null));
        listView.setOnItemClickListener((parent, view, position, id) -> showForm(listings.get(position)));
        loadListings();
    }

    private SupabaseClient client() {
        return SupabaseClient.getInstance(this);
    }

    private void loadListings() {
        String query = "produce_listings?select=*&farm_id=eq." + farmId + "&order=is_active.desc,product_name";
        client().get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                listings = Json.list(body, Models.Listing.class);
                List<String> lines = new ArrayList<>();
                for (Models.Listing listing : listings) {
                    String state = !listing.is_active ? "Hidden from buyers" : listing.stockLabel();
                    lines.add(listing.product_name + "\n" + listing.priceLabel() + " · " + state);
                }
                status.setText(lines.isEmpty() ? "No produce yet. Tap \"Add produce\"." : "Tap a product to change its price or stock.");
                listView.setAdapter(new ArrayAdapter<>(farmerFarmPage.this,
                        R.layout.main_page_adapter, R.id.id_adapter_left, lines));
            }

            @Override
            public void onError(String message) {
                status.setText(message);
            }
        });
    }

    private void showForm(Models.Listing existing) {
        View form = LayoutInflater.from(this).inflate(R.layout.dialog_listing, null);
        EditText name = form.findViewById(R.id.listingFormName);
        Spinner category = form.findViewById(R.id.listingFormCategory);
        Spinner unit = form.findViewById(R.id.listingFormUnit);
        EditText price = form.findViewById(R.id.listingFormPrice);
        EditText quantity = form.findViewById(R.id.listingFormQuantity);
        CheckBox active = form.findViewById(R.id.listingFormActive);

        category.setAdapter(spinnerAdapter(CATEGORIES));
        unit.setAdapter(spinnerAdapter(UNITS));
        if (existing != null) {
            name.setText(existing.product_name);
            category.setSelection(Math.max(0, CATEGORIES.indexOf(existing.category)));
            unit.setSelection(Math.max(0, UNITS.indexOf(existing.unit)));
            price.setText(String.format(Locale.US, "%.2f", existing.price));
            quantity.setText(String.valueOf(existing.quantity_available));
            active.setChecked(existing.is_active);
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add produce" : "Edit " + existing.product_name)
                .setView(form)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nameText = name.getText().toString().trim();
            double priceValue;
            int quantityValue;
            try {
                priceValue = Double.parseDouble(price.getText().toString().trim());
            } catch (NumberFormatException e) {
                priceValue = 0;
            }
            try {
                quantityValue = Integer.parseInt(quantity.getText().toString().trim());
            } catch (NumberFormatException e) {
                quantityValue = -1;
            }
            if (nameText.isEmpty()) {
                name.setError("Required");
                return;
            }
            if (priceValue <= 0) {
                price.setError("Enter a price above $0");
                return;
            }
            if (quantityValue < 0) {
                quantity.setError("Enter 0 or more");
                return;
            }

            JsonObject row = new JsonObject();
            row.addProperty("product_name", nameText);
            row.addProperty("category", CATEGORIES.get(category.getSelectedItemPosition()));
            row.addProperty("unit", UNITS.get(unit.getSelectedItemPosition()));
            row.addProperty("price", Math.round(priceValue * 100) / 100.0);
            row.addProperty("quantity_available", quantityValue);
            row.addProperty("is_active", active.isChecked());
            save(existing, row, dialog);
        }));
        dialog.show();
    }

    private void save(Models.Listing existing, JsonObject row, AlertDialog dialog) {
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
        SupabaseClient.ApiCallback done = new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                dialog.dismiss();
                boolean restocked = existing != null && existing.quantity_available == 0
                        && row.get("quantity_available").getAsInt() > 0;
                ShopActions.toast(farmerFarmPage.this, restocked
                        ? "Restocked. Any buyers waiting on auto-buy were ordered for automatically."
                        : "Saved.");
                loadListings();
            }

            @Override
            public void onError(String message) {
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                ShopActions.toast(farmerFarmPage.this, message.contains("duplicate")
                        ? "You already sell a product with that name." : message);
            }
        };
        if (existing == null) {
            row.addProperty("farm_id", farmId);
            client().insert("produce_listings", row, done);
        } else {
            client().update("produce_listings?listing_id=eq." + existing.listing_id, row, done);
        }
    }

    private ArrayAdapter<String> spinnerAdapter(List<String> values) {
        List<String> labels = new ArrayList<>();
        for (String value : values) {
            labels.add(value.charAt(0) + value.substring(1).toLowerCase(Locale.US));
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
