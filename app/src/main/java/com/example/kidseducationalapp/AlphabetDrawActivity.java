package com.example.kidseducationalapp;

import android.content.Intent;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class AlphabetDrawActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    TextToSpeech tts;
    String letter;
    DrawingView drawingView;
    TextView txtBigLetter;
    private static final String TAG = "AlphabetDrawActivity";
    MediaPlayer mediaPlayer;
    MediaPlayer bgMusic;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_alphabet_draw);

        bgMusic = MediaPlayer.create(this, R.raw.bg_music);
        bgMusic.setLooping(true);
        bgMusic.start();

        txtBigLetter = findViewById(R.id.txtBigLetter);
        drawingView = findViewById(R.id.drawingView);

        letter = getIntent().getStringExtra("LETTER");
        if (letter != null && !letter.isEmpty()) {
            txtBigLetter.setText(letter.toUpperCase());
        } else {
            letter = "A";
            txtBigLetter.setText(letter);
        }

        tts = new TextToSpeech(this, this);

        txtBigLetter.setOnClickListener(v -> openLetter((char) (letter.charAt(0) + 1)));

        // Color buttons with bounce
        findViewById(R.id.btnRed).setOnClickListener(v -> {
            applyBounce(v);
            drawingView.setColor(Color.RED);
            speak("Red");
        });

        findViewById(R.id.btnBlue).setOnClickListener(v -> {
            applyBounce(v);
            drawingView.setColor(Color.BLUE);
            speak("Blue");
        });

        findViewById(R.id.btnGreen).setOnClickListener(v -> {
            applyBounce(v);
            drawingView.setColor(Color.GREEN);
            speak("Green");
        });

        findViewById(R.id.btnEraser).setOnClickListener(v -> {
            applyBounce(v);
            drawingView.erase();
        });

        // Navigation with bounce
        findViewById(R.id.btnNext).setOnClickListener(v -> {
            applyBounce(v);
            new Handler(Looper.getMainLooper()).postDelayed(() -> openLetter((char) (letter.charAt(0) + 1)), 200);
        });

        findViewById(R.id.btnPrev).setOnClickListener(v -> {
            applyBounce(v);
            new Handler(Looper.getMainLooper()).postDelayed(() -> openLetter((char) (letter.charAt(0) - 1)), 200);
        });

        // Back button
        ImageView btnBackArrow = findViewById(R.id.btnBackArrow);
        btnBackArrow.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            bounce.setAnimationListener(new Animation.AnimationListener() {
                @Override public void onAnimationStart(Animation animation) {}
                @Override public void onAnimationEnd(Animation animation) {
                    finish();
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                }
                @Override public void onAnimationRepeat(Animation animation) {}
            });
            v.startAnimation(bounce);
        });

        // Staggered entrance animations
        playEntranceAnimations();

        // Slide-in transition
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    private void playEntranceAnimations() {
        LinearLayout topBar = findViewById(R.id.topBar);
        View canvasContainer = findViewById(R.id.canvasContainer);
        LinearLayout toolsCard = findViewById(R.id.toolsCard);
        LinearLayout navBar = findViewById(R.id.navBar);
        ImageView imgPanda = findViewById(R.id.imgPanda);

        // Start invisible
        topBar.setVisibility(View.INVISIBLE);
        canvasContainer.setVisibility(View.INVISIBLE);
        toolsCard.setVisibility(View.INVISIBLE);
        navBar.setVisibility(View.INVISIBLE);

        Handler handler = new Handler(Looper.getMainLooper());

        // 1. Top bar slides down
        handler.postDelayed(() -> {
            topBar.setVisibility(View.VISIBLE);
            Animation fadeInSlideDown = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
            topBar.startAnimation(fadeInSlideDown);
            fadeInSlideDown.setAnimationListener(new Animation.AnimationListener() {
                @Override public void onAnimationStart(Animation animation) {}
                @Override public void onAnimationEnd(Animation animation) {
                    Animation floatUpDown = AnimationUtils.loadAnimation(AlphabetDrawActivity.this, R.anim.float_up_down);
                    imgPanda.startAnimation(floatUpDown);
                }
                @Override public void onAnimationRepeat(Animation animation) {}
            });
        }, 200);

        // 2. Canvas area scales up
        handler.postDelayed(() -> {
            canvasContainer.setVisibility(View.VISIBLE);
            Animation scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            canvasContainer.startAnimation(scaleUp);
        }, 450);

        // 3. Tools card slides up
        handler.postDelayed(() -> {
            toolsCard.setVisibility(View.VISIBLE);
            Animation scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            toolsCard.startAnimation(scaleUp);
        }, 650);

        // 4. Nav bar slides up
        handler.postDelayed(() -> {
            navBar.setVisibility(View.VISIBLE);
            Animation scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            navBar.startAnimation(scaleUp);
        }, 800);
    }

    private void applyBounce(View v) {
        Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
        v.startAnimation(bounce);
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(Locale.US);
            speak("Alphabet " + letter);
        } else {
            Log.e(TAG, "TTS Init Failed");
            Toast.makeText(this, "TTS Initialization Failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void openLetter(char c) {
        if (c < 'A' || c > 'Z') return;

        Intent i = new Intent(this, AlphabetDrawActivity.class);
        i.putExtra("LETTER", String.valueOf(c));
        startActivity(i);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        finish();
    }

    private void speak(String text) {
        if (tts != null && tts.isSpeaking()) {
            tts.stop();
        }
        if (tts != null) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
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
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (bgMusic != null) {
            bgMusic.release();
            bgMusic = null;
        }
        super.onDestroy();
    }
}
