package com.example.kidseducationalapp;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class AlphabetActivity extends AppCompatActivity {

    String[] tabTitle = {"Alphabets", "Fruits", "Animals"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alphabets);

        // Get views
        LinearLayout topBar = findViewById(R.id.topBar);
        ImageView imgPanda = findViewById(R.id.imgPanda);
        ImageView btnBackArrow = findViewById(R.id.btnBackArrow);
        LinearLayout contentArea = findViewById(R.id.contentArea);

        TabLayout t1 = findViewById(R.id.tabLayout1);
        ViewPager2 pager = findViewById(R.id.viewPager2);

        // Setup ViewPager2 + TabLayout
        pager.setOffscreenPageLimit(3);
        pager.setAdapter(new MyAdapter(getSupportFragmentManager(), getLifecycle()));

        TabLayoutMediator tm = new TabLayoutMediator(t1, pager, true,
                (tab, position) -> tab.setText(tabTitle[position]));
        tm.attach();

        // Start views invisible for staggered entrance animation
        topBar.setVisibility(View.INVISIBLE);
        contentArea.setVisibility(View.INVISIBLE);

        // Load animations
        Animation fadeInSlideDown = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
        Animation floatUpDown = AnimationUtils.loadAnimation(this, R.anim.float_up_down);

        Handler handler = new Handler(Looper.getMainLooper());

        // 1. Top bar slides down
        handler.postDelayed(() -> {
            topBar.setVisibility(View.VISIBLE);
            topBar.startAnimation(fadeInSlideDown);
            fadeInSlideDown.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    imgPanda.startAnimation(floatUpDown);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
        }, 200);

        // 2. Content area (tabs + pager) scales up
        handler.postDelayed(() -> {
            contentArea.setVisibility(View.VISIBLE);
            Animation scaleUpFadeIn = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            contentArea.startAnimation(scaleUpFadeIn);
        }, 550);

        // Back button with bounce + slide animation
        btnBackArrow.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            bounce.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    finish();
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
            v.startAnimation(bounce);
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
