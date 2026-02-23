package com.example.kidseducationalapp;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * scanActivity serves as a placeholder for scanning/camera-based learning features.
 * It extends AppCompatActivity with entrance animations, slide transitions,
 * and a back button handler for smooth navigation.
 * This can be expanded later with camera or barcode scanning functionality.
 */
public class scanActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);

        // Use a basic content view - this activity can be expanded later
        // with a dedicated scan layout when scanning features are implemented
        LinearLayout rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setGravity(android.view.Gravity.CENTER);
        rootLayout.setPadding(40, 40, 40, 40);
        rootLayout.setBackgroundColor(0xFFFFF8E1); // Match app warm background

        TextView titleText = new TextView(this);
        titleText.setText("Scan & Learn");
        titleText.setTextSize(28f);
        titleText.setTextColor(0xFF3F51B5);
        titleText.setGravity(android.view.Gravity.CENTER);
        try {
            titleText.setTypeface(getResources().getFont(R.font.baloo2_extrabold));
        } catch (Exception ignored) {}

        TextView subtitleText = new TextView(this);
        subtitleText.setText("Coming Soon!");
        subtitleText.setTextSize(18f);
        subtitleText.setTextColor(0xFF666666);
        subtitleText.setGravity(android.view.Gravity.CENTER);
        try {
            subtitleText.setTypeface(getResources().getFont(R.font.baloo2_semibold));
        } catch (Exception ignored) {}

        rootLayout.addView(titleText);
        rootLayout.addView(subtitleText);

        setContentView(rootLayout);

        // Play entrance animations
        playEntranceAnimations(titleText, subtitleText);
    }

    private void playEntranceAnimations(TextView title, TextView subtitle) {
        // Initially hide views
        title.setAlpha(0f);
        title.setScaleX(0.7f);
        title.setScaleY(0.7f);

        subtitle.setAlpha(0f);
        subtitle.setTranslationY(30f);

        // Title pops in with overshoot
        new Handler().postDelayed(() -> {
            title.animate()
                    .alpha(1f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(500)
                    .setInterpolator(new OvershootInterpolator(1.2f))
                    .start();
        }, 200);

        // Subtitle slides up
        new Handler().postDelayed(() -> {
            subtitle.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(400)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }, 400);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
