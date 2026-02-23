package com.example.kidseducationalapp;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class BodyPartPuzzle extends Fragment {

    ImageView drag1, drag2, drag3, drag4;
    ImageView target1, target2, target3, target4;
    TextView label1, label2, label3, label4;
    LinearLayout topBar, dropZoneCard, dragZoneCard, instructionBubble;
    ImageView imgPanda;

    MediaPlayer mediaPlayer;
    Animation bounceAnim;

    int correctCount = 0;
    int currentLevel = 0;
    boolean levelCompleted = false;


    private static final int TOTAL_PARTS = 4;

    // ===== PUZZLE LEVEL DATA =====
    private final int[][] dragImages = {
            {R.drawable.head, R.drawable.eyes, R.drawable.hand, R.drawable.legs},
            {R.drawable.lips, R.drawable.ears}
    };

    private final int[][] sounds = {
            {R.raw.head, R.raw.eyes, R.raw.hands, R.raw.legs},
            {R.raw.lips, R.raw.ears}
    };

    private final String[][] names = {
            {"Head", "Eyes", "Hands", "Legs"},
            {"Lips", "Ears", "Nose", "Teeth"}
    };


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.bodypart_puzzle, container, false);

        // Draggable
        drag1 = view.findViewById(R.id.drag1);
        drag2 = view.findViewById(R.id.drag2);
        drag3 = view.findViewById(R.id.drag3);
        drag4 = view.findViewById(R.id.drag4);

        // Targets
        target1 = view.findViewById(R.id.target1);
        target2 = view.findViewById(R.id.target2);
        target3 = view.findViewById(R.id.target3);
        target4 = view.findViewById(R.id.target4);

        // Labels
        label1 = view.findViewById(R.id.label1);
        label2 = view.findViewById(R.id.label2);
        label3 = view.findViewById(R.id.label3);
        label4 = view.findViewById(R.id.label4);

        // Layout sections for animation
        topBar = view.findViewById(R.id.topBar);
        dropZoneCard = view.findViewById(R.id.dropZoneCard);
        dragZoneCard = view.findViewById(R.id.dragZoneCard);
        instructionBubble = view.findViewById(R.id.instructionBubble);
        imgPanda = view.findViewById(R.id.imgPanda);

        bounceAnim = AnimationUtils.loadAnimation(requireContext(), R.anim.bounce);

        // Start views invisible for staggered entrance
        topBar.setVisibility(View.INVISIBLE);
        dropZoneCard.setVisibility(View.INVISIBLE);
        dragZoneCard.setVisibility(View.INVISIBLE);
        instructionBubble.setVisibility(View.INVISIBLE);

        // Run staggered entrance animations
        playEntranceAnimations();

        loadPuzzleLevel(currentLevel);

        setDrag(drag1, "0");
        setDrag(drag2, "1");
        setDrag(drag3, "2");
        setDrag(drag4, "3");

        setDrop(target1, "0", label1);
        setDrop(target2, "1", label2);
        setDrop(target3, "2", label3);
        setDrop(target4, "3", label4);


        return view;
    }

    // ===== ENTRANCE ANIMATIONS =====
    private void playEntranceAnimations() {
        Handler handler = new Handler(Looper.getMainLooper());

        Animation fadeInSlideDown = AnimationUtils.loadAnimation(requireContext(), R.anim.fade_in_slide_down);
        Animation floatUpDown = AnimationUtils.loadAnimation(requireContext(), R.anim.float_up_down);

        // 1. Top bar slides down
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

        // 2. Drop zone scales up
        handler.postDelayed(() -> {
            dropZoneCard.setVisibility(View.VISIBLE);
            Animation scaleUp = AnimationUtils.loadAnimation(requireContext(), R.anim.scale_up_fade_in);
            dropZoneCard.startAnimation(scaleUp);
        }, 500);

        // 3. Drag zone scales up
        handler.postDelayed(() -> {
            dragZoneCard.setVisibility(View.VISIBLE);
            Animation scaleUp2 = AnimationUtils.loadAnimation(requireContext(), R.anim.scale_up_fade_in);
            dragZoneCard.startAnimation(scaleUp2);
        }, 800);

        // 4. Instruction bubble slides up
        handler.postDelayed(() -> {
            instructionBubble.setVisibility(View.VISIBLE);
            Animation slideUp = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_up_fade_in);
            instructionBubble.startAnimation(slideUp);
        }, 1050);
    }

    // ===== DRAG =====
    private void setDrag(View view, String tag) {
        view.setTag(tag);
        view.setOnLongClickListener(v -> {
            View.DragShadowBuilder shadow = new View.DragShadowBuilder(v);
            v.startDragAndDrop(null, shadow, v, 0);
            return true;
        });
    }

    // ===== DROP =====
    private void setDrop(ImageView target, String expected, TextView label) {
        target.setOnDragListener((v, event) -> {
            if (event.getAction() == DragEvent.ACTION_DROP) {

                View dragged = (View) event.getLocalState();
                String dragTag = dragged.getTag().toString();

                if (dragTag.equals(expected)) {
                    dragged.setVisibility(View.INVISIBLE);
                    target.setImageDrawable(((ImageView) dragged).getDrawable());
                    label.setText(names[currentLevel][Integer.parseInt(expected)]);
                    label.setVisibility(View.VISIBLE);

                    playSound(sounds[currentLevel][Integer.parseInt(expected)]);

                    // Bounce animation on successful drop
                    Animation popIn = AnimationUtils.loadAnimation(requireContext(), R.anim.pop_in);
                    target.startAnimation(popIn);

                    // Also animate the label appearing
                    Animation labelAnim = AnimationUtils.loadAnimation(requireContext(), R.anim.scale_up_fade_in);
                    label.startAnimation(labelAnim);

                    correctCount++;

                    if (correctCount == TOTAL_PARTS) {
                        onPuzzleComplete();
                    }
                } else {
                    // Shake animation for wrong answer
                    Animation shake = AnimationUtils.loadAnimation(requireContext(), R.anim.shake);
                    target.startAnimation(shake);
                    Toast.makeText(requireContext(), "Try Again!", Toast.LENGTH_SHORT).show();
                }
            }
            return true;
        });
    }

    // ===== LOAD LEVEL =====
    private void loadPuzzleLevel(int level) {

        correctCount = 0;

        drag1.setImageResource(dragImages[level][0]);
        drag2.setImageResource(dragImages[level][1]);
        drag3.setImageResource(dragImages[level][2]);
        drag4.setImageResource(dragImages[level][3]);

        drag1.setVisibility(View.VISIBLE);
        drag2.setVisibility(View.VISIBLE);
        drag3.setVisibility(View.VISIBLE);
        drag4.setVisibility(View.VISIBLE);

        target1.setImageResource(R.drawable.outline_box);
        target2.setImageResource(R.drawable.outline_box);
        target3.setImageResource(R.drawable.outline_box);
        target4.setImageResource(R.drawable.outline_box);

        label1.setText("");
        label2.setText("");
        label3.setText("");
        label4.setText("");
        label1.setVisibility(View.INVISIBLE);
        label2.setVisibility(View.INVISIBLE);
        label3.setVisibility(View.INVISIBLE);
        label4.setVisibility(View.INVISIBLE);
    }

    // ===== COMPLETION =====

    private void onPuzzleComplete() {

        playSound(R.raw.complete);

        Toast.makeText(requireContext(),
                "Great Job!",
                Toast.LENGTH_LONG).show();

        new Handler().postDelayed(() -> {

            currentLevel++;

            if (currentLevel < dragImages.length) {
                loadPuzzleLevel(currentLevel);
            } else {
                Toast.makeText(requireContext(),
                        "All Puzzles Completed!",
                        Toast.LENGTH_LONG).show();

                requireActivity()
                        .getSupportFragmentManager()
                        .popBackStack();
            }

        }, 1000);
    }





    // ===== SOUND =====
    private void playSound(int soundRes) {
        if (mediaPlayer != null) mediaPlayer.release();
        mediaPlayer = MediaPlayer.create(requireContext(), soundRes);
        mediaPlayer.start();
        mediaPlayer.setOnCompletionListener(mp -> mp.release());
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) mediaPlayer.release();
    }
}
