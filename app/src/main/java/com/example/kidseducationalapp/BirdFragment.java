package com.example.kidseducationalapp;

import android.content.res.TypedArray;
import android.media.MediaPlayer;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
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
import android.widget.Toast;

public class BirdFragment extends Fragment {

    int birds[] = {
            R.drawable.hen, R.drawable.sparrow, R.drawable.dove, R.drawable.eagle,
            R.drawable.bat, R.drawable.swan, R.drawable.penguin, R.drawable.pigeon, R.drawable.owl, R.drawable.duck, R.drawable.parrot
    };

    int itemBackground = 0;
    private ImageView iv;

    public BirdFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_birds, container, false);

        // Get styled attributes for background
        TypedArray a = getActivity().obtainStyledAttributes(R.styleable.MyGallery);
        itemBackground = a.getResourceId(R.styleable.MyGallery_android_galleryItemBackground, 0);
        a.recycle();

        iv = v.findViewById(R.id.imageView3);
        iv.setImageResource(birds[0]);
        iv.setBackgroundResource(itemBackground);

        // Entrance animation for the preview card
        CardView cardPreview = v.findViewById(R.id.cardPreview);
        Animation entranceAnim = AnimationUtils.loadAnimation(getContext(), R.anim.scale_up_fade_in);
        cardPreview.startAnimation(entranceAnim);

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
                    float scale = 1 - Math.min(distance / center, 0.3f); // scale 0.7-1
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

        return v;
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
            holder.iv.setImageResource(birds[position]);

            // Staggered entrance animation for each item
            Animation itemAnim = AnimationUtils.loadAnimation(getContext(), R.anim.scale_up_fade_in);
            itemAnim.setStartOffset(position * 80L);
            holder.iv.startAnimation(itemAnim);

            holder.iv.setOnClickListener(v -> {
                Animation anim = AnimationUtils.loadAnimation(getContext(), R.anim.animal_click);
                v.startAnimation(anim);

                // Animate the preview image transition
                iv.animate().alpha(0f).setDuration(150).withEndAction(() -> {
                    iv.setImageResource(birds[position]);
                    iv.animate().alpha(1f).setDuration(250).start();
                }).start();

                int id3 = getResources().getIdentifier(
                        "b" + (position + 1) + "_bird",
                        "raw",
                        getContext().getPackageName()
                );
                int id1 = getResources().getIdentifier(
                        "b" + (position + 1),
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
            return birds.length;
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
