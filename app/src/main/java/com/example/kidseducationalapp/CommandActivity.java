package com.example.kidseducationalapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.os.Handler;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import java.util.Locale;
import java.util.Random;

public class CommandActivity extends AppCompatActivity {

    private TextView aiOutput, scoreText;
    private RadioGroup optionsGroup;
    private RadioButton option1, option2, option3, option4;
    private ImageView cartoonView;
    private TextToSpeech tts;

    private int score = 0;
    private int correctAnswer = -1;
    private boolean answeredCorrectly = false;
    private Random random = new Random();

    private String[] questions = {
            "Octopuses have three hearts!",
            "A group of cats is called a clowder!",
            "Bananas are berries, but strawberries are not!",
            "Honey never spoils!",
            "Elephants can't jump!",
            "Sharks have no bones!"
    };

    private String[][] options = {
            {"1", "2", "3", "4"},
            {"clowder", "herd", "pack", "flock"},
            {"True", "False", "Maybe", "I don't know"},
            {"Yes", "No", "Maybe", "I don't know"},
            {"True", "False", "Maybe", "I don't know"},
            {"True", "False", "Maybe", "I don't know"}
    };

    private int[] answers = {2, 0, 0, 0, 1, 0};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        setContentView(R.layout.activity_command);

        aiOutput = findViewById(R.id.aiOutput);
        scoreText = findViewById(R.id.scoreText);
        optionsGroup = findViewById(R.id.optionsGroup);
        option1 = findViewById(R.id.option1);
        option2 = findViewById(R.id.option2);
        option3 = findViewById(R.id.option3);
        option4 = findViewById(R.id.option4);
        cartoonView = findViewById(R.id.cartoonView);

        cartoonView.setVisibility(ImageView.INVISIBLE);
        scoreText.setText("Score: ⭐ 10");

        tts = new TextToSpeech(this, s -> tts.setLanguage(Locale.US));

        // Staggered entrance animations
        playEntranceAnimations();

        optionsGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == -1 || answeredCorrectly) return;

            // Bounce animation on selected option
            View selectedView = findViewById(checkedId);
            if (selectedView != null) {
                Animation bounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
                selectedView.startAnimation(bounce);
            }

            int selectedIndex = group.indexOfChild(findViewById(checkedId));
            cartoonView.setVisibility(ImageView.VISIBLE);

            if (selectedIndex == correctAnswer) {
                // Correct answer feedback
                answeredCorrectly = true;
                score++;
                scoreText.setText("Score: ⭐ " + score);
                cartoonView.setImageResource(R.drawable.happy);
                aiOutput.setText("Correct! 🎉");
                tts.speak("Correct!", TextToSpeech.QUEUE_FLUSH, null, null);

                // Pop-in animation for cartoon
                cartoonView.setScaleX(0f);
                cartoonView.setScaleY(0f);
                cartoonView.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(400)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();

                // Bounce the score text
                Animation scoreBounce = AnimationUtils.loadAnimation(this, R.anim.bounce);
                scoreText.startAnimation(scoreBounce);

                showFlowers();

                // Load next question after 2 seconds
                optionsGroup.postDelayed(this::loadQuestionWithAnimation, 2000);
            } else {
                // Wrong answer feedback
                cartoonView.setImageResource(R.drawable.sad);
                aiOutput.setText("Wrong ❌ Try again!");
                tts.speak("Wrong!", TextToSpeech.QUEUE_FLUSH, null, null);

                // Shake animation on wrong answer cartoon
                cartoonView.setScaleX(0f);
                cartoonView.setScaleY(0f);
                cartoonView.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(300)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
            }
        });

        loadQuestion();
    }

    private void playEntranceAnimations() {
        // Get views for staggered animation
        LinearLayout rootLayout = findViewById(R.id.rootLayout);
        int childCount = rootLayout.getChildCount();

        for (int i = 0; i < childCount; i++) {
            View child = rootLayout.getChildAt(i);
            child.setAlpha(0f);
            child.setTranslationY(60f);

            final int delay = i * 120;
            new Handler().postDelayed(() -> {
                child.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(500)
                        .setInterpolator(new DecelerateInterpolator())
                        .start();
            }, delay);
        }
    }

    private void loadQuestion() {
        int index = random.nextInt(questions.length);

        aiOutput.setText(questions[index]);
        option1.setText(options[index][0]);
        option2.setText(options[index][1]);
        option3.setText(options[index][2]);
        option4.setText(options[index][3]);

        correctAnswer = answers[index];
        answeredCorrectly = false;

        optionsGroup.clearCheck();
        cartoonView.setVisibility(ImageView.INVISIBLE);
    }

    private void loadQuestionWithAnimation() {
        // Fade out current question, then load new one
        View questionParent = aiOutput.getParent() instanceof View ? (View) aiOutput.getParent() : null;
        View optionsParent = optionsGroup.getParent() instanceof View ? (View) optionsGroup.getParent() : null;

        if (questionParent != null) {
            questionParent.animate()
                    .alpha(0f)
                    .translationX(-50f)
                    .setDuration(200)
                    .withEndAction(() -> {
                        loadQuestion();
                        questionParent.setTranslationX(50f);
                        questionParent.animate()
                                .alpha(1f)
                                .translationX(0f)
                                .setDuration(300)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    })
                    .start();
        } else {
            loadQuestion();
        }

        if (optionsParent != null) {
            optionsParent.animate()
                    .alpha(0f)
                    .translationX(-50f)
                    .setDuration(200)
                    .withEndAction(() -> {
                        optionsParent.setTranslationX(50f);
                        optionsParent.animate()
                                .alpha(1f)
                                .translationX(0f)
                                .setDuration(300)
                                .setStartDelay(100)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                    })
                    .start();
        }
    }

    private void showFlowers() {
        ViewGroup root = findViewById(android.R.id.content);

        for (int i = 0; i < 20; i++) {
            ImageView flower = new ImageView(this);
            flower.setImageResource(R.drawable.flower);

            int size = 90;
            flower.setLayoutParams(new ViewGroup.LayoutParams(size, size));

            root.addView(flower);
            flower.setX(random.nextInt(root.getWidth() - size));
            flower.setY(-100);

            flower.animate()
                    .translationY(root.getHeight() + 200)
                    .rotation(random.nextInt(360))
                    .setDuration(1500)
                    .withEndAction(() -> root.removeView(flower))
                    .start();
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
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}
