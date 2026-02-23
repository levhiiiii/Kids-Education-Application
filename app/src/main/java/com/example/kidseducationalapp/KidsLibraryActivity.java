package com.example.kidseducationalapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class KidsLibraryActivity extends AppCompatActivity {

    LinearLayout cardABC, cardMath, cardRhymes;
    LinearLayout cardAnimals, cardColors, cardShapes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kidslibrary);

        // Back button
        ImageView btnBackArrow = findViewById(R.id.btnBackArrow);
        btnBackArrow.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        // Connect Cards
        cardABC = findViewById(R.id.cardABC);
        cardMath = findViewById(R.id.cardMath);
        cardRhymes = findViewById(R.id.cardRhymes);

        // New Cards
        cardAnimals = findViewById(R.id.cardAnimals);
        cardColors = findViewById(R.id.cardColors);
        cardShapes = findViewById(R.id.cardShapes);

        // Staggered entrance animations
        View topBar = findViewById(R.id.topBar);
        View[] cards = { cardABC, cardMath, cardRhymes, cardAnimals, cardColors, cardShapes };

        topBar.setAlpha(0f);
        for (View card : cards) {
            card.setAlpha(0f);
        }

        new Handler().postDelayed(() -> {
            topBar.setAlpha(1f);
            topBar.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down));
        }, 100);

        int baseDelay = 200;
        for (int i = 0; i < cards.length; i++) {
            final int index = i;
            new Handler().postDelayed(() -> {
                cards[index].setAlpha(1f);
                cards[index].startAnimation(AnimationUtils.loadAnimation(this, R.anim.pop_in));
            }, baseDelay + (i * 120));
        }

        // ABC - with bounce + slide transition
        cardABC.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            new Handler().postDelayed(() -> openCategory("ABC"), 200);
        });

        // Math
        cardMath.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            new Handler().postDelayed(() -> openCategory("MATH"), 200);
        });

        // Rhymes
        cardRhymes.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            new Handler().postDelayed(() -> openCategory("RHYME"), 200);
        });

        // Animals
        cardAnimals.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            new Handler().postDelayed(() -> openCategory("ANIMALS"), 200);
        });

        // Colors
        cardColors.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            new Handler().postDelayed(() -> openCategory("COLORS"), 200);
        });

        // Shapes
        cardShapes.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            new Handler().postDelayed(() -> openCategory("SHAPES"), 200);
        });
    }

    private void openCategory(String category) {
        Intent intent = new Intent(KidsLibraryActivity.this, VideoListActivity.class);
        intent.putExtra("category", category);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
