package com.example.kidseducationalapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * MathActivity serves as an alternate entry point to the Math section.
 * It reuses the same layout as MathsActivity (activity_maths.xml) and provides
 * staggered entrance animations, bounce effects on clickable elements, and
 * smooth slide transitions.
 */
public class MathActivity extends AppCompatActivity {

    LinearLayout cardNumber, cardTables;
    ImageView btnBack;
    TextView txtMathsTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        setContentView(R.layout.activity_maths);

        btnBack = findViewById(R.id.btnBack);
        txtMathsTitle = findViewById(R.id.txtMathsTitle);
        cardNumber = findViewById(R.id.cardNumber);
        cardTables = findViewById(R.id.cardTables);

        // Staggered entrance animations
        playEntranceAnimations();

        // Back button with bounce animation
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
                startActivity(new Intent(MathActivity.this, NumberActivity.class));
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }, 250);
        });

        // Tables card click with bounce + navigate
        cardTables.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            new Handler().postDelayed(() -> {
                startActivity(new Intent(MathActivity.this, TablesActivity.class));
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }, 250);
        });
    }

    private void playEntranceAnimations() {
        // Initially hide all views
        btnBack.setAlpha(0f);
        btnBack.setTranslationX(-40f);

        txtMathsTitle.setAlpha(0f);
        txtMathsTitle.setScaleX(0.7f);
        txtMathsTitle.setScaleY(0.7f);

        cardNumber.setAlpha(0f);
        cardNumber.setTranslationY(80f);

        cardTables.setAlpha(0f);
        cardTables.setTranslationY(80f);

        // Back button slides in from left
        new Handler().postDelayed(() -> {
            btnBack.animate()
                    .alpha(1f)
                    .translationX(0f)
                    .setDuration(400)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }, 100);

        // Title pops in with overshoot
        new Handler().postDelayed(() -> {
            txtMathsTitle.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(500)
                    .setInterpolator(new OvershootInterpolator(1.2f))
                    .start();
        }, 200);

        // Number card slides up
        new Handler().postDelayed(() -> {
            cardNumber.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(500)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }, 400);

        // Tables card slides up (staggered)
        new Handler().postDelayed(() -> {
            cardTables.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(500)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }, 600);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
