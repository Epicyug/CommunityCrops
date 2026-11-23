package com.example.cc;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.TextView;

public class searchPage extends AppCompatActivity {

    ImageView settings;
    ImageView cart;
    ImageView home;
    ImageView account;

    public AutoCompleteTextView et;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.search_page);

        settings = findViewById(R.id.id_settings);
        settings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(searchPage.this, settingsPage.class);
                startActivity(intent);
            }
        });

        cart = findViewById(R.id.id_cart);
        cart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(searchPage.this, shoppingCartPage.class);
                startActivity(intent);
            }
        });

        home = findViewById(R.id.id_home);
        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(searchPage.this, MainPage.class);
                startActivity(intent);
            }
        });

        account = findViewById(R.id.id_account);
        account.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(searchPage.this, accountPage.class);
                startActivity(intent);
            }
        });

        String[] locations = getResources().getStringArray(R.array.locations);

        et = findViewById(R.id.text);
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, locations);
        et.setAdapter(adapter);

        et.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_DONE
                        || event != null && event.getAction() == KeyEvent.ACTION_DOWN
                        && event.getKeyCode() == KeyEvent.KEYCODE_ENTER) {

                    Intent intent = new Intent(searchPage.this, farmExample.class);
                    startActivity(intent);

                    return true;
                }
                return false;
            }
        });
    }
}
