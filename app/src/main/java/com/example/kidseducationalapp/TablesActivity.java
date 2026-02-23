package com.example.kidseducationalapp;

import android.os.Bundle;
import android.os.Handler;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Locale;

public class TablesActivity extends AppCompatActivity {

    TextView txtLine;
    ImageButton btnPlayPause;
    EditText editTableNumber;
    Button btnGo, btnNext, btnPrevious;
    ImageView btnBackTables;
    View inputSection, displaySection, navSection;
    TextView txtTablesTitle;

    TextToSpeech tts;
    int tableNumber;
    int step = 1;
    boolean isPlaying = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tables);

        txtLine = findViewById(R.id.txtTableLine);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        editTableNumber = findViewById(R.id.editTableNumber);
        btnGo = findViewById(R.id.btnGo);
        btnNext = findViewById(R.id.btnNext);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnBackTables = findViewById(R.id.btnBackTables);
        inputSection = findViewById(R.id.inputSection);
        displaySection = findViewById(R.id.displaySection);
        navSection = findViewById(R.id.navSection);
        txtTablesTitle = findViewById(R.id.txtTablesTitle);

        tableNumber = getIntent().getIntExtra("Enter table number", 1);
        editTableNumber.setText(String.valueOf(tableNumber));

        // Play entrance animations
        playEntranceAnimations();

        // Initialize TTS
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US);
                tts.setSpeechRate(0.6f);
                speakNext();
            } else {
                Toast.makeText(this, "TTS not available!", Toast.LENGTH_SHORT).show();
            }
        });

        // Back button
        btnBackTables.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            new Handler().postDelayed(() -> {
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            }, 200);
        });

        // Play/Pause
        btnPlayPause.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            if (isPlaying) pause();
            else play();
        });

        // Go button
        btnGo.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            String input = editTableNumber.getText().toString().trim();
            if (!input.isEmpty()) {
                tableNumber = Integer.parseInt(input);
                step = 1;
                speakNext();
            }
        });

        // Next table
        btnNext.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            tableNumber++;
            editTableNumber.setText(String.valueOf(tableNumber));
            step = 1;
            speakNext();
        });

        // Previous table
        btnPrevious.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            if (tableNumber > 1) tableNumber--;
            editTableNumber.setText(String.valueOf(tableNumber));
            step = 1;
            speakNext();
        });
    }

    private void playEntranceAnimations() {
        // Initially hide all animated views
        btnBackTables.setAlpha(0f);
        txtTablesTitle.setAlpha(0f);
        inputSection.setAlpha(0f);
        displaySection.setAlpha(0f);
        btnPlayPause.setAlpha(0f);
        navSection.setAlpha(0f);

        // Back button
        Animation fadeSlideDown = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
        new Handler().postDelayed(() -> {
            btnBackTables.setAlpha(1f);
            btnBackTables.startAnimation(fadeSlideDown);
        }, 100);

        // Title pops in
        Animation popIn = AnimationUtils.loadAnimation(this, R.anim.pop_in);
        new Handler().postDelayed(() -> {
            txtTablesTitle.setAlpha(1f);
            txtTablesTitle.startAnimation(popIn);
        }, 200);

        // Input section slides up
        Animation slideUp1 = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in);
        new Handler().postDelayed(() -> {
            inputSection.setAlpha(1f);
            inputSection.startAnimation(slideUp1);
        }, 350);

        // Display section scales in
        Animation scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
        new Handler().postDelayed(() -> {
            displaySection.setAlpha(1f);
            displaySection.startAnimation(scaleUp);
        }, 500);

        // Play/Pause button pops in
        Animation popIn2 = AnimationUtils.loadAnimation(this, R.anim.pop_in);
        new Handler().postDelayed(() -> {
            btnPlayPause.setAlpha(1f);
            btnPlayPause.startAnimation(popIn2);
        }, 650);

        // Nav buttons slide up
        Animation slideUp2 = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in);
        new Handler().postDelayed(() -> {
            navSection.setAlpha(1f);
            navSection.startAnimation(slideUp2);
        }, 800);
    }

    private void speakNext() {
        if (!isPlaying || step > 10) return;

        String line = tableNumber + " \u00d7 " + step + " = " + (tableNumber * step);
        txtLine.setText(line);

        HashMap<String, String> params = new HashMap<>();
        params.put(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, String.valueOf(step));

        tts.speak(tableNumber + " times " + step + " equals " + (tableNumber * step),
                TextToSpeech.QUEUE_FLUSH, params);

        tts.setOnUtteranceCompletedListener(utteranceId -> runOnUiThread(() -> {
            step++;
            if (isPlaying && step <= 10) speakNext();
        }));
    }

    private void play() {
        isPlaying = true;
        btnPlayPause.setImageResource(android.R.drawable.ic_media_pause);
        if (step > 10) step = 1;
        speakNext();
    }

    private void pause() {
        isPlaying = false;
        if (tts != null) tts.stop();
        btnPlayPause.setImageResource(android.R.drawable.ic_media_play);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}
