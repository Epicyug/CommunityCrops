package com.example.cc.data;

import android.app.Activity;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Buyer actions shared by several screens: add to cart and request auto-buy.
 */
public final class ShopActions {

    private ShopActions() {
    }

    public static void addToCart(Activity activity, Models.Listing listing, Runnable onDone) {
        SupabaseClient client = SupabaseClient.getInstance(activity);
        String filter = "cart_items?select=cart_item_id,quantity&listing_id=eq." + listing.listing_id
                + "&profile_id=eq." + client.getSession().getUserId();
        client.get(filter, new SupabaseClient.ApiCallback() {
            @Override
            public void onSuccess(String body) {
                JsonArray rows = JsonParser.parseString(body).getAsJsonArray();
                int current = rows.size() == 0 ? 0 : rows.get(0).getAsJsonObject().get("quantity").getAsInt();
                if (current + 1 > listing.quantity_available) {
                    toast(activity, "Only " + listing.quantity_available + " " + listing.product_name + " available.");
                    return;
                }
                SupabaseClient.ApiCallback done = new SupabaseClient.ApiCallback() {
                    @Override
                    public void onSuccess(String ignored) {
                        toast(activity, listing.product_name + " added to cart (" + (current + 1) + ").");
                        if (onDone != null) {
                            onDone.run();
                        }
                    }

                    @Override
                    public void onError(String message) {
                        toast(activity, message);
                    }
                };
                if (rows.size() == 0) {
                    JsonObject row = new JsonObject();
                    row.addProperty("profile_id", client.getSession().getUserId());
                    row.addProperty("listing_id", listing.listing_id);
                    row.addProperty("quantity", 1);
                    client.insert("cart_items", row, done);
                } else {
                    JsonObject change = new JsonObject();
                    change.addProperty("quantity", current + 1);
                    long id = rows.get(0).getAsJsonObject().get("cart_item_id").getAsLong();
                    client.update("cart_items?cart_item_id=eq." + id, change, done);
                }
            }

            @Override
            public void onError(String message) {
                toast(activity, message);
            }
        });
    }

    public static void askAutoBuy(Activity activity, Models.Listing listing) {
        EditText quantity = new EditText(activity);
        quantity.setInputType(InputType.TYPE_CLASS_NUMBER);
        quantity.setText("1");
        quantity.setSelectAllOnFocus(true);

        new AlertDialog.Builder(activity)
                .setTitle("Auto-buy " + listing.product_name)
                .setMessage("It's sold out right now. How many " + listing.unit.toLowerCase()
                        + " should we buy for you as soon as " + listing.farmName() + " restocks? ("
                        + listing.priceLabel() + ")")
                .setView(quantity)
                .setPositiveButton("Auto-buy", (dialog, which) -> {
                    int amount;
                    try {
                        amount = Integer.parseInt(quantity.getText().toString().trim());
                    } catch (NumberFormatException e) {
                        amount = 0;
                    }
                    if (amount <= 0) {
                        toast(activity, "Enter a quantity of at least 1.");
                        return;
                    }
                    JsonObject args = new JsonObject();
                    args.addProperty("p_listing_id", listing.listing_id);
                    args.addProperty("p_quantity", amount);
                    SupabaseClient.getInstance(activity).rpc("request_restock", args, new SupabaseClient.ApiCallback() {
                        @Override
                        public void onSuccess(String body) {
                            toast(activity, "We'll buy it automatically when it's back in stock.");
                        }

                        @Override
                        public void onError(String message) {
                            toast(activity, message);
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public static void toast(Activity activity, String message) {
        Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
    }
}
