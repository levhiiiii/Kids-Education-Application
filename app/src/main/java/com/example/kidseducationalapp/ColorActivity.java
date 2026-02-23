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

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class ColorActivity extends AppCompatActivity
        implements TextToSpeech.OnInitListener {

    ImageView imgColor;
    TextView txtColorName;
    TextToSpeech tts;

    String[] colorNames = {
            "Red","Blue","Green","Yellow",
            "Oranges","Pink","Purple","Brown",
            "Black","White","Gray","Cyan"
    };

    int[] colorImages = {
            R.drawable.red,
            R.drawable.blue,
            R.drawable.green,
            R.drawable.yellow,
            R.drawable.orange,
            R.drawable.pink,
            R.drawable.purple,
            R.drawable.brown,
            R.drawable.black,
            R.drawable.white,
            R.drawable.gray,
            R.drawable.cyan
    };

    int index = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_color);

        // Apply slide transition
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

        imgColor = findViewById(R.id.imgColor);
        txtColorName = findViewById(R.id.txtColorName);

        ImageView btnBack = findViewById(R.id.btnBack);
        ImageView imgPanda = findViewById(R.id.imgPanda);
        ImageView btnReplay = findViewById(R.id.btnReplay);
        Button btnPrev = findViewById(R.id.btnPrev);
        Button btnNext = findViewById(R.id.btnNext);

        index = getIntent().getIntExtra("INDEX", 0);

        tts = new TextToSpeech(this, this);

        showColor();

        // Back button
        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        // Next button with bounce
        btnNext.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            v.startAnimation(bounce);
            if (index < colorNames.length - 1) index++;
            showColor();
        });

        // Previous button with bounce
        btnPrev.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            v.startAnimation(bounce);
            if (index > 0) index--;
            showColor();
        });

        // Replay button with bounce
        btnReplay.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            v.startAnimation(bounce);
            speakColor();
        });

        // Panda floating animation
        Animation floatAnim = AnimationUtils.loadAnimation(this, R.anim.float_up_down);
        imgPanda.startAnimation(floatAnim);

        // Staggered entrance animations
        runEntranceAnimations();
    }

    private void runEntranceAnimations() {
        View topBar = findViewById(R.id.topBar);
        View colorLabel = findViewById(R.id.txtColorName);
        View imageCard = findViewById(R.id.imageCard);
        View navButtons = findViewById(R.id.navButtons);

        topBar.setAlpha(0f);
        colorLabel.setAlpha(0f);
        imageCard.setAlpha(0f);
        navButtons.setAlpha(0f);

        Handler handler = new Handler();

        handler.postDelayed(() -> {
            topBar.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
            topBar.startAnimation(anim);
        }, 100);

        handler.postDelayed(() -> {
            colorLabel.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
            colorLabel.startAnimation(anim);
        }, 250);

        handler.postDelayed(() -> {
            imageCard.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            imageCard.startAnimation(anim);
        }, 400);

        handler.postDelayed(() -> {
            navButtons.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in);
            navButtons.startAnimation(anim);
        }, 600);
    }

    private void showColor() {
        imgColor.setImageResource(colorImages[index]);
        txtColorName.setText(colorNames[index]);

        // Animate image card on change
        Animation scaleAnim = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
        findViewById(R.id.imageCard).startAnimation(scaleAnim);

        speakColor();
    }

    private void speakColor() {
        if (tts != null) {
            tts.speak(colorNames[index],
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    null);
        }
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(Locale.US);
            speakColor();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.shutdown();
        }
        super.onDestroy();
    }
}
