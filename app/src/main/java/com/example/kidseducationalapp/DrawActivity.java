package com.example.kidseducationalapp;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class DrawActivity extends AppCompatActivity {

    MediaPlayer mediaPlayer;
    MediaPlayer bgMusic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drow);

        // Background music
        bgMusic = MediaPlayer.create(this, R.raw.bg_music);
        bgMusic.setLooping(true);
        bgMusic.start();

        // Back button
        ImageView btnBackArrow = findViewById(R.id.btnBackArrow);
        btnBackArrow.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        // Card references
        CardView cardAlphabet = findViewById(R.id.cardAlphabet);
        CardView cardNumber = findViewById(R.id.cardNumber);
        CardView cardShape = findViewById(R.id.cardShape);
        CardView cardFill = findViewById(R.id.cardFill);

        // Card click listeners with bounce + slide transition
        cardAlphabet.setOnClickListener(v -> navigateWithBounce(v, DrowAlphabetActivity.class));
        cardNumber.setOnClickListener(v -> navigateWithBounce(v, NumbersActivity.class));
        cardShape.setOnClickListener(v -> navigateWithBounce(v, ColorsActivity.class));
        cardFill.setOnClickListener(v -> navigateWithBounce(v, FillColorActivity.class));

        // Staggered entrance animations
        playEntranceAnimations(cardAlphabet, cardNumber, cardShape, cardFill);
    }

    private void navigateWithBounce(View view, Class<?> targetActivity) {
        Animation bounceAnim = AnimationUtils.loadAnimation(this, R.anim.bounce);
        view.startAnimation(bounceAnim);
        bounceAnim.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {}

            @Override
            public void onAnimationEnd(Animation animation) {
                Intent intent = new Intent(DrawActivity.this, targetActivity);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {}
        });
    }

    private void playEntranceAnimations(CardView card1, CardView card2, CardView card3, CardView card4) {
        Handler handler = new Handler(Looper.getMainLooper());

        // Top bar slides down
        LinearLayout topBar = findViewById(R.id.topBar);
        Animation fadeInSlideDown = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
        topBar.startAnimation(fadeInSlideDown);

        // Cards staggered entrance
        CardView[] cards = {card1, card2, card3, card4};
        for (CardView card : cards) {
            card.setVisibility(View.INVISIBLE);
        }

        for (int i = 0; i < cards.length; i++) {
            final int index = i;
            handler.postDelayed(() -> {
                cards[index].setVisibility(View.VISIBLE);
                Animation scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
                cards[index].startAnimation(scaleUp);
            }, 200 + (i * 150L));
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (bgMusic != null && bgMusic.isPlaying()) {
            bgMusic.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bgMusic != null) {
            bgMusic.start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (bgMusic != null) {
            bgMusic.release();
            bgMusic = null;
        }
    }
}
