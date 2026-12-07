package com.example.cc.data;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Plain data classes for farms, listings, cart items and orders,
 * built from the JSON that Supabase sends back.
 */
public final class Models {

    private Models() {
    }

    public static class FarmRef {
        public long farm_id;
        public String farm_name;
        public double latitude;
        public double longitude;
    }

    public static class Count {
        public int count;
    }

    public static class Farm {
        public long farm_id;
        public List<Count> produce_listings;
        public String farm_name;
        public String description;
        public String street;
        public String city;
        public String state;
        public String zip;
        public double latitude;
        public double longitude;

        public boolean withinLimit(android.content.Context context) {
            return AppSettings.withinLimit(context, latitude, longitude);
        }

        public String address() {
            return street + ", " + city + ", " + state + " " + zip;
        }

        public int listingCount() {
            return produce_listings == null || produce_listings.isEmpty() ? 0 : produce_listings.get(0).count;
        }
    }

    public static class Listing {
        public long listing_id;
        public long farm_id;
        public String product_name;
        public String category;
        public String unit;
        public double price;
        public int quantity_available;
        public boolean is_active;
        public FarmRef farms;

        public String priceLabel() {
            return money(price) + " / " + unit.toLowerCase(Locale.US);
        }

        public String farmName() {
            return farms == null ? "" : farms.farm_name;
        }

        public boolean withinLimit(android.content.Context context) {
            return farms == null || AppSettings.withinLimit(context, farms.latitude, farms.longitude);
        }

        public boolean soldOut() {
            return quantity_available <= 0;
        }

        public String stockLabel() {
            if (soldOut()) {
                return "Sold out";
            }
            if (quantity_available < 30) {
                return "Only " + quantity_available + " left";
            }
            return quantity_available + " in stock";
        }
    }

    public static class CartItem {
        public long cart_item_id;
        public int quantity;
        public Listing produce_listings;

        public double lineTotal() {
            return quantity * produce_listings.price;
        }
    }

    public static class OrderItem {
        public int quantity;
        public double unit_price;
        public Listing produce_listings;
    }

    public static class OrderFarm {
        public long order_id;
        public long farm_id;
        public Order orders;
        public String fulfillment_type;
        public String fulfillment_status;
        public String scheduled_date;
        public FarmRef farms;
    }

    public static class Order {
        public long order_id;
        public String order_date;
        public String status;
        public String payment_status;
        public boolean is_auto_buy;
        public List<OrderItem> order_items = new ArrayList<>();
        public List<OrderFarm> order_farms = new ArrayList<>();

        public double total() {
            double sum = 0;
            for (OrderItem item : order_items) {
                sum += item.quantity * item.unit_price;
            }
            return sum;
        }

        public boolean awaitingPayment() {
            return "PENDING".equals(status) && "UNPAID".equals(payment_status);
        }
    }

    public static class RestockRequest {
        public long request_id;
        public int quantity;
        public String status;
        public Listing produce_listings;
    }

    public static List<Listing> nearby(android.content.Context context, List<Listing> listings) {
        List<Listing> kept = new ArrayList<>();
        for (Listing listing : listings) {
            if (listing.withinLimit(context)) {
                kept.add(listing);
            }
        }
        return kept;
    }

    public static String money(double amount) {
        return AppSettings.money(amount);
    }
}
