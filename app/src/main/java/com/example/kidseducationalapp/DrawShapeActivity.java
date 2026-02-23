package com.example.kidseducationalapp;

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
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DrawShapeActivity extends AppCompatActivity {

    DrawingView drawingView;
    int shapeIndex = 0;

    int[] shapes = {
            R.drawable.dotted_circle,
            R.drawable.dotted_square,
            R.drawable.dotted_triangle
    };

    int[] voices = {
            R.raw.trace_circle,
            R.raw.trace_square,
            R.raw.trace_triangle
    };

    MediaPlayer mediaPlayer;
    MediaPlayer bgMusic;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drow_shape);

        bgMusic = MediaPlayer.create(this, R.raw.bg_music);
        bgMusic.setLooping(true);
        bgMusic.start();

        drawingView = findViewById(R.id.drawingView);

        // Color buttons with bounce
        findViewById(R.id.btnRed).setOnClickListener(v -> {
            applyBounce(v);
            drawingView.setColor(0xFFFF0000);
        });
        findViewById(R.id.btnBlue).setOnClickListener(v -> {
            applyBounce(v);
            drawingView.setColor(0xFF0000FF);
        });
        findViewById(R.id.btnGreen).setOnClickListener(v -> {
            applyBounce(v);
            drawingView.setColor(0xFF00FF00);
        });

        // Erase button with bounce
        Button btnErase = findViewById(R.id.btnErase);
        btnErase.setOnClickListener(v -> {
            applyBounce(v);
            drawingView.clear();
        });

        // Change shape button with bounce
        Button btnChangeShape = findViewById(R.id.btnChangeShape);
        btnChangeShape.setOnClickListener(v -> {
            applyBounce(v);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                shapeIndex = (shapeIndex + 1) % shapes.length;
                drawingView.setBackgroundResource(shapes[shapeIndex]);
                drawingView.clear();
                playVoice();
            }, 200);
        });

        if (drawingView.isTracingComplete()) {
            Toast.makeText(this, "Excellent Tracing!", Toast.LENGTH_LONG).show();
        }

        playVoice();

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
                    Animation floatUpDown = AnimationUtils.loadAnimation(DrawShapeActivity.this, R.anim.float_up_down);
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
        }, 650);

        // 4. Nav bar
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

    private void playVoice() {
        if (mediaPlayer != null) mediaPlayer.release();
        mediaPlayer = MediaPlayer.create(this, voices[shapeIndex]);
        mediaPlayer.start();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (bgMusic != null) bgMusic.pause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bgMusic != null) bgMusic.start();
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
