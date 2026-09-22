package com.example.cc;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;


public class farmExample extends AppCompatActivity {

    public Button aButton, bButton, sButton, pButton;
    ImageView back;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.farm_example);

        aButton = findViewById(R.id.appleButton);
        bButton = findViewById(R.id.blueberriesButton);
        sButton = findViewById(R.id.strawberriesButton);
        pButton = findViewById(R.id.peachButton);
        back = findViewById(R.id.imageView9);

        aButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
        bButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
        sButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });
        pButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

            }
        });

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(farmExample.this, searchPage.class);
                startActivity(intent);
            }
        });
    }
}