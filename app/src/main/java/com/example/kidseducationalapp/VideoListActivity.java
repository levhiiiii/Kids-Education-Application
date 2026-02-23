package com.example.kidseducationalapp;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

public class VideoListActivity extends AppCompatActivity {

    ListView listView;

    String[] titles;
    int[] files;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_videolist);

        listView = findViewById(R.id.videoListView);
        LinearLayout topBar = findViewById(R.id.topBar);
        ImageView imgPanda = findViewById(R.id.imgPanda);
        ImageView btnBackArrow = findViewById(R.id.btnBackArrow);
        TextView txtVideoTitle = findViewById(R.id.txtVideoTitle);

        // Get Category
        String category = getIntent().getStringExtra("category");

        // Set title based on category
        if (category != null) {
            switch (category) {
                case "ABC":
                    txtVideoTitle.setText("ABC Videos");
                    break;
                case "MATH":
                    txtVideoTitle.setText("Math Videos");
                    break;
                case "RHYME":
                    txtVideoTitle.setText("Rhyme Videos");
                    break;
                case "ANIMALS":
                    txtVideoTitle.setText("Animal Videos");
                    break;
                case "COLORS":
                    txtVideoTitle.setText("Color Videos");
                    break;
                case "SHAPES":
                    txtVideoTitle.setText("Shape Videos");
                    break;
                default:
                    txtVideoTitle.setText("Video Library");
                    break;
            }
        }

        // Assign Videos Based on Category
        if (category != null && category.equals("ABC")) {
            titles = new String[]{"Alphabet Song", "ABC Learning"};
            files = new int[]{R.raw.alphabet, R.raw.abc_song};
        }

        else if (category != null && category.equals("MATH")) {
            titles = new String[]{"Numbers Song", "Counting Video"};
            files = new int[]{R.raw.numbers, R.raw.counting};
        }

        else if (category != null && category.equals("RHYME")) {
            titles = new String[]{"Twinkle Twinkle", "Baa Baa Black Sheep"};
            files = new int[]{R.raw.twinkle, R.raw.baa_baa};
        }

        else if (category != null && category.equals("ANIMALS")) {
            titles = new String[]{"Animal Song", "Animal Fun"};
            files = new int[]{R.raw.animals, R.raw.animal_song};
        }

        else if (category != null && category.equals("COLORS")) {
            titles = new String[]{"Colors Learning", "Color Song"};
            files = new int[]{R.raw.colors, R.raw.color_song};
        }

        else if (category != null && category.equals("SHAPES")) {
            titles = new String[]{"Shapes Video", "Shapes Song"};
            files = new int[]{R.raw.shapes, R.raw.shapes_song};
        }

        else {
            titles = new String[]{"No Videos Found"};
            files = new int[]{};
        }

        // Custom styled adapter
        VideoListAdapter adapter = new VideoListAdapter(this, titles);
        listView.setAdapter(adapter);

        // Click Video -> Open Player
        listView.setOnItemClickListener((parent, view, position, id) -> {

            // Bounce animation on the clicked item
            Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
            bounce.setAnimationListener(new Animation.AnimationListener() {
                @Override public void onAnimationStart(Animation animation) {}
                @Override public void onAnimationEnd(Animation animation) {
                    Intent intent = new Intent(VideoListActivity.this, VideoPlayerActivity.class);
                    intent.putExtra("category", category);
                    intent.putExtra("index", position);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                }
                @Override public void onAnimationRepeat(Animation animation) {}
            });
            view.startAnimation(bounce);
        });

        // Staggered entrance animations
        topBar.setVisibility(View.INVISIBLE);
        listView.setVisibility(View.INVISIBLE);

        Animation fadeInSlideDown = AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down);
        Animation floatUpDown = AnimationUtils.loadAnimation(this, R.anim.float_up_down);

        Handler handler = new Handler(Looper.getMainLooper());

        // 1. Top bar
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

        // 2. List view
        handler.postDelayed(() -> {
            listView.setVisibility(View.VISIBLE);
            Animation scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in);
            listView.startAnimation(scaleUp);
        }, 550);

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

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    // Custom adapter for styled list items
    private static class VideoListAdapter extends ArrayAdapter<String> {

        private final Context context;
        private final String[] videoTitles;

        VideoListAdapter(Context context, String[] titles) {
            super(context, R.layout.item_video_list, titles);
            this.context = context;
            this.videoTitles = titles;
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                LayoutInflater inflater = LayoutInflater.from(context);
                convertView = inflater.inflate(R.layout.item_video_list, parent, false);
            }

            TextView txtTitle = convertView.findViewById(R.id.txtVideoTitle);
            txtTitle.setText(videoTitles[position]);

            return convertView;
        }
    }
}
