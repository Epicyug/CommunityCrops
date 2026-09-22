package com.example.cc;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class MainPage extends AppCompatActivity {

    ImageView settings;
    ImageView cart;
    ImageView search;
    ImageView account;
    ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_page);

        settings = findViewById(R.id.id_settings);
        settings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainPage.this, settingsPage.class);
                startActivity(intent);
            }
        });

        cart = findViewById(R.id.id_cart);
        cart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainPage.this, shoppingCartPage.class);
                startActivity(intent);
            }
        });

        search = findViewById(R.id.id_search);
        search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainPage.this, searchPage.class);
                startActivity(intent);
            }
        });

        account = findViewById(R.id.id_account);
        account.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainPage.this, accountPage.class);
                startActivity(intent);
            }
        });

        listView = findViewById(R.id.id_main_list);
        ArrayList<String> arrayList = new ArrayList<>();
        arrayList.add("Strawberries  $2.25/lbs  Mayflower…");
        arrayList.add("Banana  $0.45/lbs  Sparkling Acres…");
        arrayList.add("Apples  $1.00/lbs  Catalpa Farm     ");
        arrayList.add("Tomatoes  $2.00/lbs  Aarav Samal");
        arrayList.add("Jalapeños  $3.15/lbs Eric Dier");
        CustomAdapter customAdapter = new CustomAdapter(this,R.layout.main_page_adapter,arrayList);
        listView.setAdapter(customAdapter);
    }

    public static class CustomAdapter extends ArrayAdapter<String> {

        Context mainActivityContext;
        int xml;
        List<String> nameList;

        public CustomAdapter(@NonNull Context context, int resource, @NonNull List<String> objects) {
            super(context, resource, objects);

            mainActivityContext= context;
            xml=resource;
            nameList=objects;
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

            View myCustomView = convertView;
            TextView leftText;

            if (myCustomView == null) {
                LayoutInflater layoutInflater = (LayoutInflater) mainActivityContext.getSystemService(Activity.LAYOUT_INFLATER_SERVICE);
                myCustomView = layoutInflater.inflate(xml, parent, false);
                leftText = myCustomView.findViewById(R.id.id_adapter_left);
                myCustomView.setTag(leftText);
            } else {
                leftText = (TextView) myCustomView.getTag();
            }

            leftText.setText(nameList.get(position));

            return myCustomView;

        }
    }
}