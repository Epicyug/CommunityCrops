package com.example.cc;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cc.data.SessionManager;
import com.example.cc.data.SupabaseClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;

public class farmerHomePage extends AppCompatActivity {

    private TextView status;
    private ListView farmList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.farmer_home_page);

        SessionManager session = SupabaseClient.getInstance(this).getSession();
        ((TextView) findViewById(R.id.farmerWelcome)).setText("Welcome, " + session.getFullName());
        status = findViewById(R.id.farmerStatus);
        farmList = findViewById(R.id.farmerFarmList);
        findViewById(R.id.farmerLogout).setOnClickListener(v -> AppNavigator.logOut(this));

        loadFarms(session.getUserId());
    }

    private void loadFarms(String userId) {
        String query = "farms?select=farm_name,city,produce_listings(count)&owner_id=eq." + userId + "&order=farm_name";
        SupabaseClient.getInstance(this).get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                JsonArray rows = JsonParser.parseString(body).getAsJsonArray();
                List<String> lines = new ArrayList<>();
                for (JsonElement element : rows) {
                    JsonObject farm = element.getAsJsonObject();
                    int listings = farm.getAsJsonArray("produce_listings").get(0)
                            .getAsJsonObject().get("count").getAsInt();
                    lines.add(farm.get("farm_name").getAsString() + "\n"
                            + farm.get("city").getAsString() + " · " + listings + " listings");
                }
                status.setText(lines.isEmpty() ? "You haven't added a farm yet." : "");
                farmList.setAdapter(new ArrayAdapter<>(farmerHomePage.this,
                        R.layout.main_page_adapter, R.id.id_adapter_left, lines));
            }

            @Override
            public void onError(String message) {
                status.setText(message);
            }
        });
    }
}
