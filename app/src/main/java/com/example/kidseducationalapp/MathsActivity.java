package com.example.kidseducationalapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MathsActivity extends AppCompatActivity {

    LinearLayout cardNumber, cardTables;
    ImageView btnBack;
    TextView txtMathsTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maths);

        btnBack = findViewById(R.id.btnBack);
        txtMathsTitle = findViewById(R.id.txtMathsTitle);
        cardNumber = findViewById(R.id.cardNumber);
        cardTables = findViewById(R.id.cardTables);

        // Staggered entrance animations
        playEntranceAnimations();

        // Back button
        btnBack.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            new Handler().postDelayed(() -> {
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }, 200);
        });

        // Number card click with bounce + navigate
        cardNumber.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            new Handler().postDelayed(() -> {
                startActivity(new Intent(MathsActivity.this, NumberActivity.class));
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }, 250);
        });

        // Tables card click with bounce + navigate
        cardTables.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            new Handler().postDelayed(() -> {
                startActivity(new Intent(MathsActivity.this, TablesActivity.class));
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }, 250);
        });
    }

    private void playEntranceAnimations() {
        // Initially hide all views
        btnBack.setAlpha(0f);
        txtMathsTitle.setAlpha(0f);
        cardNumber.setAlpha(0f);
        cardTables.setAlpha(0f);

        // Back button fades in
        Animation fadeSlideDown = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
        new Handler().postDelayed(() -> {
            btnBack.setAlpha(1f);
            btnBack.startAnimation(fadeSlideDown);
        }, 100);

        // Title pops in
        Animation popIn = AnimationUtils.loadAnimation(this, R.anim.pop_in);
        new Handler().postDelayed(() -> {
            txtMathsTitle.setAlpha(1f);
            txtMathsTitle.startAnimation(popIn);
        }, 200);

        // Number card slides up
        Animation slideUp1 = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in);
        new Handler().postDelayed(() -> {
            cardNumber.setAlpha(1f);
            cardNumber.startAnimation(slideUp1);
        }, 400);

        // Tables card slides up (staggered)
        Animation slideUp2 = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in);
        new Handler().postDelayed(() -> {
            cardTables.setAlpha(1f);
            cardTables.startAnimation(slideUp2);
        }, 600);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
