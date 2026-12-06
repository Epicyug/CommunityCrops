package com.example.cc;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.example.cc.data.AppSettings;
import com.example.cc.data.Json;
import com.example.cc.data.Models;
import com.example.cc.data.ShopActions;
import com.example.cc.data.SupabaseClient;
import com.google.gson.JsonObject;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class shoppingCartPage extends AppCompatActivity {

    private final Map<Long, Boolean> deliveryByFarm = new LinkedHashMap<>();
    private List<Models.CartItem> items;

    private TextView status;
    private LinearLayout itemsContainer;
    private LinearLayout fulfillmentContainer;
    private TextView fulfillmentHeader;
    private View footer;
    private TextView total;
    private Button checkout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.shopping_cart_page);
        BottomNav.setup(this, R.id.id_cart);

        status = findViewById(R.id.id_details);
        itemsContainer = findViewById(R.id.cartItems);
        fulfillmentContainer = findViewById(R.id.cartFulfillment);
        fulfillmentHeader = findViewById(R.id.cartFulfillmentHeader);
        footer = findViewById(R.id.cartFooter);
        total = findViewById(R.id.cartTotal);
        checkout = findViewById(R.id.id_checkout);
        checkout.setOnClickListener(v -> checkOut());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCart();
    }

    private SupabaseClient client() {
        return SupabaseClient.getInstance(this);
    }

    private void loadCart() {
        String query = "cart_items?select=cart_item_id,quantity,produce_listings(*,farms(farm_id,farm_name))"
                + "&profile_id=eq." + client().getSession().getUserId() + "&order=added_at";
        client().get(query, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                items = Json.list(body, Models.CartItem.class);
                render();
            }

            @Override
            public void onError(String message) {
                status.setText(message);
            }
        });
    }

    private void render() {
        itemsContainer.removeAllViews();
        fulfillmentContainer.removeAllViews();
        boolean empty = items.isEmpty();
        status.setText(empty ? "Your cart is empty. Add produce from the home or search page." : "Your cart");
        fulfillmentHeader.setVisibility(empty ? View.GONE : View.VISIBLE);
        footer.setVisibility(empty ? View.GONE : View.VISIBLE);

        Map<Long, String> farms = new LinkedHashMap<>();
        double sum = 0;
        for (Models.CartItem item : items) {
            itemsContainer.addView(buildRow(item));
            farms.put(item.produce_listings.farm_id, item.produce_listings.farmName());
            sum += item.lineTotal();
        }
        for (Map.Entry<Long, String> farm : farms.entrySet()) {
            fulfillmentContainer.addView(buildFulfillmentRow(farm.getKey(), farm.getValue()));
        }
        total.setText("Total " + Models.money(sum));
    }

    private View buildRow(Models.CartItem item) {
        View row = LayoutInflater.from(this).inflate(R.layout.cart_row, itemsContainer, false);
        Models.Listing listing = item.produce_listings;
        ((TextView) row.findViewById(R.id.cartRowTitle)).setText(listing.product_name);
        ((TextView) row.findViewById(R.id.cartRowSubtitle)).setText(listing.farmName() + " · " + listing.priceLabel());
        TextView lineTotal = row.findViewById(R.id.cartRowTotal);
        if (!listing.is_active || item.quantity > listing.quantity_available) {
            lineTotal.setText("Only " + listing.quantity_available + " available — lower the quantity");
            lineTotal.setTextColor(getColor(R.color.farm_amber));
        } else {
            lineTotal.setText(Models.money(item.lineTotal()));
        }
        ((TextView) row.findViewById(R.id.cartRowQuantity)).setText(String.valueOf(item.quantity));
        row.findViewById(R.id.cartRowMinus).setOnClickListener(v -> changeQuantity(item, item.quantity - 1));
        row.findViewById(R.id.cartRowPlus).setOnClickListener(v -> changeQuantity(item, item.quantity + 1));
        return row;
    }

    private View buildFulfillmentRow(long farmId, String farmName) {
        SwitchCompat toggle = new SwitchCompat(this);
        Boolean chosen = deliveryByFarm.get(farmId);
        boolean delivery = chosen != null ? chosen : AppSettings.deliverByDefault();
        deliveryByFarm.put(farmId, delivery);
        toggle.setChecked(delivery);
        toggle.setText(farmName + ": " + (delivery ? "Delivery" : "Pickup"));
        toggle.setTextSize(16);
        toggle.setMinHeight((int) (48 * getResources().getDisplayMetrics().density));
        toggle.setOnCheckedChangeListener((button, checked) -> {
            deliveryByFarm.put(farmId, checked);
            button.setText(farmName + ": " + (checked ? "Delivery" : "Pickup"));
        });
        return toggle;
    }

    private void changeQuantity(Models.CartItem item, int quantity) {
        SupabaseClient.ApiCallback reload = new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                loadCart();
            }

            @Override
            public void onError(String message) {
                ShopActions.toast(shoppingCartPage.this, message);
            }
        };
        String filter = "cart_items?cart_item_id=eq." + item.cart_item_id;
        if (quantity <= 0) {
            client().delete(filter, reload);
        } else if (quantity > item.produce_listings.quantity_available) {
            ShopActions.toast(this, "Only " + item.produce_listings.quantity_available + " available.");
        } else {
            JsonObject change = new JsonObject();
            change.addProperty("quantity", quantity);
            client().update(filter, change, reload);
        }
    }

    private void checkOut() {
        JsonObject fulfillment = new JsonObject();
        for (Map.Entry<Long, Boolean> entry : deliveryByFarm.entrySet()) {
            if (entry.getValue()) {
                fulfillment.addProperty(String.valueOf(entry.getKey()), "DELIVERY");
            }
        }
        JsonObject args = new JsonObject();
        args.add("p_fulfillment", fulfillment);

        String amount = total.getText().toString().replace("Total ", "");
        checkout.setEnabled(false);
        client().rpc("checkout", args, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                checkout.setEnabled(true);
                long orderId = Long.parseLong(body.trim());
                deliveryByFarm.clear();
                askForPayment(shoppingCartPage.this, orderId, amount);
            }

            @Override
            public void onError(String message) {
                checkout.setEnabled(true);
                ShopActions.toast(shoppingCartPage.this, message);
                loadCart();
            }
        });
    }

    static void askForPayment(AppCompatActivity activity, long orderId, String amount) {
        new AlertDialog.Builder(activity)
                .setTitle("Pay for order #" + orderId)
                .setMessage("Total: " + amount + "\n\nDemo payment — no real card is charged.")
                .setCancelable(false)
                .setPositiveButton("Pay " + amount, (dialog, which) -> {
                    JsonObject args = new JsonObject();
                    args.addProperty("p_order_id", orderId);
                    SupabaseClient.getInstance(activity).rpc("pay_order", args, new SupabaseClient.ApiCallback() {
                        @Override
                        public void onSuccess(String body) {
                            ShopActions.toast(activity, "Payment received. Order #" + orderId + " is confirmed.");
                            openOrders(activity);
                        }

                        @Override
                        public void onError(String message) {
                            ShopActions.toast(activity, message);
                        }
                    });
                })
                .setNegativeButton("Pay later", (dialog, which) -> openOrders(activity))
                .show();
    }

    private static void openOrders(AppCompatActivity activity) {
        Intent intent = new Intent(activity, accountPage.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        activity.startActivity(intent);
        if (!(activity instanceof accountPage)) {
            activity.finish();
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        BottomNav.onNewIntent(this, intent);
    }
}
