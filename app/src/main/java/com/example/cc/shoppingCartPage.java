package com.example.cc;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;


public class shoppingCartPage extends AppCompatActivity {

    ImageView settings;
    ImageView search;
    ImageView home;
    ImageView account;

    Button delete;
    Button checkOut;
    TextView details;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.shopping_cart_page);

        settings = findViewById(R.id.id_settings);
        settings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(shoppingCartPage.this, settingsPage.class);
                startActivity(intent);
            }
        });

        search = findViewById(R.id.id_search);
        search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(shoppingCartPage.this, searchPage.class);
                startActivity(intent);
            }
        });

        home = findViewById(R.id.id_home);
        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(shoppingCartPage.this, MainPage.class);
                startActivity(intent);
            }
        });

        account = findViewById(R.id.id_account);
        account.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(shoppingCartPage.this, accountPage.class);
                startActivity(intent);
            }
        });

        delete = findViewById(R.id.button);
        details = findViewById(R.id.id_details);
        delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                details.setText("Your cart is empty");
                delete.setVisibility(View.GONE);
                checkOut.setEnabled(false);
            }
        });

        checkOut = findViewById(R.id.id_checkout);
        checkOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                requestPayment();
            }
        });
    }

    private void requestPayment() {

    }
}