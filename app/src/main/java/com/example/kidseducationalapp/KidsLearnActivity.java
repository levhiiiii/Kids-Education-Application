package com.example.kidseducationalapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class KidsLearnActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private TextToSpeech tts;
    private String childName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kidslearn);

        // Get child name
        SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        childName = prefs.getString("childName", "Child");

        // Get views
        LinearLayout topBar = findViewById(R.id.topBar);
        ImageView imgPanda = findViewById(R.id.imgPanda);
        ImageView btnBackArrow = findViewById(R.id.btnBackArrow);
        TextView titleView = findViewById(R.id.Title);
        TextView subtitleView = findViewById(R.id.txtSubtitle);
        LinearLayout cardAlpha = findViewById(R.id.cardAlpha);
        LinearLayout row2 = findViewById(R.id.row2);
        LinearLayout row3 = findViewById(R.id.row3);
        LinearLayout cardColor = findViewById(R.id.cardColor);
        LinearLayout cardShape = findViewById(R.id.cardShape);
        LinearLayout cardBodyPart = findViewById(R.id.cardBodyPart);
        LinearLayout cardAnimal = findViewById(R.id.cardAnimal);

        // Set personalized title
        titleView.setText(childName + "'s Learning");
        subtitleView.setText("Pick a topic to explore!");

        // Start views invisible for staggered animation
        topBar.setVisibility(View.INVISIBLE);
        cardAlpha.setVisibility(View.INVISIBLE);
        row2.setVisibility(View.INVISIBLE);
        row3.setVisibility(View.INVISIBLE);

        // Load animations
        Animation fadeInSlideDown = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
        Animation scaleUpFadeIn = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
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

        // 2. Featured card pops in
        handler.postDelayed(() -> {
            cardAlpha.setVisibility(View.VISIBLE);
            cardAlpha.startAnimation(scaleUpFadeIn);
        }, 550);

        // 3. Row 2 scales up
        handler.postDelayed(() -> {
            row2.setVisibility(View.VISIBLE);
            Animation scaleUp2 = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            row2.startAnimation(scaleUp2);
        }, 850);

        // 4. Row 3 scales up
        handler.postDelayed(() -> {
            row3.setVisibility(View.VISIBLE);
            Animation scaleUp3 = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            row3.startAnimation(scaleUp3);
        }, 1100);

        // Initialize TTS
        tts = new TextToSpeech(this, this);

        // Card click listeners with bounce
        setupCardClick(cardAlpha, AlphabetActivity.class);
        setupCardClick(cardColor, BfbActivity.class);
        setupCardClick(cardShape, ShapesActivity.class);
        setupCardClick(cardBodyPart, BodyPartPuzzle.class);
        setupCardClick(cardAnimal, AlphabetActivity.class);

        // Back button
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

    private void setupCardClick(View card, Class<?> targetActivity) {
        card.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            bounce.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    startActivity(new Intent(KidsLearnActivity.this, targetActivity));
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
            v.startAnimation(bounce);
        });
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = tts.setLanguage(Locale.US);
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setSpeechRate(0.9f);
                tts.speak("What would you like to learn today, " + childName + "?",
                        TextToSpeech.QUEUE_FLUSH, null, "welcomeId");
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
