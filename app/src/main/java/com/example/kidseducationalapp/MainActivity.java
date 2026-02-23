package com.example.kidseducationalapp;

import android.content.Intent;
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

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextToSpeech textToSpeech;
    private boolean hasSpoken = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Get references to views
        LinearLayout titleContainer = findViewById(R.id.titleContainer);
        LinearLayout speechBubble = findViewById(R.id.speechBubble);
        ImageView imgPanda = findViewById(R.id.imgPanda);
        Button speakButton = findViewById(R.id.speakButton);

        // Start views as invisible for staggered animation
        titleContainer.setVisibility(View.INVISIBLE);
        speechBubble.setVisibility(View.INVISIBLE);
        imgPanda.setVisibility(View.INVISIBLE);
        speakButton.setVisibility(View.INVISIBLE);

        // Load animations
        Animation fadeInSlideDown = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
        Animation popIn = AnimationUtils.loadAnimation(this, R.anim.pop_in);
        Animation slideUpFadeIn = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in);
        Animation floatUpDown = AnimationUtils.loadAnimation(this, R.anim.float_up_down);

        Handler handler = new Handler(Looper.getMainLooper());

        // 1. Title slides down from top
        handler.postDelayed(() -> {
            titleContainer.setVisibility(View.VISIBLE);
            titleContainer.startAnimation(fadeInSlideDown);
        }, 300);

        // 2. Panda pops in
        handler.postDelayed(() -> {
            imgPanda.setVisibility(View.VISIBLE);
            imgPanda.startAnimation(popIn);

            // After pop-in, start continuous floating animation
            popIn.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    imgPanda.startAnimation(floatUpDown);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
        }, 700);

        // 3. Speech bubble fades in above panda
        handler.postDelayed(() -> {
            speechBubble.setVisibility(View.VISIBLE);
            speechBubble.startAnimation(popIn);
        }, 1200);

        // 4. Button slides up from bottom
        handler.postDelayed(() -> {
            speakButton.setVisibility(View.VISIBLE);
            speakButton.startAnimation(slideUpFadeIn);
        }, 1600);

        // Initialize Text-to-Speech
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech.setLanguage(Locale.US);
                textToSpeech.setSpeechRate(0.9f);
                speakWelcome();
            }
        });

        // Button click: bounce animation then navigate
        speakButton.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            bounce.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    textToSpeech.speak("Now Enter your child name",
                            TextToSpeech.QUEUE_ADD, null, "nameId");
                    Intent intent = new Intent(MainActivity.this, NameEntryActivity.class);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
            v.startAnimation(bounce);
        });
    }

    private void speakWelcome() {
        if (textToSpeech != null && !hasSpoken) {
            textToSpeech.speak("Hello Friend! Thank you for downloading me. Please click to continue.",
                    TextToSpeech.QUEUE_FLUSH, null, null);
            hasSpoken = true;
        }
    }

    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }
}
