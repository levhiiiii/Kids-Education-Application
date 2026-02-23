package com.example.kidseducationalapp;


import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class NumbersActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    NumberAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_numbers);

        findViewById(R.id.btnBack).setOnClickListener(v -> {
            Intent intent = new Intent(this, DrawActivity.class);
            startActivity(intent);
        });

        recyclerView = findViewById(R.id.recyclerNumbers);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        List<String> numbers = new ArrayList<>();
        for (int i = 0; i <= 9; i++) {
            numbers.add(String.valueOf(i));
        }

        adapter = new NumberAdapter(this, numbers);
        recyclerView.setAdapter(adapter);
    }
}

