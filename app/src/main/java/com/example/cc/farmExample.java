package com.example.cc;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cc.data.Json;
import com.example.cc.data.Models;
import com.example.cc.data.SupabaseClient;

import java.util.List;

/**
 * Farm page for buyers. Shows a farm's info and the produce it sells.
 */
public class farmExample extends AppCompatActivity {

    private static final String EXTRA_FARM_ID = "farm_id";

    private long farmId;
    private TextView status;
    private ListView listView;

    public static void open(Activity from, long farmId) {
        Intent intent = new Intent(from, farmExample.class);
        intent.putExtra(EXTRA_FARM_ID, farmId);
        from.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.farm_example);
        BottomNav.setup(this, tab -> MainPage.openTab(this, tab));

        farmId = getIntent().getLongExtra(EXTRA_FARM_ID, -1);
        status = findViewById(R.id.farmStatus);
        listView = findViewById(R.id.farmListings);
        findViewById(R.id.imageView9).setOnClickListener(v -> finish());

        loadFarm();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadListings();
    }

    private void loadFarm() {
        SupabaseClient.getInstance(this).get("farms?select=*&farm_id=eq." + farmId, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                List<Models.Farm> rows = Json.list(body, Models.Farm.class);
                if (rows.isEmpty()) {
                    status.setText("This farm could not be found.");
                    return;
                }
                Models.Farm farm = rows.get(0);
                setTitle(farm.farm_name);
                ((TextView) findViewById(R.id.farmName)).setText(farm.farm_name);
                ((TextView) findViewById(R.id.farmDescription)).setText(farm.description);
                ((TextView) findViewById(R.id.farmAddress)).setText(farm.address());
            }

            @Override
            public void onError(String message) {
                status.setText(message);
            }
        });
    }

    private void loadListings() {
        String query = "produce_listings?select=*,farms(farm_id,farm_name)&is_active=eq.true&farm_id=eq."
                + farmId + "&order=product_name";
        SupabaseClient.getInstance(this).get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                List<Models.Listing> listings = Json.list(body, Models.Listing.class);
                status.setText(listings.isEmpty() ? "No produce listed right now." : "Produce for sale");
                listView.setAdapter(new ListingAdapter(farmExample.this, listings, false));
            }

            @Override
            public void onError(String message) {
                status.setText(message);
            }
        });
    }
}
