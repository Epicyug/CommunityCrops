package com.example.cc;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.example.cc.data.Models;
import com.example.cc.data.ShopActions;

import java.util.List;

/**
 * ListView adapter for produce rows with add to cart and auto-buy buttons. Reuses convertView so scrolling stays smooth
 * (ViewHolder pattern from the Android docs).
 */
public class ListingAdapter extends ArrayAdapter<Models.Listing> {

    private final Activity activity;
    private final boolean showFarm;

    public ListingAdapter(Activity activity, List<Models.Listing> listings, boolean showFarm) {
        super(activity, R.layout.listing_row, listings);
        this.activity = activity;
        this.showFarm = showFarm;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        View row = convertView != null ? convertView
                : LayoutInflater.from(activity).inflate(R.layout.listing_row, parent, false);
        Models.Listing listing = getItem(position);

        ((TextView) row.findViewById(R.id.rowTitle)).setText(listing.product_name);
        ((TextView) row.findViewById(R.id.rowSubtitle)).setText(showFarm
                ? listing.priceLabel() + " · " + listing.farmName()
                : listing.priceLabel());

        TextView detail = row.findViewById(R.id.rowDetail);
        detail.setText(listing.stockLabel());
        detail.setTextColor(ContextCompat.getColor(activity,
                listing.soldOut() ? R.color.farm_amber : R.color.farm_green_dark));

        Button action = row.findViewById(R.id.rowAction);
        action.setText(listing.soldOut() ? "Auto-buy" : "Add");
        action.setBackgroundTintList(ContextCompat.getColorStateList(activity,
                listing.soldOut() ? R.color.farm_amber : R.color.farm_green));
        action.setOnClickListener(v -> {
            if (listing.soldOut()) {
                ShopActions.askAutoBuy(activity, listing);
            } else {
                ShopActions.addToCart(activity, listing, null);
            }
        });

        row.setOnClickListener(showFarm ? v -> farmExample.open(activity, listing.farm_id) : null);
        return row;
    }
}
