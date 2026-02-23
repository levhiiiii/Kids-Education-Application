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
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class HomeActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private TextView welcomeTextView;
    private TextToSpeech tts;
    private String childName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Get child name
        SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
        childName = prefs.getString("childName", "Child");

        // Get views
        LinearLayout welcomeSection = findViewById(R.id.welcomeSection);
        ImageView imgPanda = findViewById(R.id.imgPanda);
        welcomeTextView = findViewById(R.id.textViewTitle);
        TextView subtitleView = findViewById(R.id.textViewSubtitle);
        LinearLayout row1 = findViewById(R.id.row1);
        LinearLayout row2 = findViewById(R.id.row2);
        LinearLayout cardKidsLearn = findViewById(R.id.cardKidsLearn);
        LinearLayout cardDraw = findViewById(R.id.cardDraw);
        LinearLayout cardScanning = findViewById(R.id.cardScanning);
        LinearLayout cardVideos = findViewById(R.id.cardVideos);
        Button btnBack = findViewById(R.id.btnBack);

        // Set personalized welcome
        welcomeTextView.setText("Hi " + childName + "!");
        subtitleView.setText("What do you want to learn today?");

        // Start views invisible for staggered animation
        welcomeSection.setVisibility(View.INVISIBLE);
        row1.setVisibility(View.INVISIBLE);
        row2.setVisibility(View.INVISIBLE);
        btnBack.setVisibility(View.INVISIBLE);

        // Load animations
        Animation fadeInSlideDown = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
        Animation slideUpFadeIn = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in);
        Animation scaleUpFadeIn = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
        Animation floatUpDown = AnimationUtils.loadAnimation(this, R.anim.float_up_down);

        Handler handler = new Handler(Looper.getMainLooper());

        // 1. Welcome section slides down
        handler.postDelayed(() -> {
            welcomeSection.setVisibility(View.VISIBLE);
            welcomeSection.startAnimation(fadeInSlideDown);
            // Panda floats after entrance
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

        // 2. Row 1 cards scale up
        handler.postDelayed(() -> {
            row1.setVisibility(View.VISIBLE);
            row1.startAnimation(scaleUpFadeIn);
        }, 600);

        // 3. Row 2 cards scale up
        handler.postDelayed(() -> {
            row2.setVisibility(View.VISIBLE);
            Animation scaleUp2 = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            row2.startAnimation(scaleUp2);
        }, 900);

        // 4. Back button slides up
        handler.postDelayed(() -> {
            btnBack.setVisibility(View.VISIBLE);
            btnBack.startAnimation(slideUpFadeIn);
        }, 1200);

        // Initialize TTS
        tts = new TextToSpeech(this, this);

        // Card click listeners with bounce animation
        setupCardClick(cardKidsLearn, KidsLearnActivity.class);
        setupCardClick(cardDraw, DrawActivity.class);
        setupCardClick(cardScanning, VoiceAssistant.class);
        setupCardClick(cardVideos, MathsActivity.class);

        // Back button
        btnBack.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            bounce.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    startActivity(new Intent(HomeActivity.this, NameEntryActivity.class));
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
                    Intent intent = new Intent(HomeActivity.this, targetActivity);
                    startActivity(intent);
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
                speakWelcome();
            }
        }
    }

    private void speakWelcome() {
        String text = "Hi " + childName + "! What do you want to learn today?";
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "welcomeId");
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
