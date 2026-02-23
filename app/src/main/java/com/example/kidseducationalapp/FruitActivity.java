package com.example.kidseducationalapp;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class FruitActivity extends AppCompatActivity {

    String[] fruits = {
            "apple", "banana", "grape", "mango",
            "orange", "blueberry", "raspberry"
    };

    int currentIndex = 0;
    ImageView imageView;
    MediaPlayer mp;
    GestureDetector gestureDetector;
    TextView txtFruitName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fruit);

        // Apply slide transition
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

        imageView = findViewById(R.id.imageView2);
        txtFruitName = findViewById(R.id.txtFruitName);
        Button prevBtn = findViewById(R.id.prevBtn);
        Button nextBtn = findViewById(R.id.nextBtn);
        ImageView btnBack = findViewById(R.id.btnBack);
        ImageView btnSound = findViewById(R.id.btnSound);
        ImageView imgPanda = findViewById(R.id.imgPanda);

        // Get clicked fruit
        String fruit = getIntent().getStringExtra("fruit");

        for (int i = 0; i < fruits.length; i++) {
            if (fruits[i].equals(fruit)) {
                currentIndex = i;
                break;
            }
        }

        loadFruit(currentIndex);

        // Back button
        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        // Sound replay button
        btnSound.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            v.startAnimation(bounce);
            playSound(fruits[currentIndex]);
        });

        // Previous
        prevBtn.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            v.startAnimation(bounce);
            currentIndex--;
            if (currentIndex < 0) currentIndex = fruits.length - 1;
            loadFruit(currentIndex);
        });

        // Next
        nextBtn.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            v.startAnimation(bounce);
            currentIndex++;
            if (currentIndex >= fruits.length) currentIndex = 0;
            loadFruit(currentIndex);
        });

        // Replay sound on image click
        imageView.setOnClickListener(v -> playSound(fruits[currentIndex]));

        // Swipe support
        gestureDetector = new GestureDetector(this,
                new GestureDetector.SimpleOnGestureListener() {

                    @Override
                    public boolean onFling(MotionEvent e1, MotionEvent e2,
                                           float velocityX, float velocityY) {

                        if (e1.getX() > e2.getX()) {
                            currentIndex++;
                            if (currentIndex >= fruits.length) currentIndex = 0;
                        } else {
                            currentIndex--;
                            if (currentIndex < 0) currentIndex = fruits.length - 1;
                        }
                        loadFruit(currentIndex);
                        return true;
                    }
                });

        imageView.setOnTouchListener((v, event) ->
                gestureDetector.onTouchEvent(event));

        // Panda floating animation
        Animation floatAnim = AnimationUtils.loadAnimation(this, R.anim.float_up_down);
        imgPanda.startAnimation(floatAnim);

        // Staggered entrance animations
        runEntranceAnimations();
    }

    private void runEntranceAnimations() {
        View topBar = findViewById(R.id.topBar);
        View fruitLabel = findViewById(R.id.txtFruitName);
        View imageCard = findViewById(R.id.imageCard);
        View btnSound = findViewById(R.id.btnSound);
        View navButtons = findViewById(R.id.navButtons);

        topBar.setAlpha(0f);
        fruitLabel.setAlpha(0f);
        imageCard.setAlpha(0f);
        btnSound.setAlpha(0f);
        navButtons.setAlpha(0f);

        Handler handler = new Handler();

        handler.postDelayed(() -> {
            topBar.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
            topBar.startAnimation(anim);
        }, 100);

        handler.postDelayed(() -> {
            fruitLabel.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
            fruitLabel.startAnimation(anim);
        }, 250);

        handler.postDelayed(() -> {
            imageCard.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            imageCard.startAnimation(anim);
        }, 400);

        handler.postDelayed(() -> {
            btnSound.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            btnSound.startAnimation(anim);
        }, 550);

        handler.postDelayed(() -> {
            navButtons.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in);
            navButtons.startAnimation(anim);
        }, 700);
    }

    // Load image + sound
    private void loadFruit(int index) {
        String name = fruits[index];

        int imgId = getResources().getIdentifier(
                name, "drawable", getPackageName());
        imageView.setImageResource(imgId);
        txtFruitName.setText(name.substring(0, 1).toUpperCase() + name.substring(1));

        // Animate image card on change
        Animation scaleAnim = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
        findViewById(R.id.imageCard).startAnimation(scaleAnim);

        playSound(name);
        Toast.makeText(this, name.toUpperCase(), Toast.LENGTH_SHORT).show();
    }

    // Sound handler
    private void playSound(String name) {
        if (mp != null) mp.release();

        int soundId = getResources().getIdentifier(
                name, "raw", getPackageName());

        if (soundId != 0) {
            mp = MediaPlayer.create(this, soundId);
            mp.start();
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
        if (mp != null) {
            mp.release();
            mp = null;
        }
    }
}
