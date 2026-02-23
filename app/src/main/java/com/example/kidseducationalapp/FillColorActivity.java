package com.example.kidseducationalapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class FillColorActivity extends AppCompatActivity {

    int[] images = {
            R.drawable.bc,
            R.drawable.tutor,
            R.drawable.bolls,
            R.drawable.buterfly,
            R.drawable.cats,
            R.drawable.doll,
            R.drawable.eroplain,
            R.drawable.fish,
            R.drawable.ice
    };

    private int lastAnimatedPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fill_color);

        // Entrance animation for the title
        findViewById(R.id.txtTitle).startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down));

        // Back button with slide transition
        findViewById(R.id.btnBack).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        RecyclerView recyclerView = findViewById(R.id.recyclerAnimals);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        recyclerView.setAdapter(new RecyclerView.Adapter<AnimalVH>() {

            @NonNull
            @Override
            public AnimalVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View v = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.animal_item, parent, false);
                return new AnimalVH(v);
            }

            @Override
            public void onBindViewHolder(@NonNull AnimalVH holder, int position) {
                holder.img.setImageResource(images[position]);

                // Entrance animation for each item
                if (position > lastAnimatedPosition) {
                    holder.itemView.setAlpha(0f);
                    holder.itemView.setTranslationY(80f);
                    holder.itemView.animate()
                            .alpha(1f)
                            .translationY(0f)
                            .setDuration(400)
                            .setStartDelay(position * 80L)
                            .start();
                    lastAnimatedPosition = position;
                }

                holder.itemView.setOnClickListener(v -> {
                    v.startAnimation(AnimationUtils.loadAnimation(
                            FillColorActivity.this, R.anim.bounce));
                    v.postDelayed(() -> {
                        Intent i = new Intent(FillColorActivity.this, FillActivity.class);
                        i.putExtra("index", position);
                        startActivity(i);
                        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
                    }, 200);
                });
            }

            @Override
            public int getItemCount() {
                return images.length;
            }
        });

        // Entrance animation for the recycler view
        recyclerView.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in));
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    static class AnimalVH extends RecyclerView.ViewHolder {
        ImageView img;

        AnimalVH(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgAnimal);
        }
    }
}
