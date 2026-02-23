package com.example.kidseducationalapp;

import android.os.Bundle;
import android.os.Handler;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class NumActivity extends AppCompatActivity {

    TextView txtNumber, txtWord;
    View btnPrev, btnNext;
    ImageView btnPlay, btnBack, imgPanda;

    int index;
    TextToSpeech tts;

    String[] words = new String[100];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_number);

        // Apply slide transition
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

        Toast.makeText(this, "NumActivity opened", Toast.LENGTH_SHORT).show();

        txtNumber = findViewById(R.id.txtBigNumber);
        txtWord = findViewById(R.id.txtWord);
        btnPrev = findViewById(R.id.btnPrev);
        btnNext = findViewById(R.id.btnNext);
        btnPlay = findViewById(R.id.btnPlay);
        btnBack = findViewById(R.id.btnBack);
        imgPanda = findViewById(R.id.imgPanda);

        txtNumber.setClickable(true);
        txtNumber.setFocusable(true);

        index = getIntent().getIntExtra("number_index", 0);

        generateNumbers();

        // Initialize Text To Speech
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US);
                loadNumber();
            }
        });

        // Back button
        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        // Tap on number -> next number + sound
        txtNumber.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            v.startAnimation(bounce);
            index++;
            if (index >= 100) index = 0;
            loadNumber();
        });

        // Play/Replay sound with bounce
        btnPlay.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            v.startAnimation(bounce);
            speak(words[index]);
        });

        // Next with bounce
        btnNext.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            v.startAnimation(bounce);
            index++;
            if (index >= 100) index = 0;
            loadNumber();
        });

        // Previous with bounce
        btnPrev.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            v.startAnimation(bounce);
            index--;
            if (index < 0) index = 99;
            loadNumber();
        });

        // Panda floating animation
        Animation floatAnim = AnimationUtils.loadAnimation(this, R.anim.float_up_down);
        imgPanda.startAnimation(floatAnim);

        // Staggered entrance animations
        runEntranceAnimations();
    }

    private void runEntranceAnimations() {
        View topBar = findViewById(R.id.topBar);
        View numberCard = findViewById(R.id.numberCard);
        View navButtons = findViewById(R.id.navButtons);

        topBar.setAlpha(0f);
        numberCard.setAlpha(0f);
        navButtons.setAlpha(0f);

        Handler handler = new Handler();

        handler.postDelayed(() -> {
            topBar.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
            topBar.startAnimation(anim);
        }, 100);

        handler.postDelayed(() -> {
            numberCard.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            numberCard.startAnimation(anim);
        }, 350);

        handler.postDelayed(() -> {
            navButtons.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in);
            navButtons.startAnimation(anim);
        }, 600);
    }

    private void generateNumbers() {
        for (int i = 0; i < 100; i++) {
            words[i] = numberToWord(i + 1);
        }
    }

    private void loadNumber() {
        txtNumber.setText(String.valueOf(index + 1));
        txtWord.setText(words[index]);

        // Animate number card on change
        Animation scaleAnim = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
        findViewById(R.id.numberCard).startAnimation(scaleAnim);

        speak(words[index]);
    }

    private void speak(String text) {
        if (tts != null) {
            tts.stop();
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
        }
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

    private String numberToWord(int n) {
        String[] ones = {
                "Zero","One","Two","Three","Four","Five","Six","Seven","Eight","Nine",
                "Ten","Eleven","Twelve","Thirteen","Fourteen","Fifteen","Sixteen",
                "Seventeen","Eighteen","Nineteen"
        };

        String[] tens = {
                "", "", "Twenty", "Thirty", "Forty", "Fifty",
                "Sixty", "Seventy", "Eighty", "Ninety"
        };

        if (n < 20) return ones[n];
        if (n < 100)
            return tens[n / 10] + ((n % 10 != 0) ? " " + ones[n % 10] : "");
        return "One Hundred";
    }
}
