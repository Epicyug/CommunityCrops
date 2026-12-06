package com.example.cc;

import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cc.data.Json;
import com.example.cc.data.Models;
import com.example.cc.data.SupabaseClient;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;

public class MainPage extends AppCompatActivity {

    private static final LatLng LAFAYETTE = new LatLng(40.4237, -86.9212);

    private GoogleMap map;
    private List<Models.Farm> farms;
    private ListView listView;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_page);
        BottomNav.setup(this, R.id.id_home);

        listView = findViewById(R.id.id_main_list);
        status = findViewById(R.id.homeStatus);

        if (!BuildConfig.HAS_MAPS_KEY) {
            findViewById(R.id.farmMap).setVisibility(View.GONE);
            findViewById(R.id.mapMissing).setVisibility(View.VISIBLE);
            loadFarms();
            return;
        }
        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.farmMap);
        mapFragment.getMapAsync(googleMap -> {
            map = googleMap;
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(LAFAYETTE, 10));
            map.setOnInfoWindowClickListener(this::openFarm);
            showFarmsOnMap();
        });

        loadFarms();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadListings();
    }

    private void loadFarms() {
        SupabaseClient.getInstance(this).get("farms?select=*&order=farm_name", new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                farms = Json.list(body, Models.Farm.class);
                showFarmsOnMap();
            }

            @Override
            public void onError(String message) {
                status.setText(message);
            }
        });
    }

    private void showFarmsOnMap() {
        if (map == null || farms == null || farms.isEmpty()) {
            return;
        }
        map.clear();
        LatLngBounds.Builder bounds = new LatLngBounds.Builder();
        for (Models.Farm farm : farms) {
            LatLng position = new LatLng(farm.latitude, farm.longitude);
            Marker marker = map.addMarker(new MarkerOptions()
                    .position(position)
                    .title(farm.farm_name)
                    .snippet(farm.city + " · tap to visit"));
            if (marker != null) {
                marker.setTag(farm.farm_id);
            }
            bounds.include(position);
        }
        map.setOnMapLoadedCallback(() -> map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(), 80)));
    }

    private void openFarm(Marker marker) {
        Object tag = marker.getTag();
        if (tag instanceof Long) {
            farmExample.open(this, (Long) tag);
        }
    }

    private void loadListings() {
        String query = "produce_listings?select=*,farms(farm_id,farm_name)"
                + "&is_active=eq.true&quantity_available=gt.0&order=product_name";
        SupabaseClient.getInstance(this).get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                List<Models.Listing> listings = Json.list(body, Models.Listing.class);
                status.setText(listings.isEmpty() ? "Nothing is for sale right now." : "");
                listView.setAdapter(new ListingAdapter(MainPage.this, listings, true));
            }

            @Override
            public void onError(String message) {
                status.setText(message);
            }
        });
    }
}
