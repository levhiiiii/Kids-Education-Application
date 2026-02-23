package com.example.kidseducationalapp;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class FillActivity extends AppCompatActivity {

    DrawingView drawView;
    int currentIndex = 0;

    // Stars
    int starCount = 0;
    TextView txtStars;

    // Sounds
    SoundPool soundPool;
    int soundColor, soundBucket, soundErase;

    // Voice
    TextToSpeech tts;

    // Images
    int[] images = {
            R.drawable.bc,
            R.drawable.tutor,
            R.drawable.bolls,
            R.drawable.buterfly,
            R.drawable.cats,
            R.drawable.doll,
            R.drawable.eroplain,
            R.drawable.fish,
            R.drawable.ice
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fill);

        // ===== Views =====
        drawView = findViewById(R.id.drawView);
        Button btnClear = findViewById(R.id.btnClear);
        txtStars = findViewById(R.id.txtStars);

        View red = findViewById(R.id.red);
        View green = findViewById(R.id.green);
        View blue = findViewById(R.id.blue);
        View yellow = findViewById(R.id.yellow);
        View purple = findViewById(R.id.purple);

        Button btnPrev = findViewById(R.id.btnPrev);
        Button btnNext = findViewById(R.id.btnNext);

        Button btnBucket = findViewById(R.id.btnBucket);
        Button btnUndo = findViewById(R.id.btnUndo);
        Button btnRedo = findViewById(R.id.btnRedo);
        Button btnSave = findViewById(R.id.btnSave);

        // ===== Get selected image =====
        currentIndex = getIntent().getIntExtra("index", 0);
        drawView.post(() -> drawView.setBaseImage(images[currentIndex]));

        // ===== Tablet Support =====
        if (getResources().getConfiguration().smallestScreenWidthDp >= 600) {
            drawView.setScaleX(1.2f);
            drawView.setScaleY(1.2f);
        }

        // ===== Text To Speech =====
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US);
                tts.setSpeechRate(0.8f);
            }
        });

        // ===== Sound Effects =====
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(3)
                .setAudioAttributes(attrs)
                .build();

        soundColor = soundPool.load(this, R.raw.color_pick, 1);
        soundBucket = soundPool.load(this, R.raw.bucket_fill, 1);
        soundErase = soundPool.load(this, R.raw.erase, 1);

        // ===== Colors with bounce =====
        red.setOnClickListener(v -> {
            applyBounce(v);
            drawView.setColor(Color.RED);
            soundPool.play(soundColor, 1, 1, 0, 0, 1);
        });

        green.setOnClickListener(v -> {
            applyBounce(v);
            drawView.setColor(Color.GREEN);
            soundPool.play(soundColor, 1, 1, 0, 0, 1);
        });

        blue.setOnClickListener(v -> {
            applyBounce(v);
            drawView.setColor(Color.BLUE);
            soundPool.play(soundColor, 1, 1, 0, 0, 1);
        });

        yellow.setOnClickListener(v -> {
            applyBounce(v);
            drawView.setColor(Color.YELLOW);
            soundPool.play(soundColor, 1, 1, 0, 0, 1);
        });

        purple.setOnClickListener(v -> {
            applyBounce(v);
            drawView.setColor(Color.parseColor("#800080"));
            soundPool.play(soundColor, 1, 1, 0, 0, 1);
        });

        // ===== Bucket with bounce =====
        btnBucket.setOnClickListener(v -> {
            applyBounce(v);
            drawView.enableBucket();
            soundPool.play(soundBucket, 1, 1, 0, 0, 1);
        });

        // ===== Clear with bounce =====
        btnClear.setOnClickListener(v -> {
            applyBounce(v);
            drawView.clear();
            drawView.setBaseImage(images[currentIndex]);
        });

        // ===== Undo / Redo with bounce =====
        btnUndo.setOnClickListener(v -> {
            applyBounce(v);
            drawView.undo();
        });
        btnRedo.setOnClickListener(v -> {
            applyBounce(v);
            drawView.redo();
        });

        // ===== Save Drawing with bounce =====
        btnSave.setOnClickListener(v -> {
            applyBounce(v);
            new Handler(Looper.getMainLooper()).postDelayed(this::saveDrawing, 200);
        });

        // ===== Navigation with bounce =====
        btnNext.setOnClickListener(v -> {
            applyBounce(v);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                currentIndex = (currentIndex + 1) % images.length;
                drawView.clear();
                drawView.post(() -> drawView.setBaseImage(images[currentIndex]));
            }, 200);
        });

        btnPrev.setOnClickListener(v -> {
            applyBounce(v);
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                currentIndex = (currentIndex - 1 + images.length) % images.length;
                drawView.clear();
                drawView.post(() -> drawView.setBaseImage(images[currentIndex]));
            }, 200);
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
        HorizontalScrollView toolsCard = findViewById(R.id.toolsCard);
        LinearLayout navBar = findViewById(R.id.navBar);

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

    // Add Star
    private void addStar() {
        starCount++;
        txtStars.setText("Stars: " + starCount);
    }

    // Praise
    private void praiseChild() {
        String[] praises = {
                "Great job!",
                "Awesome!",
                "Well done!",
                "You are amazing!"
        };
        int i = (int) (Math.random() * praises.length);
        tts.speak(praises[i], TextToSpeech.QUEUE_FLUSH, null, null);
        addStar();
    }

    // Save Drawing
    private void saveDrawing() {
        Bitmap bmp = drawView.getBitmap();
        String saved = MediaStore.Images.Media.insertImage(
                getContentResolver(),
                bmp,
                "KidsDrawing_" + System.currentTimeMillis(),
                "Kids Educational App"
        );

        if (saved != null) {
            Toast.makeText(this, "Drawing Saved!", Toast.LENGTH_SHORT).show();
            praiseChild();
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
        if (tts != null) tts.shutdown();
        if (soundPool != null) soundPool.release();
    }
}
