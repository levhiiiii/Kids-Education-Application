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
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class NameEntryActivity extends AppCompatActivity {

    private TextToSpeech tts;
    private boolean hasSpoken = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_name_entry);

        // Get references
        ImageView imgPanda = findViewById(R.id.imgPanda);
        LinearLayout speechBubble = findViewById(R.id.speechBubble);
        LinearLayout nameCard = findViewById(R.id.nameCard);
        EditText editName = findViewById(R.id.editName);
        Button buttonStart = findViewById(R.id.buttonStart);

        // Start views invisible for staggered entrance
        imgPanda.setVisibility(View.INVISIBLE);
        speechBubble.setVisibility(View.INVISIBLE);
        nameCard.setVisibility(View.INVISIBLE);

        // Load animations
        Animation popIn = AnimationUtils.loadAnimation(this, R.anim.pop_in);
        Animation fadeInSlideDown = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
        Animation scaleUpFadeIn = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
        Animation floatUpDown = AnimationUtils.loadAnimation(this, R.anim.float_up_down);

        Handler handler = new Handler(Looper.getMainLooper());

        // 1. Panda slides down from top
        handler.postDelayed(() -> {
            imgPanda.setVisibility(View.VISIBLE);
            imgPanda.startAnimation(fadeInSlideDown);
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

        // 2. Speech bubble pops in
        handler.postDelayed(() -> {
            speechBubble.setVisibility(View.VISIBLE);
            speechBubble.startAnimation(popIn);
        }, 700);

        // 3. Name card scales up
        handler.postDelayed(() -> {
            nameCard.setVisibility(View.VISIBLE);
            nameCard.startAnimation(scaleUpFadeIn);
        }, 1100);

        // Initialize TTS
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US);
                tts.setSpeechRate(0.9f);
                speakPrompt();
            }
        });

        // Button click with bounce + navigate
        buttonStart.setOnClickListener(v -> {
            String childName = editName.getText().toString().trim();
            if (childName.isEmpty()) {
                // Shake the input field to indicate error
                Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
                editName.startAnimation(shake);
                Toast.makeText(this, "Please enter your name!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save name
            SharedPreferences prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE);
            prefs.edit().putString("childName", childName).apply();

            // Bounce then navigate
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            bounce.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    if (tts != null) {
                        tts.speak("Welcome " + childName + "! Let's start learning!",
                                TextToSpeech.QUEUE_FLUSH, null, "welcomeId");
                    }
                    Intent intent = new Intent(NameEntryActivity.this, HomeActivity.class);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    finish();
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
            v.startAnimation(bounce);
        });
    }

    private void speakPrompt() {
        if (tts != null && !hasSpoken) {
            tts.speak("Please enter your name so we can start learning together!",
                    TextToSpeech.QUEUE_FLUSH, null, null);
            hasSpoken = true;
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
