package com.example.cc;

import android.net.Uri;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cc.data.AppSettings;
import com.example.cc.data.Json;
import com.example.cc.data.Models;
import com.example.cc.data.SupabaseClient;

import java.util.ArrayList;
import java.util.List;

public class searchPage extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable pendingSearch;
    private String latestTerm = "";

    private TextView status;
    private TextView farmsHeader;
    private TextView produceHeader;
    private LinearLayout farmsList;
    private ListView results;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.search_page);
        BottomNav.setup(this, R.id.id_search);

        status = findViewById(R.id.searchStatus);
        farmsHeader = findViewById(R.id.searchFarmsHeader);
        produceHeader = findViewById(R.id.searchProduceHeader);
        farmsList = findViewById(R.id.searchFarms);
        results = findViewById(R.id.searchResults);

        EditText input = findViewById(R.id.text);
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                scheduleSearch(s.toString().trim());
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (latestTerm.length() >= 2) {
            search(latestTerm);
        }
    }

    private void scheduleSearch(String term) {
        if (pendingSearch != null) {
            handler.removeCallbacks(pendingSearch);
        }
        latestTerm = term;
        if (term.length() < 2) {
            clearResults();
            status.setText("Type at least 2 letters.");
            return;
        }
        pendingSearch = () -> search(term);
        handler.postDelayed(pendingSearch, 300);
    }

    private void clearResults() {
        farmsList.removeAllViews();
        farmsHeader.setVisibility(View.GONE);
        produceHeader.setVisibility(View.GONE);
        results.setAdapter(null);
    }

    private void search(String term) {
        String pattern = Uri.encode("*" + term.replace("*", "").replace(",", " ") + "*");
        status.setText("Searching...");
        SupabaseClient client = SupabaseClient.getInstance(this);

        client.get("farms?select=*&farm_name=ilike." + pattern + "&order=farm_name&limit=5", new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                if (!term.equals(latestTerm)) {
                    return;
                }
                List<Models.Farm> farms = new ArrayList<>();
                for (Models.Farm farm : Json.list(body, Models.Farm.class)) {
                    if (farm.withinLimit(searchPage.this)) {
                        farms.add(farm);
                    }
                }
                showFarms(farms);
            }

            @Override
            public void onError(String message) {
                status.setText(message);
            }
        });

        client.get("produce_listings?select=*,farms(farm_id,farm_name,latitude,longitude)&is_active=eq.true&product_name=ilike."
                + pattern + "&order=quantity_available.desc", new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                if (!term.equals(latestTerm)) {
                    return;
                }
                List<Models.Listing> listings = Models.nearby(searchPage.this, Json.list(body, Models.Listing.class));
                produceHeader.setVisibility(listings.isEmpty() ? View.GONE : View.VISIBLE);
                results.setAdapter(new ListingAdapter(searchPage.this, listings, true));
                updateStatus();
            }

            @Override
            public void onError(String message) {
                status.setText(message);
            }
        });
    }

    private void showFarms(List<Models.Farm> farms) {
        farmsList.removeAllViews();
        farmsHeader.setVisibility(farms.isEmpty() ? View.GONE : View.VISIBLE);
        for (Models.Farm farm : farms) {
            View row = LayoutInflater.from(this).inflate(R.layout.main_page_adapter, farmsList, false);
            ((TextView) row.findViewById(R.id.id_adapter_left)).setText(farm.farm_name + "\n" + farm.city);
            row.setPadding(0, 0, 0, 16);
            row.setOnClickListener(v -> farmExample.open(this, farm.farm_id));
            farmsList.addView(row);
        }
        updateStatus();
    }

    private void updateStatus() {
        boolean none = farmsList.getChildCount() == 0
                && (results.getAdapter() == null || results.getAdapter().getCount() == 0);
        String where = AppSettings.maxDistance() == 0 ? ""
                : " within " + AppSettings.distanceLabel(AppSettings.maxDistance());
        status.setText(none ? "No farms or produce" + where + " match \"" + latestTerm + "\"." : "");
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        BottomNav.onNewIntent(this, intent);
    }
}
