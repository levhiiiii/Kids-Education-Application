package com.example.kidseducationalapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * videosActivity serves as an alternate video list/browser activity.
 * It reuses the VideoListActivity layout and adds entrance animations,
 * bounce effects on list item taps, and smooth slide transitions.
 */
public class videosActivity extends AppCompatActivity {

    ListView listView;

    String[] titles;
    int[] files;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        setContentView(R.layout.activity_videolist);

        listView = findViewById(R.id.videoListView);

        // Get Category
        String category = getIntent().getStringExtra("category");

        // Assign Videos Based on Category
        if (category != null && category.equals("ABC")) {
            titles = new String[]{"Alphabet Song", "ABC Learning"};
            files = new int[]{R.raw.alphabet, R.raw.abc_song};
        } else if (category != null && category.equals("MATH")) {
            titles = new String[]{"Numbers Song", "Counting Video"};
            files = new int[]{R.raw.numbers, R.raw.counting};
        } else if (category != null && category.equals("RHYME")) {
            titles = new String[]{"Twinkle Twinkle", "Baa Baa Black Sheep"};
            files = new int[]{R.raw.twinkle, R.raw.baa_baa};
        } else if (category != null && category.equals("ANIMALS")) {
            titles = new String[]{"Animal Song", "Animal Fun"};
            files = new int[]{R.raw.animals, R.raw.animal_song};
        } else if (category != null && category.equals("COLORS")) {
            titles = new String[]{"Colors Learning", "Color Song"};
            files = new int[]{R.raw.colors, R.raw.color_song};
        } else if (category != null && category.equals("SHAPES")) {
            titles = new String[]{"Shapes Video", "Shapes Song"};
            files = new int[]{R.raw.shapes, R.raw.shapes_song};
        } else {
            titles = new String[]{"No Videos Found"};
            files = new int[]{};
        }

        // Show List
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_list_item_1,
                        titles);

        listView.setAdapter(adapter);

        // Click Video with bounce animation -> Open Player
        listView.setOnItemClickListener((parent, view, position, id) -> {
            // Bounce animation on tapped item
            view.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));

            new Handler().postDelayed(() -> {
                Intent intent = new Intent(videosActivity.this, VideoPlayerActivity.class);
                intent.putExtra("category", category);
                intent.putExtra("index", position);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            }, 250);
        });

        // Play entrance animation on list
        playEntranceAnimations();
    }

    private void playEntranceAnimations() {
        // Fade the list in from below
        listView.setAlpha(0f);
        listView.setTranslationY(60f);

        new Handler().postDelayed(() -> {
            listView.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(500)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }, 200);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
