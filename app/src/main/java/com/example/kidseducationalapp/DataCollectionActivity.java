package com.example.kidseducationalapp;



import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import java.io.IOException;

public class DataCollectionActivity extends AppCompatActivity {

    ImageView imageView;
    static Bitmap lastSample;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_collect);

        imageView = findViewById(R.id.imageView);
        LinearLayout topBar = findViewById(R.id.topBar);
        ImageView imgPanda = findViewById(R.id.imgPanda);
        ImageView btnBackArrow = findViewById(R.id.btnBackArrow);
        LinearLayout imageCard = findViewById(R.id.imageCard);
        Button btnUpload = findViewById(R.id.btnUpload);

        // Start views invisible for staggered entrance
        topBar.setVisibility(View.INVISIBLE);
        imageCard.setVisibility(View.INVISIBLE);
        btnUpload.setVisibility(View.INVISIBLE);

        // Load animations
        Animation fadeInSlideDown = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
        Animation floatUpDown = AnimationUtils.loadAnimation(this, R.anim.float_up_down);

        Handler handler = new Handler(Looper.getMainLooper());

        // 1. Top bar slides down
        handler.postDelayed(() -> {
            topBar.setVisibility(View.VISIBLE);
            topBar.startAnimation(fadeInSlideDown);
            fadeInSlideDown.setAnimationListener(new Animation.AnimationListener() {
                @Override public void onAnimationStart(Animation animation) {}
                @Override public void onAnimationEnd(Animation animation) {
                    imgPanda.startAnimation(floatUpDown);
                }
                @Override public void onAnimationRepeat(Animation animation) {}
            });
        }, 200);

        // 2. Image card scales up
        handler.postDelayed(() -> {
            imageCard.setVisibility(View.VISIBLE);
            Animation scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            imageCard.startAnimation(scaleUp);
        }, 550);

        // 3. Upload button slides up
        handler.postDelayed(() -> {
            btnUpload.setVisibility(View.VISIBLE);
            Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in);
            btnUpload.startAnimation(slideUp);
        }, 850);

        // Back button with bounce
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
    }

    public void uploadImage(android.view.View v) {
        // Bounce animation on button click
        Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
        bounce.setAnimationListener(new Animation.AnimationListener() {
            @Override public void onAnimationStart(Animation animation) {}
            @Override public void onAnimationEnd(Animation animation) {
                Intent intent = new Intent(Intent.ACTION_PICK);
                intent.setType("image/*");
                startActivityForResult(intent, 1);
            }
            @Override public void onAnimationRepeat(Animation animation) {}
        });
        v.startAnimation(bounce);
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res == RESULT_OK) {
            Uri uri = data.getData();
            try {
                lastSample = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                imageView.setImageBitmap(lastSample);

                // Pop-in animation when image is loaded
                Animation popIn = AnimationUtils.loadAnimation(this, R.anim.pop_in);
                imageView.startAnimation(popIn);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
