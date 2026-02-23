package com.example.kidseducationalapp;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ShapesActivity extends AppCompatActivity {

    ImageView btnCircle, btnSquare, btnTriangle, btnRectangle, btnDiamond, btnStar;
    MediaPlayer mediaPlayer;
    Animation bounce;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shapes);

        // Back button
        ImageView btnBackArrow = findViewById(R.id.btnBackArrow);
        btnBackArrow.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        // Draw Shape button
        View btnDrawShape = findViewById(R.id.btnDrawShape);
        btnDrawShape.setOnClickListener(v -> {
            Animation bounceAnim = AnimationUtils.loadAnimation(this, R.anim.bounce);
            v.startAnimation(bounceAnim);
            bounceAnim.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    Intent intent = new Intent(ShapesActivity.this, DrawShapeActivity.class);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
        });

        // Shape ImageViews
        btnCircle = findViewById(R.id.btnCircle);
        btnSquare = findViewById(R.id.btnSquare);
        btnTriangle = findViewById(R.id.btnTriangle);
        btnRectangle = findViewById(R.id.btnRectangle);
        btnDiamond = findViewById(R.id.btndiamond);
        btnStar = findViewById(R.id.btnstar);

        bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);

        // Shape click listeners
        btnCircle.setOnClickListener(v ->
                playShape(btnCircle, R.raw.circle, "Circle"));

        btnSquare.setOnClickListener(v ->
                playShape(btnSquare, R.raw.square, "Square"));

        btnTriangle.setOnClickListener(v ->
                playShape(btnTriangle, R.raw.triangle, "Triangle"));

        btnRectangle.setOnClickListener(v ->
                playShape(btnRectangle, R.raw.rectangle, "Rectangle"));

        btnDiamond.setOnClickListener(v ->
                playShape(btnDiamond, R.raw.diamond, "Diamond"));

        btnStar.setOnClickListener(v ->
                playShape(btnStar, R.raw.star, "Star"));

        // Staggered entrance animations
        playEntranceAnimations();
    }

    private void playEntranceAnimations() {
        Handler handler = new Handler(Looper.getMainLooper());

        // Top bar slides down
        LinearLayout topBar = findViewById(R.id.topBar);
        Animation fadeInSlideDown = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
        topBar.startAnimation(fadeInSlideDown);

        // Shape rows staggered pop-in
        LinearLayout row1 = findViewById(R.id.shapeRow1);
        LinearLayout row2 = findViewById(R.id.shapeRow2);
        LinearLayout row3 = findViewById(R.id.shapeRow3);
        View drawBtn = findViewById(R.id.btnDrawShape);

        row1.setVisibility(View.INVISIBLE);
        row2.setVisibility(View.INVISIBLE);
        row3.setVisibility(View.INVISIBLE);
        drawBtn.setVisibility(View.INVISIBLE);

        handler.postDelayed(() -> {
            row1.setVisibility(View.VISIBLE);
            Animation popIn1 = AnimationUtils.loadAnimation(this, R.anim.pop_in);
            row1.startAnimation(popIn1);
        }, 200);

        handler.postDelayed(() -> {
            row2.setVisibility(View.VISIBLE);
            Animation popIn2 = AnimationUtils.loadAnimation(this, R.anim.pop_in);
            row2.startAnimation(popIn2);
        }, 400);

        handler.postDelayed(() -> {
            row3.setVisibility(View.VISIBLE);
            Animation popIn3 = AnimationUtils.loadAnimation(this, R.anim.pop_in);
            row3.startAnimation(popIn3);
        }, 600);

        handler.postDelayed(() -> {
            drawBtn.setVisibility(View.VISIBLE);
            Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in);
            drawBtn.startAnimation(slideUp);
        }, 800);
    }

    private void playShape(ImageView view, int sound, String name) {
        view.startAnimation(bounce);
        Toast.makeText(this, name, Toast.LENGTH_SHORT).show();

        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }

        mediaPlayer = MediaPlayer.create(this, sound);
        if (mediaPlayer != null) {
            mediaPlayer.start();
            mediaPlayer.setOnCompletionListener(mp -> {
                mp.release();
                mediaPlayer = null;
            });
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
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
