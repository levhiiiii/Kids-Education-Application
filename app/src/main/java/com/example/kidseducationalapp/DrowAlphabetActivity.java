package com.example.kidseducationalapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class DrowAlphabetActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.drow_alphabet);

        // Back button with bounce + slide transition
        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            bounce.setAnimationListener(new Animation.AnimationListener() {
                @Override public void onAnimationStart(Animation animation) {}
                @Override public void onAnimationEnd(Animation animation) {
                    Intent intent = new Intent(DrowAlphabetActivity.this, DrawActivity.class);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                    finish();
                }
                @Override public void onAnimationRepeat(Animation animation) {}
            });
            v.startAnimation(bounce);
        });

        RecyclerView recyclerView = findViewById(R.id.rvAlphabet);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
            recyclerView.setHasFixedSize(true);
            recyclerView.setAdapter(new AlphabetAdapter());
        } else {
            android.util.Log.e("DrowAlphabetActivity", "RecyclerView not found in layout");
        }

        // Staggered entrance animations
        playEntranceAnimations();

        // Slide-in transition
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    private void playEntranceAnimations() {
        LinearLayout topBar = findViewById(R.id.topBar);
        LinearLayout contentCard = findViewById(R.id.contentCard);
        ImageView imgPanda = findViewById(R.id.imgPanda);

        // Start invisible
        topBar.setVisibility(View.INVISIBLE);
        contentCard.setVisibility(View.INVISIBLE);

        Handler handler = new Handler(Looper.getMainLooper());

        // 1. Top bar slides down
        handler.postDelayed(() -> {
            topBar.setVisibility(View.VISIBLE);
            Animation fadeInSlideDown = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
            topBar.startAnimation(fadeInSlideDown);
            fadeInSlideDown.setAnimationListener(new Animation.AnimationListener() {
                @Override public void onAnimationStart(Animation animation) {}
                @Override public void onAnimationEnd(Animation animation) {
                    Animation floatUpDown = AnimationUtils.loadAnimation(DrowAlphabetActivity.this, R.anim.float_up_down);
                    imgPanda.startAnimation(floatUpDown);
                }
                @Override public void onAnimationRepeat(Animation animation) {}
            });
        }, 200);

        // 2. Content card scales up
        handler.postDelayed(() -> {
            contentCard.setVisibility(View.VISIBLE);
            Animation scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            contentCard.startAnimation(scaleUp);
        }, 550);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
