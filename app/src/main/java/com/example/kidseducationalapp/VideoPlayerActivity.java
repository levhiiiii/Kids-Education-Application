package com.example.kidseducationalapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.speech.RecognizerIntent;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.VideoView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class VideoPlayerActivity extends AppCompatActivity {

    VideoView videoView;
    TextView titleText, progressText;
    Button btnBack, btnNext, btnPause, btnVoice;

    SharedPreferences prefs;
    int watchedCount = 0;

    int[] playlist;
    String[] titles;

    int currentIndex = 0;

    public static boolean videoPaused = false;
    public static boolean playNext = false;
    public static boolean stopVideo = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

        // Fullscreen + Hide ActionBar
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        setContentView(R.layout.activity_videoplayer);

        // Connect Views
        videoView = findViewById(R.id.fullVideoView);
        titleText = findViewById(R.id.videoTitleText);
        progressText = findViewById(R.id.progressText);

        btnBack = findViewById(R.id.btnBack);
        btnNext = findViewById(R.id.btnNext);
        btnPause = findViewById(R.id.btnPause);
        btnVoice = findViewById(R.id.btnVoice);

        prefs = getSharedPreferences("KidsProgress", MODE_PRIVATE);

        // Get Category
        String category = getIntent().getStringExtra("category");

        // Assign Playlist Based on Category
        if (category != null && category.equals("ABC")) {

            playlist = new int[]{R.raw.alphabet, R.raw.abc_song};
            titles = new String[]{"Alphabet Song", "ABC Learning"};
        }

        else if (category != null && category.equals("MATH")) {

            playlist = new int[]{R.raw.numbers, R.raw.counting};
            titles = new String[]{"Numbers Song", "Counting Video"};
        }

        else if (category != null && category.equals("RHYME")) {

            playlist = new int[]{R.raw.twinkle, R.raw.baa_baa};
            titles = new String[]{"Twinkle Twinkle", "Baa Baa Black Sheep"};
        }

        else if (category != null && category.equals("ANIMALS")) {

            playlist = new int[]{R.raw.animals, R.raw.animal_song};
            titles = new String[]{"Animal Song", "Animal Fun"};
        }

        else if (category != null && category.equals("COLORS")) {

            playlist = new int[]{R.raw.colors, R.raw.color_song};
            titles = new String[]{"Colors Learning", "Color Song"};
        }

        else if (category != null && category.equals("SHAPES")) {

            playlist = new int[]{R.raw.shapes, R.raw.shapes_song};
            titles = new String[]{"Shapes Video", "Shapes Song"};
        }

        else {
            playlist = new int[]{};
            titles = new String[]{};
        }

        // Start From Clicked Video Index
        currentIndex = getIntent().getIntExtra("index", 0);

        // Play Video
        playVideo(currentIndex);

        // Back Button with bounce
        btnBack.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            new Handler().postDelayed(this::finish, 200);
        });

        // Next Button with bounce
        btnNext.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            new Handler().postDelayed(this::nextVideo, 200);
        });

        // Pause Button with bounce
        btnPause.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            togglePause();
        });

        // Voice Button with bounce
        btnVoice.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            new Handler().postDelayed(this::startVoiceCommand, 200);
        });

        // Auto Next When Video Ends
        videoView.setOnCompletionListener(mp -> {
            saveProgress();
            nextVideo();
        });

        // Play entrance animations
        playEntranceAnimations();
    }

    private void playEntranceAnimations() {
        // Title bar slides in from top
        RelativeLayout titleBar = findViewById(R.id.titleBar);
        if (titleBar != null) {
            titleBar.setAlpha(0f);
            titleBar.setTranslationY(-60f);
            new Handler().postDelayed(() -> {
                titleBar.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(500)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
            }, 100);
        }

        // Control bar slides in from bottom
        LinearLayout controlBar = findViewById(R.id.controlBar);
        if (controlBar != null) {
            controlBar.setAlpha(0f);
            controlBar.setTranslationY(80f);
            new Handler().postDelayed(() -> {
                controlBar.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(500)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
            }, 300);
        }

        // Staggered button animations with overshoot bounce
        Button[] buttons = {btnBack, btnPause, btnNext, btnVoice};
        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i] != null) {
                buttons[i].setScaleX(0f);
                buttons[i].setScaleY(0f);
                final Button btn = buttons[i];
                new Handler().postDelayed(() -> {
                    btn.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(400)
                            .setInterpolator(new OvershootInterpolator(1.5f))
                            .start();
                }, 500 + (i * 100));
            }
        }
    }

    // Play Video Function
    private void playVideo(int index) {

        if (playlist.length == 0) return;

        titleText.setText(titles[index]);

        // Animate title change
        titleText.setAlpha(0f);
        titleText.animate()
                .alpha(1f)
                .setDuration(400)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        Uri uri = Uri.parse("android.resource://" + getPackageName()
                + "/raw/" + getResources().getResourceEntryName(playlist[index]));

        videoView.setVideoURI(uri);

        videoView.setOnPreparedListener(mp -> videoView.start());

        updateProgressUI();
    }

    // Next Video
    private void nextVideo() {

        currentIndex++;

        // Playlist Finished -> Return Library
        if (currentIndex >= playlist.length) {

            Intent intent = new Intent(VideoPlayerActivity.this, KidsLibraryActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            finish();
            return;
        }

        playVideo(currentIndex);
    }

    // Pause / Play Toggle
    private void togglePause() {

        if (videoView.isPlaying()) {
            videoView.pause();
            btnPause.setText("▶ Play");
        } else {
            videoView.start();
            btnPause.setText("⏸ Pause");
        }
    }

    // Save Progress Stars
    private void saveProgress() {

        watchedCount = prefs.getInt("watched", 0);
        watchedCount++;

        prefs.edit().putInt("watched", watchedCount).apply();
    }

    // Show Progress
    private void updateProgressUI() {

        watchedCount = prefs.getInt("watched", 0);
        progressText.setText("⭐ Watched Videos: " + watchedCount);
    }

    // Voice Command Start
    private void startVoiceCommand() {

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());

        startActivityForResult(intent, 500);
    }

    // Voice Commands Handle
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 500 && resultCode == RESULT_OK && data != null) {

            ArrayList<String> result =
                    data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);

            if (result == null) return;

            String cmd = result.get(0).toLowerCase();

            if (cmd.contains("pause")) togglePause();
            else if (cmd.contains("next")) nextVideo();
            else if (cmd.contains("back")) finish();
        }

    }


    @Override
    protected void onResume() {
        super.onResume();

        // Check flags for external voice commands
        if (stopVideo) {
            videoView.stopPlayback();
            stopVideo = false;
        }

        if (videoPaused) {
            videoView.pause();
        }

        if (playNext) {
            nextVideo();
            playNext = false;
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
