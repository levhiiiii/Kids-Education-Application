package com.example.kidseducationalapp;

import android.content.Context;
import android.content.Intent;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;

public class Flowerimg extends BaseAdapter {

    Context context;
    int[] images;
    String[] names;

    public Flowerimg(Context context, int[] images, String[] names) {
        this.context = context;
        this.images = images;
        this.names = names;
    }

    @Override
    public int getCount() {
        return images.length;
    }

    @Override
    public Object getItem(int position) {
        return images[position];
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp,
                context.getResources().getDisplayMetrics());
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        LinearLayout container;
        ImageView imageView;

        if (convertView == null) {
            int itemHeightPx = dpToPx(130);
            int paddingPx = dpToPx(6);

            container = new LinearLayout(context);
            container.setLayoutParams(
                    new GridView.LayoutParams(
                            GridView.LayoutParams.MATCH_PARENT,
                            itemHeightPx)
            );
            container.setGravity(android.view.Gravity.CENTER);
            container.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);
            container.setBackgroundResource(R.drawable.bg_flower_grid_item);
            container.setElevation(dpToPx(4));
            container.setClipChildren(true);
            container.setClipToPadding(true);

            imageView = new ImageView(context);
            imageView.setLayoutParams(
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.MATCH_PARENT)
            );
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            imageView.setTag("image");
            container.addView(imageView);
        } else {
            container = (LinearLayout) convertView;
            imageView = container.findViewWithTag("image");
        }

        imageView.setImageResource(images[position]);

        // Click handler with bounce animation
        container.setOnClickListener(v -> {
            Animation bounce = AnimationUtils.loadAnimation(context, R.anim.bounce);
            v.startAnimation(bounce);

            bounce.setAnimationListener(new Animation.AnimationListener() {
                @Override
                public void onAnimationStart(Animation animation) {}

                @Override
                public void onAnimationEnd(Animation animation) {
                    Intent intent = new Intent(context, Flower.class);
                    intent.putExtra("name", names[position]);
                    context.startActivity(intent);
                }

                @Override
                public void onAnimationRepeat(Animation animation) {}
            });
        });

        return container;
    }
}
