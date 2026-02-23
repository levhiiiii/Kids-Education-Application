package com.example.kidseducationalapp;

import android.content.res.TypedArray;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class AnimalFragment extends Fragment {

    int animal[] = {R.drawable.tiger, R.drawable.lion, R.drawable.dog, R.drawable.elephant,
            R.drawable.horse, R.drawable.cat, R.drawable.cow, R.drawable.monkey, R.drawable.fox};

    String[] animalNames = {"Tiger", "Lion", "Dog", "Elephant",
            "Horse", "Cat", "Cow", "Monkey", "Fox"};

    int itemBackground = 0;
    private ImageView iv;
    private TextView txtAnimalName;

    public AnimalFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_animal, container, false);

        // Get styled attributes for background
        TypedArray a = getActivity().obtainStyledAttributes(R.styleable.MyGallery);
        itemBackground = a.getResourceId(R.styleable.MyGallery_android_galleryItemBackground, 0);

        iv = v.findViewById(R.id.imageView3);
        txtAnimalName = v.findViewById(R.id.txtAnimalName);
        iv.setImageResource(animal[0]);
        iv.setBackgroundResource(itemBackground);
        txtAnimalName.setText(animalNames[0]);

        // Setup RecyclerView
        RecyclerView recyclerView = v.findViewById(R.id.recyclerViewAnimals);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(),
                LinearLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(new AnimalAdapter());

        // Snap to center
        LinearSnapHelper snapHelper = new LinearSnapHelper();
        snapHelper.attachToRecyclerView(recyclerView);

        // Scale center item effect
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                for (int i = 0; i < recyclerView.getChildCount(); i++) {
                    View child = recyclerView.getChildAt(i);
                    float center = recyclerView.getWidth() / 2f;
                    float childCenter = (child.getLeft() + child.getRight()) / 2f;
                    float distance = Math.abs(center - childCenter);
                    float scale = 1 - Math.min(distance / center, 0.3f);
                    child.setScaleX(scale);
                    child.setScaleY(scale);
                }
            }
        });

        // Touch fix for ViewPager2
        recyclerView.setOnTouchListener((v1, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                case MotionEvent.ACTION_MOVE:
                    v1.getParent().requestDisallowInterceptTouchEvent(true);
                    break;
                case MotionEvent.ACTION_UP:
                    v1.getParent().requestDisallowInterceptTouchEvent(false);
                    break;
            }
            return false;
        });

        // Staggered entrance animations
        runEntranceAnimations(v);

        return v;
    }

    private void runEntranceAnimations(View root) {
        View thumbnailCard = root.findViewById(R.id.thumbnailCard);
        View animalLabel = root.findViewById(R.id.txtAnimalName);
        View mainImageCard = root.findViewById(R.id.mainImageCard);

        thumbnailCard.setAlpha(0f);
        animalLabel.setAlpha(0f);
        mainImageCard.setAlpha(0f);

        Handler handler = new Handler();

        handler.postDelayed(() -> {
            thumbnailCard.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(getContext(), R.anim.fade_in_slide_down);
            thumbnailCard.startAnimation(anim);
        }, 100);

        handler.postDelayed(() -> {
            animalLabel.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(getContext(), R.anim.fade_in_slide_down);
            animalLabel.startAnimation(anim);
        }, 300);

        handler.postDelayed(() -> {
            mainImageCard.setAlpha(1f);
            Animation anim = AnimationUtils.loadAnimation(getContext(), R.anim.scale_up_fade_in);
            mainImageCard.startAnimation(anim);
        }, 500);
    }

    class AnimalAdapter extends RecyclerView.Adapter<AnimalAdapter.ViewHolder> {

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ImageView iv = new ImageView(getContext());
            int size = (int) (105 * getResources().getDisplayMetrics().density);
            RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(size, size);
            int margin = (int) (6 * getResources().getDisplayMetrics().density);
            params.setMargins(margin, margin, margin, margin);
            iv.setLayoutParams(params);
            iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            iv.setPadding(8, 8, 8, 8);
            iv.setBackgroundResource(itemBackground);
            return new ViewHolder(iv);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.iv.setImageResource(animal[position]);

            // Staggered entrance animation for each item
            Animation itemAnim = AnimationUtils.loadAnimation(getContext(), R.anim.scale_up_fade_in);
            itemAnim.setStartOffset(position * 80L);
            holder.iv.startAnimation(itemAnim);

            holder.iv.setOnClickListener(v -> {
                // Bounce animation on click
                Animation anim = AnimationUtils.loadAnimation(getContext(), R.anim.bounce);
                v.startAnimation(anim);

                // Update the main image with animation
                iv.animate().alpha(0f).setDuration(150).withEndAction(() -> {
                    iv.setImageResource(animal[position]);
                    iv.animate().alpha(1f).setDuration(250).start();
                }).start();

                // Update animal name label
                if (position < animalNames.length) {
                    txtAnimalName.setText(animalNames[position]);
                }

                // Animate the main image card
                View mainCard = getView() != null ? getView().findViewById(R.id.mainImageCard) : null;
                if (mainCard != null) {
                    Animation scaleAnim = AnimationUtils.loadAnimation(getContext(), R.anim.scale_up_fade_in);
                    mainCard.startAnimation(scaleAnim);
                }

                int id3 = getResources().getIdentifier(
                        "a" + (position + 1) + "_sound",
                        "raw",
                        getContext().getPackageName()
                );
                int id1 = getResources().getIdentifier(
                        "a" + (position + 1),
                        "raw",
                        getContext().getPackageName()
                );

                if (id1 == 0 || id3 == 0) {
                    Toast.makeText(getContext(),
                            "Audio missing for animal " + (position + 1),
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                MediaPlayer mp1 = MediaPlayer.create(getContext(), id1);
                MediaPlayer mp3 = MediaPlayer.create(getContext(), id3);

                mp1.start();
                mp1.setOnCompletionListener(mp -> mp3.start());
                mp3.setOnCompletionListener(mp -> {
                    mp1.release();
                    mp3.release();
                });
            });
        }

        @Override
        public int getItemCount() {
            return animal.length;
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView iv;
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                iv = (ImageView) itemView;
            }
        }
    }
}
