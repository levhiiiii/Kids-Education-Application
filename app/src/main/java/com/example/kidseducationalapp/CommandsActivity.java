package com.example.kidseducationalapp;

import android.os.Bundle;
import android.os.Handler;
import android.speech.tts.TextToSpeech;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class CommandsActivity extends AppCompatActivity {

    ListView commandsListView;
    EditText searchCommands;

    ArrayList<String> commandList;
    ArrayAdapter<String> adapter;

    TextToSpeech tts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        setContentView(R.layout.activity_commands);

        commandsListView = findViewById(R.id.commandsListView);
        searchCommands = findViewById(R.id.searchCommands);

        // Cartoon Commands List
        commandList = new ArrayList<>();

        commandList.add(" Play alphabet video");
        commandList.add(" Play numbers video");
        commandList.add(" Play poems video");
        commandList.add(" Play animals video");
        commandList.add(" Play colors video");
        commandList.add(" Play shapes video");

        commandList.add("show video list");
        commandList.add(" Pause video");
        commandList.add(" Play video");
        commandList.add(" Next video");
        commandList.add(" Back to library");

        commandList.add("Quiz time");
        commandList.add(" Game time");

        // AI Questions
        commandList.add("Tell me about fruits");
        commandList.add("Tell me about birds");
        commandList.add("Tell me about colors");
        commandList.add("Tell me about flowers");
        commandList.add("Tell me about body parts");

        // Fun Commands
        commandList.add("Hello");
        commandList.add("What is your name?");
        commandList.add("How are you?");
        commandList.add("A for(Z for)");
        commandList.add("how many days in a week");
        commandList.add("what is your favorite animal");
        commandList.add("what is the capital of france");
        commandList.add("what is the capital of india");
        commandList.add("how many days in a week");
        commandList.add("what is 2 + 2");
        commandList.add("how many fingers do we have");
        commandList.add("what is the sun");
        commandList.add("what is the moon");
        commandList.add("what comes after a");
        commandList.add("what comes after 1");
        commandList.add("what colour is the sky");
        commandList.add("what colour is grass");
        commandList.add("how many wheels does a car have");
        commandList.add("what sound does a cow make");
        commandList.add("what sound does a cat make");
        commandList.add("what is 5 + 3");
        commandList.add("how many months in a year");
        commandList.add("what is your favorite shape");


        // Adapter (Cartoon Cards Style)
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                commandList
        );

        commandsListView.setAdapter(adapter);

        // Auto Voice Reading System
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {

                tts.setLanguage(Locale.US);
                tts.setSpeechRate(0.8f);

                // Auto Speak Welcome
                tts.speak(
                        "Hello! These are your voice commands. Tap one to hear it!",
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        null
                );
            }
        });

        // Speak Command When Clicked with bounce animation
        commandsListView.setOnItemClickListener((parent, view, position, id) -> {
            // Bounce animation on tapped item
            view.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));

            String command = commandList.get(position);

            tts.speak(
                    command,
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    null
            );
        });

        // Search Feature
        searchCommands.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

                adapter.getFilter().filter(s);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Play staggered entrance animations
        playEntranceAnimations();
    }

    private void playEntranceAnimations() {
        // Animate the back button / title area
        View btnBack = findViewById(R.id.btnBack);
        TextView txtTitle = findViewById(R.id.txtTitle);

        // Start all views hidden
        if (btnBack != null) {
            btnBack.setAlpha(0f);
            btnBack.setTranslationX(-40f);
        }
        if (txtTitle != null) {
            txtTitle.setAlpha(0f);
            txtTitle.setScaleX(0.7f);
            txtTitle.setScaleY(0.7f);
        }

        searchCommands.setAlpha(0f);
        searchCommands.setTranslationY(30f);

        commandsListView.setAlpha(0f);
        commandsListView.setTranslationY(50f);

        // Staggered fade-in with Handler.postDelayed
        new Handler().postDelayed(() -> {
            if (btnBack != null) {
                btnBack.animate()
                        .alpha(1f)
                        .translationX(0f)
                        .setDuration(400)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
            }
        }, 100);

        new Handler().postDelayed(() -> {
            if (txtTitle != null) {
                txtTitle.animate()
                        .alpha(1f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(500)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
            }
        }, 200);

        new Handler().postDelayed(() -> {
            searchCommands.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(400)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }, 350);

        new Handler().postDelayed(() -> {
            commandsListView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(500)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }, 500);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    // Stop TTS Properly
    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}
