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

public class Flower extends AppCompatActivity {

    private String[] images = {
            "rose", "lotus", "sunflower", "lily", "tulip",
            "orchidsflower", "marigold", "jasmine", "hibiscus", "dhalia",
            "rose1", "lotus", "sunflower", "lily", "tulip",
            "orchidsflower", "marigold", "jasmine", "hibiscus", "dhalia"
    };

    private int currentIndex = 0;
    private ImageView iv;
    private MediaPlayer mp;
    private TextView txtFlowerName;

    private GestureDetector gestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flower);

        // Apply slide transition
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

        iv = findViewById(R.id.imageView1);
        txtFlowerName = findViewById(R.id.txtFlowerName);

        String name = getIntent().getStringExtra("name");
        if (name == null) name = images[0];
        name = name.toLowerCase();

        loadImageAndSound(name);

        Button btnPrevious = findViewById(R.id.prevBtn1);
        Button btnNext = findViewById(R.id.nextBtn2);
        ImageView btnBack = findViewById(R.id.btnBack);
        ImageView btnSound = findViewById(R.id.btnSound);
        ImageView imgPanda = findViewById(R.id.imgPanda);

        for (int i = 0; i < images.length; i++) {
            if (images[i].equals(name)) {
                currentIndex = i;
                break;
            }
        }

        // Back button
        btnBack.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        // Sound replay button
        btnSound.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            v.startAnimation(bounce);
            loadImageAndSound(images[currentIndex]);
        });

        // Previous
        btnPrevious.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            v.startAnimation(bounce);
            currentIndex--;
            if (currentIndex < 0) currentIndex = images.length - 1;
            loadLetter(currentIndex);
        });

        // Next
        btnNext.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            v.startAnimation(bounce);
            currentIndex++;
            if (currentIndex >= images.length) currentIndex = 0;
            loadLetter(currentIndex);
        });

        // Replay sound on image tap
        iv.setOnClickListener(v ->
                loadImageAndSound(images[currentIndex])
        );

        // Swipe left/right
        gestureDetector = new GestureDetector(this,
                new GestureDetector.SimpleOnGestureListener() {

                    @Override
                    public boolean onFling(MotionEvent e1, MotionEvent e2,
                                           float velocityX, float velocityY) {

                        if (e1.getX() > e2.getX()) {
                            currentIndex++;
                            if (currentIndex >= images.length)
                                currentIndex = 0;
                        } else {
                            currentIndex--;
                            if (currentIndex < 0)
                                currentIndex = images.length - 1;
                        }

                        loadLetter(currentIndex);
                        return true;
                    }
                });

        iv.setOnTouchListener((v, event) ->
                gestureDetector.onTouchEvent(event));

        // Panda floating animation
        Animation floatAnim = AnimationUtils.loadAnimation(this, R.anim.float_up_down);
        imgPanda.startAnimation(floatAnim);

        // Staggered entrance animations
        runEntranceAnimations();
    }

    private void runEntranceAnimations() {
        View topBar = findViewById(R.id.topBar);
        View flowerLabel = findViewById(R.id.txtFlowerName);
        View imageCard = findViewById(R.id.imageCard);
        View btnSound = findViewById(R.id.btnSound);
        View navButtons = findViewById(R.id.navButtons);

        topBar.setAlpha(0f);
        flowerLabel.setAlpha(0f);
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
            flowerLabel.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
            flowerLabel.startAnimation(anim);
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

    private void loadLetter(int index) {
        loadImageAndSound(images[index]);
    }

    private void loadImageAndSound(String name) {

        int iid = getResources().getIdentifier(name, "drawable", getPackageName());
        if (iid != 0) iv.setImageResource(iid);

        // Update flower name label
        String displayName = name.substring(0, 1).toUpperCase() + name.substring(1);
        txtFlowerName.setText(displayName);

        // Animate image card on change
        Animation scaleAnim = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
        findViewById(R.id.imageCard).startAnimation(scaleAnim);

        if (mp != null) mp.release();

        int mid = getResources().getIdentifier(name, "raw", getPackageName());
        if (mid != 0) {
            mp = MediaPlayer.create(this, mid);
            mp.start();
        }

        Toast.makeText(this, name.toUpperCase(), Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    @Override
    protected void onDestroy() {
        if (mp != null) {
            mp.release();
            mp = null;
        }
        super.onDestroy();
    }
}
