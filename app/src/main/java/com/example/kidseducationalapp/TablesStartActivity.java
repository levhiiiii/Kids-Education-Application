package com.example.kidseducationalapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class TablesStartActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tables_start);

        EditText editTableNumber = findViewById(R.id.editTableNumber);
        TextView btnStart = findViewById(R.id.btnStartTables);

        // Entrance animations
        TextView txtTitle = findViewById(R.id.txtTitle);
        txtTitle.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down));

        editTableNumber.setAlpha(0f);
        editTableNumber.setTranslationY(40f);
        editTableNumber.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(500)
                .setStartDelay(200)
                .start();

        btnStart.setAlpha(0f);
        btnStart.setTranslationY(40f);
        btnStart.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(500)
                .setStartDelay(350)
                .start();

        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        btnStart.setOnClickListener(v -> {
            String input = editTableNumber.getText().toString().trim();
            if (input.isEmpty()) {
                Toast.makeText(this, "Please enter a table number!", Toast.LENGTH_SHORT).show();
                editTableNumber.startAnimation(AnimationUtils.loadAnimation(this, R.anim.shake));
                return;
            }
            try {
                int tableNumber = Integer.parseInt(input);
                if (tableNumber < 1 || tableNumber > 20) {
                    Toast.makeText(this, "Enter a number between 1 and 20!", Toast.LENGTH_SHORT).show();
                    editTableNumber.startAnimation(AnimationUtils.loadAnimation(this, R.anim.shake));
                    return;
                }
                Intent intent = new Intent(this, TablesActivity.class);
                intent.putExtra("table_number", tableNumber);
                startActivity(intent);
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Please enter a valid number!", Toast.LENGTH_SHORT).show();
                editTableNumber.startAnimation(AnimationUtils.loadAnimation(this, R.anim.shake));
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
