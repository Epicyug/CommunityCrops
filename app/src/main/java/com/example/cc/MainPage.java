package com.example.cc;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.cc.data.AppSettings;
import com.example.cc.data.Json;
import com.example.cc.data.Models;
import com.example.cc.data.SupabaseClient;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.CopyrightOverlay;
import org.osmdroid.views.overlay.Marker;

import java.util.ArrayList;
import java.util.List;

public class MainPage extends AppCompatActivity {

    private static final GeoPoint LAFAYETTE = new GeoPoint(40.4237, -86.9212);
    private static final String MAP_USER_AGENT = "CommunityCrops-Android/" + BuildConfig.VERSION_NAME;
    private static final double START_ZOOM = 10.0;
    private static final int MAP_PADDING_PX = 80;

    private MapView map;
    private List<Models.Farm> farms;
    private ListView listView;
    private TextView status;
    private String mapLimit = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(MAP_USER_AGENT);
        setContentView(R.layout.main_page);
        BottomNav.setup(this, R.id.id_home);

        listView = findViewById(R.id.id_main_list);
        status = findViewById(R.id.homeStatus);

        map = findViewById(R.id.farmMap);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);
        map.getController().setZoom(START_ZOOM);
        map.getController().setCenter(LAFAYETTE);

        loadFarms();
    }

    @Override
    protected void onResume() {
        super.onResume();
        map.onResume();
        if (!limitKey().equals(mapLimit)) {
            showFarmsOnMap();
        }
        loadListings();
    }

    @Override
    protected void onPause() {
        super.onPause();
        map.onPause();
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
        if (farms == null) {
            return;
        }
        mapLimit = limitKey();
        map.getOverlays().clear();
        map.getOverlays().add(new CopyrightOverlay(this));
        List<GeoPoint> points = new ArrayList<>();
        for (Models.Farm farm : farms) {
            if (!farm.withinLimit(this)) {
                continue;
            }
            GeoPoint position = new GeoPoint(farm.latitude, farm.longitude);
            Marker marker = new Marker(map);
            marker.setPosition(position);
            marker.setIcon(ContextCompat.getDrawable(this, R.drawable.map_pin));
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setTitle(farm.farm_name);
            marker.setSnippet(farm.city + " · tap again to visit");
            long farmId = farm.farm_id;
            marker.setOnMarkerClickListener((tapped, mapView) -> {
                if (tapped.isInfoWindowShown()) {
                    farmExample.open(this, farmId);
                } else {
                    tapped.showInfoWindow();
                }
                return true;
            });
            map.getOverlays().add(marker);
            points.add(position);
        }
        map.invalidate();
        if (points.size() == 1) {
            map.getController().setCenter(points.get(0));
        } else if (points.size() > 1) {
            BoundingBox box = BoundingBox.fromGeoPointsSafe(points);
            // osmdroid loops forever if it zooms before the map has a size (for example when the
            // page is rebuilt in the background after a theme change), so wait for the first layout.
            if (map.getWidth() > 0 && map.getHeight() > 0) {
                map.zoomToBoundingBox(box, false, MAP_PADDING_PX);
            } else {
                map.addOnFirstLayoutListener((view, left, top, right, bottom) ->
                        map.zoomToBoundingBox(box, false, MAP_PADDING_PX));
            }
        }
    }

    /** Changes whenever a setting that decides which farms are shown changes. */
    private static String limitKey() {
        return AppSettings.maxDistance() + " " + AppSettings.unit() + " " + AppSettings.useLocation();
    }

    private void loadListings() {
        String query = "produce_listings?select=*,farms(farm_id,farm_name,latitude,longitude)"
                + "&is_active=eq.true&quantity_available=gt.0&order=product_name";
        SupabaseClient.getInstance(this).get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                List<Models.Listing> all = Json.list(body, Models.Listing.class);
                List<Models.Listing> listings = Models.nearby(MainPage.this, all);
                if (listings.isEmpty()) {
                    status.setText(all.isEmpty() ? "Nothing is for sale right now."
                            : "No farms within " + AppSettings.distanceLabel(AppSettings.maxDistance())
                            + ". Raise the limit in Settings.");
                } else {
                    status.setText("");
                }
                listView.setAdapter(new ListingAdapter(MainPage.this, listings, true));
            }

            @Override
            public void onError(String message) {
                status.setText(message);
            }
        });
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        BottomNav.onNewIntent(this, intent);
    }
}
