package com.example.cc;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

public class accountPage extends AppCompatActivity {

    ImageView settings;
    ImageView cart;
    ImageView home;
    ImageView search;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.account_page);

        settings = findViewById(R.id.id_settings);
        settings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(accountPage.this, settingsPage.class);
                startActivity(intent);
            }
        });

        cart = findViewById(R.id.id_cart);
        cart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(accountPage.this, shoppingCartPage.class);
                startActivity(intent);
            }
        });

        home = findViewById(R.id.id_home);
        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(accountPage.this, MainPage.class);
                startActivity(intent);
            }
        });

        search = findViewById(R.id.id_search);
        search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(accountPage.this, searchPage.class);
                startActivity(intent);
            }
        });

    }
}
