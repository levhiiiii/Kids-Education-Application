package com.example.kidseducationalapp;

import android.app.Dialog;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

public class BodyPartFragment extends Fragment {

    Button btnHead, btnEyes, btnHands, btnLegs, btnLips, btnears;
    ImageView imgHead, imgEyes, imgHands, imgLegs, imglip, imgear;
    MediaPlayer mediaPlayer;
    Animation bounceAnim;
    Button btnPuzzle;



    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_bodypart, container, false);

        btnPuzzle = view.findViewById(R.id.btnPuzzle);

        btnPuzzle.setOnClickListener(v -> {

            FrameLayout containerLayout =
                    view.findViewById(R.id.bodyfragmentContainer);
            containerLayout.setVisibility(View.VISIBLE);

            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.bodyfragmentContainer, new BodyPartPuzzle())
                    .addToBackStack(null)
                    .commit();
        });





        // Existing buttons
        btnHead = view.findViewById(R.id.btnHead);
        btnEyes = view.findViewById(R.id.btnEyes);
        btnHands = view.findViewById(R.id.btnHands);
        btnLegs = view.findViewById(R.id.btnLegs);
        btnLips = view.findViewById(R.id.btnLips);
        btnears = view.findViewById(R.id.btnears);


        // Bounce animation
        bounceAnim = AnimationUtils.loadAnimation(requireContext(), R.anim.bounce);

        // Existing button click logic (UNCHANGED)
        btnHead.setOnClickListener(v -> playSoundAndShow(btnHead, R.raw.head, "Head!"));
        btnEyes.setOnClickListener(v -> playSoundAndShow(btnEyes, R.raw.eyes, "Eyes!"));
        btnHands.setOnClickListener(v -> playSoundAndShow(btnHands, R.raw.hands, "Hands!"));
        btnLegs.setOnClickListener(v -> playSoundAndShow(btnLegs, R.raw.legs, "Legs!"));

        btnLips.setOnClickListener(v -> playSoundAndShow(btnLips, R.raw.lips, "Lips!"));
        btnears.setOnClickListener(v -> playSoundAndShow(btnears, R.raw.ears, "Ears!"));
        // ImageViews (new upgrade)
        imgHead = view.findViewById(R.id.imgHead);
        imgEyes = view.findViewById(R.id.imgEyes);
        imgHands = view.findViewById(R.id.imgHands);
        imgLegs = view.findViewById(R.id.imgLegs);
        imglip = view.findViewById(R.id.imgLips);
        imgear = view.findViewById(R.id.imgear);


        // Image click listeners
        imgHead.setOnClickListener(v -> showPopup(R.drawable.head, "Head", R.raw.head, imgHead));
        imgEyes.setOnClickListener(v -> showPopup(R.drawable.eyes, "Eyes", R.raw.eyes, imgEyes));
        imgHands.setOnClickListener(v -> showPopup(R.drawable.hand, "Hands", R.raw.hands, imgHands));
        imgLegs.setOnClickListener(v -> showPopup(R.drawable.legs, "Legs", R.raw.legs, imgLegs));
        imglip.setOnClickListener(v -> showPopup(R.drawable.lips, "Lips", R.raw.lips, imglip));
        imgear.setOnClickListener(v -> showPopup(R.drawable.ears, "ears", R.raw.ears, imgear));

        // Entrance animations for grid cards - staggered scale up
        animateGridCards(view);

        // Entrance animation for puzzle button
        Animation puzzleAnim = AnimationUtils.loadAnimation(requireContext(), R.anim.scale_up_fade_in);
        puzzleAnim.setStartOffset(600);
        btnPuzzle.startAnimation(puzzleAnim);

        return view;
    }

    private void animateGridCards(View view) {
        GridLayout grid = view.findViewById(R.id.gridBodyParts);
        for (int i = 0; i < grid.getChildCount(); i++) {
            View child = grid.getChildAt(i);
            Animation anim = AnimationUtils.loadAnimation(requireContext(), R.anim.scale_up_fade_in);
            anim.setStartOffset(i * 100L);
            child.startAnimation(anim);
        }
    }

    // Existing button logic (bounce + toast + sound)
    private void playSoundAndShow(Button button, int soundRes, String message) {
        button.startAnimation(bounceAnim);
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();



        if (mediaPlayer != null) mediaPlayer.release();
        mediaPlayer = MediaPlayer.create(requireContext(), soundRes);
        mediaPlayer.start();
    }

    // Popup for images with glow, auto speak, repeat, close
    private void showPopup(int imageRes, String name, int soundRes, ImageView sourceImage) {

        // Glow effect
        sourceImage.setBackgroundResource(R.drawable.glow_bg);

        Dialog dialog = new Dialog(requireContext());
        dialog.setContentView(R.layout.popup_bodypart);

        ImageView popupImage = dialog.findViewById(R.id.popupImage);
        TextView popupText = dialog.findViewById(R.id.popupText);
        Button btnRepeat = dialog.findViewById(R.id.btnRepeat);
        Button btnClose = dialog.findViewById(R.id.btnClose);

        popupImage.setImageResource(imageRes);
        popupText.setText(name);

        // Auto play sound
        playVoice(soundRes);

        // Repeat button
        btnRepeat.setOnClickListener(v -> playVoice(soundRes));

        // Close button
        btnClose.setOnClickListener(v -> {
            sourceImage.setBackground(null); // remove glow
            dialog.dismiss();
        });

        // Tap image to repeat voice + zoom effect
        popupImage.setOnClickListener(v -> {
            v.animate().scaleX(1.2f).scaleY(1.2f).setDuration(200).start();
            playVoice(soundRes);
        });

        dialog.show();
    }

    private void playVoice(int soundRes) {
        if (mediaPlayer != null) mediaPlayer.release();
        mediaPlayer = MediaPlayer.create(requireContext(), soundRes);
        mediaPlayer.start();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) mediaPlayer.release();
    }
}
