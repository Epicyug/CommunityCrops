package com.example.cc;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cc.data.Json;
import com.example.cc.data.Models;
import com.example.cc.data.SessionManager;
import com.example.cc.data.ShopActions;
import com.example.cc.data.SupabaseClient;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.List;

public class accountPage extends AppCompatActivity {

    private TextView status;
    private LinearLayout orders;
    private LinearLayout restocks;
    private TextView restockHeader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.account_page);
        BottomNav.setup(this, R.id.id_account);

        status = findViewById(R.id.accountStatus);
        orders = findViewById(R.id.accountOrders);
        restocks = findViewById(R.id.accountRestocks);
        restockHeader = findViewById(R.id.accountRestockHeader);

        SessionManager session = client().getSession();
        ((TextView) findViewById(R.id.textView3)).setText(session.getFullName());
        loadEmail();
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        BottomNav.onNewIntent(this, intent);
        reload();
    }

    private SupabaseClient client() {
        return SupabaseClient.getInstance(this);
    }

    private void reload() {
        loadRestocks();
        loadOrders();
    }

    private void loadEmail() {
        client().get("profiles?select=email&id=eq." + client().getSession().getUserId(), new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                JsonArray rows = JsonParser.parseString(body).getAsJsonArray();
                if (rows.size() > 0) {
                    ((TextView) findViewById(R.id.accountEmail)).setText(rows.get(0).getAsJsonObject().get("email").getAsString());
                }
            }

            @Override
            public void onError(String message) {
            }
        });
    }

    private void loadRestocks() {
        String query = "restock_requests?select=request_id,quantity,status,produce_listings(*,farms(farm_id,farm_name))"
                + "&status=eq.WAITING&order=created_at";
        client().get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                List<Models.RestockRequest> rows = Json.list(body, Models.RestockRequest.class);
                restocks.removeAllViews();
                restockHeader.setVisibility(rows.isEmpty() ? View.GONE : View.VISIBLE);
                for (Models.RestockRequest request : rows) {
                    Models.Listing listing = request.produce_listings;
                    restocks.addView(card(listing.product_name + " × " + request.quantity + "\n"
                                    + listing.farmName() + " · tap to cancel",
                            v -> cancelRestock(request)));
                }
            }

            @Override
            public void onError(String message) {
            }
        });
    }

    private void cancelRestock(Models.RestockRequest request) {
        new AlertDialog.Builder(this)
                .setMessage("Stop waiting for " + request.produce_listings.product_name + "?")
                .setPositiveButton("Stop auto-buy", (dialog, which) -> {
                    JsonObject change = new JsonObject();
                    change.addProperty("status", "CANCELLED");
                    client().update("restock_requests?request_id=eq." + request.request_id, change,
                            new SupabaseClient.ApiCallback() {
                                @Override
                                public void onSuccess(String body) {
                                    loadRestocks();
                                }

                                @Override
                                public void onError(String message) {
                                    ShopActions.toast(accountPage.this, message);
                                }
                            });
                })
                .setNegativeButton("Keep", null)
                .show();
    }

    private void loadOrders() {
        String query = "orders?select=*,order_items(quantity,unit_price,produce_listings(product_name)),"
                + "order_farms(farm_id,fulfillment_type,fulfillment_status,scheduled_date,farms(farm_id,farm_name))"
                + "&buyer_id=eq." + client().getSession().getUserId() + "&order=order_date.desc";
        client().get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                List<Models.Order> rows = Json.list(body, Models.Order.class);
                orders.removeAllViews();
                status.setText(rows.isEmpty() ? "No orders yet." : "");
                for (Models.Order order : rows) {
                    orders.addView(card(describe(order), order.awaitingPayment()
                            ? v -> shoppingCartPage.askForPayment(accountPage.this, order.order_id, Models.money(order.total()))
                            : null));
                }
            }

            @Override
            public void onError(String message) {
                status.setText(message);
            }
        });
    }

    private String describe(Models.Order order) {
        StringBuilder text = new StringBuilder();
        text.append("Order #").append(order.order_id).append(" · ").append(order.order_date, 0, 10);
        if (order.is_auto_buy) {
            text.append(" · Auto-buy");
        }
        text.append("\n").append(order.awaitingPayment() ? "Not paid yet — tap to pay" : order.status);
        for (Models.OrderItem item : order.order_items) {
            text.append("\n• ").append(item.produce_listings.product_name)
                    .append(" × ").append(item.quantity)
                    .append("  ").append(Models.money(item.quantity * item.unit_price));
        }
        for (Models.OrderFarm farm : order.order_farms) {
            text.append("\n").append(farm.farms.farm_name).append(": ")
                    .append(farm.fulfillment_type.equals("DELIVERY") ? "Delivery" : "Pickup")
                    .append(" on ").append(farm.scheduled_date)
                    .append(" (").append(farm.fulfillment_status.toLowerCase()).append(")");
        }
        text.append("\nTotal ").append(Models.money(order.total()));
        return text.toString();
    }

    private View card(String text, View.OnClickListener onClick) {
        View row = LayoutInflater.from(this).inflate(R.layout.main_page_adapter, orders, false);
        ((TextView) row.findViewById(R.id.id_adapter_left)).setText(text);
        row.setPadding(0, 16, 0, 0);
        if (onClick != null) {
            row.setOnClickListener(onClick);
        }
        return row;
    }
}
