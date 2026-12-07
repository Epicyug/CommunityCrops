package com.example.cc;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cc.data.Json;
import com.example.cc.data.Models;
import com.example.cc.data.ShopActions;
import com.example.cc.data.SupabaseClient;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Farmer screen for incoming orders. The farmer can mark their part of an order
 * ready, picked up / delivered, or cancel it.
 */
public class farmerOrdersPage extends AppCompatActivity {

    private TextView status;
    private ListView listView;
    private List<Models.OrderFarm> orders = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.farmer_orders_page);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        setTitle("Incoming orders");

        status = findViewById(R.id.ordersStatus);
        listView = findViewById(R.id.ordersList);
        listView.setOnItemClickListener((parent, view, position, id) -> showActions(orders.get(position)));
        loadOrders();
    }

    private SupabaseClient client() {
        return SupabaseClient.getInstance(this);
    }

    private void loadOrders() {
        String query = "order_farms?select=order_id,farm_id,fulfillment_type,fulfillment_status,scheduled_date,"
                + "farms!inner(farm_id,farm_name,owner_id),"
                + "orders(order_id,order_date,status,payment_status,is_auto_buy,"
                + "order_items(quantity,unit_price,produce_listings(product_name,farm_id,unit)))"
                + "&farms.owner_id=eq." + client().getSession().getUserId() + "&order=order_id.desc";
        client().get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                List<Models.OrderFarm> all = Json.list(body, Models.OrderFarm.class);
                orders = new ArrayList<>();
                for (Models.OrderFarm row : all) {
                    if (isOpen(row)) {
                        orders.add(row);
                    }
                }
                int open = orders.size();
                for (Models.OrderFarm row : all) {
                    if (!isOpen(row)) {
                        orders.add(row);
                    }
                }
                List<String> lines = new ArrayList<>();
                for (Models.OrderFarm row : orders) {
                    lines.add(describe(row));
                }
                status.setText(orders.isEmpty() ? "No orders yet."
                        : open + " open order(s). Tap an order to update it.");
                listView.setAdapter(new ArrayAdapter<>(farmerOrdersPage.this,
                        R.layout.main_page_adapter, R.id.id_adapter_left, lines));
            }

            @Override
            public void onError(String message) {
                status.setText(message);
            }
        });
    }

    private static boolean isOpen(Models.OrderFarm row) {
        return "PENDING".equals(row.fulfillment_status) || "READY".equals(row.fulfillment_status);
    }

    private static boolean paid(Models.OrderFarm row) {
        return "PAID".equals(row.orders.payment_status);
    }

    private String describe(Models.OrderFarm row) {
        StringBuilder text = new StringBuilder();
        text.append("Order #").append(row.order_id).append(" · ").append(row.farms.farm_name);
        if (row.orders.is_auto_buy) {
            text.append(" · Auto-buy");
        }
        text.append("\n")
                .append("DELIVERY".equals(row.fulfillment_type) ? "Deliver" : "Pickup")
                .append(" on ").append(row.scheduled_date)
                .append(" · ").append(statusLabel(row));
        double total = 0;
        for (Models.OrderItem item : row.orders.order_items) {
            if (item.produce_listings.farm_id != row.farm_id) {
                continue;
            }
            total += item.quantity * item.unit_price;
            text.append("\n• ").append(item.produce_listings.product_name).append(" × ").append(item.quantity);
        }
        text.append("\nYour share ").append(Models.money(total));
        return text.toString();
    }

    private static String statusLabel(Models.OrderFarm row) {
        if (!paid(row) && isOpen(row)) {
            return "Waiting for buyer to pay";
        }
        switch (row.fulfillment_status) {
            case "PENDING":
                return "New — needs preparing";
            case "READY":
                return "Ready";
            case "FULFILLED":
                return "Done";
            default:
                return "Cancelled";
        }
    }

    private void showActions(Models.OrderFarm row) {
        if (!isOpen(row)) {
            return;
        }
        if (!paid(row)) {
            ShopActions.toast(this, "The buyer hasn't paid for this order yet.");
            return;
        }
        boolean ready = "READY".equals(row.fulfillment_status);
        String next = ready ? "FULFILLED" : "READY";
        String nextLabel = ready
                ? ("DELIVERY".equals(row.fulfillment_type) ? "Mark delivered" : "Mark picked up")
                : "Mark ready";
        new AlertDialog.Builder(this)
                .setTitle("Order #" + row.order_id)
                .setItems(new String[]{nextLabel, "Cancel this farm's part"}, (dialog, which) -> {
                    if (which == 0) {
                        setStatus(row, next);
                    } else {
                        confirmCancel(row);
                    }
                })
                .show();
    }

    private void confirmCancel(Models.OrderFarm row) {
        new AlertDialog.Builder(this)
                .setTitle("Cancel your part of order #" + row.order_id + "?")
                .setMessage("Your items go back on sale. This can't be undone.")
                .setPositiveButton("Cancel it", (dialog, which) -> setStatus(row, "CANCELLED"))
                .setNegativeButton("Keep it", null)
                .show();
    }

    private void setStatus(Models.OrderFarm row, String newStatus) {
        JsonObject change = new JsonObject();
        change.addProperty("fulfillment_status", newStatus);
        client().update("order_farms?order_id=eq." + row.order_id + "&farm_id=eq." + row.farm_id, change,
                new SupabaseClient.ApiCallback() {
                    @Override
                    public void onSuccess(String body) {
                        loadOrders();
                    }

                    @Override
                    public void onError(String message) {
                        ShopActions.toast(farmerOrdersPage.this, message);
                    }
                });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
