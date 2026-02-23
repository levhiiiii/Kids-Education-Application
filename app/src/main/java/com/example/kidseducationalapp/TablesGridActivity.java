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

public class TablesGridActivity extends AppCompatActivity {

    GridLayout gridNumbers;

    // Vibrant color palette for the number grid
    int[] cardColors = {
            0xFFE53935, 0xFF1E88E5, 0xFF43A047, 0xFFFDD835,
            0xFFFF8A65, 0xFF8E24AA, 0xFF00ACC1, 0xFFF06292,
            0xFF5C6BC0, 0xFF26A69A, 0xFFFF7043, 0xFF66BB6A,
            0xFFAB47BC, 0xFF42A5F5, 0xFFEF5350, 0xFF26C6DA,
            0xFFFFCA28, 0xFF7E57C2, 0xFFEC407A, 0xFF29B6F6
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tables_grid);

        // Entrance animation for the title
        findViewById(R.id.txtTitle).startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down));

        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        gridNumbers = findViewById(R.id.gridNumbers);
        Typeface baloo2Bold = ResourcesCompat.getFont(this, R.font.baloo2_extrabold);
        float density = getResources().getDisplayMetrics().density;

        for (int i = 1; i <= 20; i++) {
            TextView tv = new TextView(this);
            tv.setText(String.valueOf(i));
            tv.setTextSize(22);
            tv.setTypeface(baloo2Bold);
            tv.setGravity(Gravity.CENTER);
            tv.setTextColor(Color.WHITE);

            // Create frosted glass background with colored tint
            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.RECTANGLE);
            drawable.setColor(cardColors[i - 1]);
            drawable.setCornerRadius(20 * density);
            drawable.setStroke((int) (2 * density), 0x40FFFFFF);
            tv.setBackground(drawable);

            tv.setPadding(24, 36, 24, 36);
            tv.setElevation(4 * density);

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(10, 10, 10, 10);
            tv.setLayoutParams(params);

            int number = i;
            tv.setOnClickListener(v -> {
                v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
                v.postDelayed(() -> {
                    Intent intent = new Intent(TablesGridActivity.this, TablesActivity.class);
                    intent.putExtra("table_number", number);
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                }, 200);
            });

            gridNumbers.addView(tv);

            // Staggered entrance animation
            tv.setAlpha(0f);
            tv.setScaleX(0.7f);
            tv.setScaleY(0.7f);
            tv.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(350)
                    .setStartDelay(i * 50L)
                    .start();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
