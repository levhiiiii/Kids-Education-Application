package com.example.kidseducationalapp;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class BfbActivity extends AppCompatActivity {

    String[] tabTitle = {"Flowers", "Birds", "Body Parts"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bfb);

        TabLayout t1 = findViewById(R.id.tabLayout);
        ViewPager2 pager = findViewById(R.id.viewPager2);

        pager.setAdapter(new MyAdapter1(getSupportFragmentManager(), getLifecycle()));

        new TabLayoutMediator(t1, pager,
                (tab, position) -> tab.setText(tabTitle[position])
        ).attach();

        // Set the selected tab based on intent extra
        int tabToOpen = getIntent().getIntExtra("tab", 0); // default = 0
        pager.setCurrentItem(tabToOpen, false);
    }
}
