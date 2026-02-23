package com.example.kidseducationalapp;

import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class DrawNumberActivity extends AppCompatActivity {

    DrawingView drawView;
    TextView txtNumber;
    TextView txtEraserSize;
    MediaPlayer mediaPlayer;
    int currentNumber;

    // Optional number sounds (add files in res/raw)
    int[] numberSounds = {
            // R.raw.zero, R.raw.one, ..., R.raw.nine
    };

    boolean eraserMode = false; // track eraser state

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_draw_number);

        drawView = findViewById(R.id.drawView);
        txtNumber = findViewById(R.id.txtNumber);
        txtEraserSize = findViewById(R.id.txtEraserSize); // TextView to show eraser size

        currentNumber = getIntent().getIntExtra("NUMBER", 0);
        updateNumber();

        // Color buttons with bounce
        findViewById(R.id.btnRed).setOnClickListener(v -> {
            applyBounce(v);
            eraserMode = false;
            drawView.setColor(Color.RED);
        });

        findViewById(R.id.btnBlue).setOnClickListener(v -> {
            applyBounce(v);
            eraserMode = false;
            drawView.setColor(Color.BLUE);
        });

        findViewById(R.id.btnGreen).setOnClickListener(v -> {
            applyBounce(v);
            eraserMode = false;
            drawView.setColor(Color.GREEN);
        });

        // Eraser button
        Button btnEraser = findViewById(R.id.btnEraser);
        btnEraser.setOnClickListener(v -> {
            applyBounce(v);
            eraserMode = true;
            drawView.erase();
            txtEraserSize.setText("Eraser: " + (int) drawView.getEraserSize());
        });

        // Eraser size increase/decrease buttons
        Button btnEraserPlus = findViewById(R.id.btnEraserPlus);
        Button btnEraserMinus = findViewById(R.id.btnEraserMinus);

        btnEraserPlus.setOnClickListener(v -> {
            applyBounce(v);
            drawView.increaseEraserSize();
            txtEraserSize.setText("Eraser: " + (int) drawView.getEraserSize());
        });

        btnEraserMinus.setOnClickListener(v -> {
            applyBounce(v);
            drawView.decreaseEraserSize();
            txtEraserSize.setText("Eraser: " + (int) drawView.getEraserSize());
        });

        // Number navigation with bounce
        findViewById(R.id.btnPrev).setOnClickListener(v -> {
            applyBounce(v);
            new Handler(Looper.getMainLooper()).postDelayed(() -> changeNumber(-1), 200);
        });
        findViewById(R.id.btnNext).setOnClickListener(v -> {
            applyBounce(v);
            new Handler(Looper.getMainLooper()).postDelayed(() -> changeNumber(1), 200);
        });

        // Brush / eraser size SeekBar
        SeekBar seekBrush = findViewById(R.id.seekBrush);
        seekBrush.setProgress(20);
        seekBrush.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!eraserMode) {
                    drawView.setBrushSize(progress + 10); // brush size
                } else {
                    drawView.setBrushSize(progress + 10); // affects eraser too
                    txtEraserSize.setText("Eraser: " + (int) drawView.getEraserSize());
                }
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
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
        LinearLayout brushCard = findViewById(R.id.brushCard);
        LinearLayout navBar = findViewById(R.id.navBar);
        ImageView imgPanda = findViewById(R.id.imgPanda);

        // Start invisible
        topBar.setVisibility(View.INVISIBLE);
        canvasContainer.setVisibility(View.INVISIBLE);
        toolsCard.setVisibility(View.INVISIBLE);
        brushCard.setVisibility(View.INVISIBLE);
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
                    Animation floatUpDown = AnimationUtils.loadAnimation(DrawNumberActivity.this, R.anim.float_up_down);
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

        // 3. Tools card
        handler.postDelayed(() -> {
            toolsCard.setVisibility(View.VISIBLE);
            Animation scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            toolsCard.startAnimation(scaleUp);
        }, 600);

        // 4. Brush card
        handler.postDelayed(() -> {
            brushCard.setVisibility(View.VISIBLE);
            Animation scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            brushCard.startAnimation(scaleUp);
        }, 750);

        // 5. Nav bar
        handler.postDelayed(() -> {
            navBar.setVisibility(View.VISIBLE);
            Animation scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            navBar.startAnimation(scaleUp);
        }, 900);
    }

    private void applyBounce(View v) {
        Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
        v.startAnimation(bounce);
    }

    private void changeNumber(int value) {
        currentNumber += value;
        if (currentNumber < 0) currentNumber = 0;
        if (currentNumber > 9) currentNumber = 9;

        updateNumber();
        drawView.clear();
    }

    private void updateNumber() {
        txtNumber.setText(String.valueOf(currentNumber));
        playSound();
    }

    // Safe sound method
    private void playSound() {
        if (numberSounds.length == 0) return;

        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }

        mediaPlayer = MediaPlayer.create(this, numberSounds[currentNumber]);
        if (mediaPlayer != null) {
            mediaPlayer.start();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
