package com.example.kidseducationalapp;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.animation.AnimationUtils;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

public class ColorsActivity extends AppCompatActivity {

    String[] colors = {
            "Red", "Blue", "Green", "Yellow",
            "Oranges", "Pink", "Purple", "Brown",
            "Black", "White", "Gray", "Cyan"
    };

    // Background colors for each color card
    int[] bgColors = {
            0xFFE53935, 0xFF1E88E5, 0xFF43A047, 0xFFFDD835,
            0xFFFF8A65, 0xFFF06292, 0xFF8E24AA, 0xFF795548,
            0xFF424242, 0xFFF5F5F5, 0xFF9E9E9E, 0xFF26C6DA
    };

    // Text colors - white for dark backgrounds, dark for light backgrounds
    int[] textColors = {
            0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFF3E2723,
            0xFF3E2723, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF,
            0xFFFFFFFF, 0xFF3E2723, 0xFF3E2723, 0xFF004D40
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_colors);

        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        // Entrance animation for the title
        findViewById(R.id.txtTitle).startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down));

        Typeface baloo2SemiBold = ResourcesCompat.getFont(this, R.font.baloo2_semibold);

        GridLayout grid = findViewById(R.id.gridColors);

        for (int i = 0; i < colors.length; i++) {
            TextView tv = new TextView(this);
            tv.setText(colors[i]);
            tv.setTextSize(16);
            tv.setTypeface(baloo2SemiBold);
            tv.setGravity(Gravity.CENTER);
            tv.setTextColor(textColors[i]);

            // Create a rounded colored background
            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.RECTANGLE);
            drawable.setColor(bgColors[i]);
            drawable.setCornerRadius(20 * getResources().getDisplayMetrics().density);
            drawable.setStroke(
                    (int) (2 * getResources().getDisplayMetrics().density),
                    0x40FFFFFF
            );
            tv.setBackground(drawable);

            tv.setPadding(24, 32, 24, 32);
            tv.setElevation(4 * getResources().getDisplayMetrics().density);

            // Grid layout params with equal column weight
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(10, 10, 10, 10);
            tv.setLayoutParams(params);

            int index = i;
            tv.setOnClickListener(v -> {
                v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
                v.postDelayed(() -> {
                    Intent intent = new Intent(ColorsActivity.this, ColorActivity.class);
                    intent.putExtra("INDEX", index);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                }, 200);
            });

            grid.addView(tv);

            // Staggered entrance animation for each card
            tv.setAlpha(0f);
            tv.setTranslationY(60f);
            tv.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(400)
                    .setStartDelay(i * 80L)
                    .start();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
