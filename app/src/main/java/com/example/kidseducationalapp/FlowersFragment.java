package com.example.kidseducationalapp;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.GridView;

import androidx.fragment.app.Fragment;

public class FlowersFragment extends Fragment {

    int[] flower = {
            R.drawable.rose2,
            R.drawable.lotus,
            R.drawable.sunflower,
            R.drawable.lily,
            R.drawable.tulip,
            R.drawable.orchidsflower,
            R.drawable.marigold,
            R.drawable.jasmine,
            R.drawable.hibiscus,
            R.drawable.dhalia,
            R.drawable.rose1,
            R.drawable.lily,
            R.drawable.tulip,
            R.drawable.orchidsflower,
            R.drawable.marigold,
            R.drawable.jasmine,
            R.drawable.hibiscus,
            R.drawable.dhalia,
            R.drawable.rose2,
            R.drawable.lotus,
            R.drawable.sunflower,
            R.drawable.lily,
            R.drawable.tulip,
            R.drawable.orchidsflower,
            R.drawable.marigold,
            R.drawable.jasmine,
            R.drawable.hibiscus,
            R.drawable.dhalia,

    };
    String[] flowerNames = {
            "rose2", "lotus", "sunflower", "lily", "tulip",
            "orchidsflower", "marigold", "jasmine", "hibiscus", "dhalia", "rose1", "lily", "tulip", "orchidsflower", "marigold", "jasmine", "hibiscus", "dhalia", "rose2", "lotus", "sunflower", "lily", "tulip", "orchidsflower", "marigold", "jasmine", "hibiscus", "dhalia", "rose2", "lotus", "sunflower", "lily", "tulip", "orchidsflower", "marigold", "jasmine", "hibiscus", "dhalia"
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_flowers, container, false);
        GridView gridView = view.findViewById(R.id.gridview1);
        Flowerimg adapter = new Flowerimg(getContext(), flower, flowerNames);
        gridView.setAdapter(adapter);

        // Entrance animation for grid items
        LayoutAnimationController animController = AnimationUtils
                .loadLayoutAnimation(getContext(), R.anim.layout_grid_scale_up);
        gridView.setLayoutAnimation(animController);

        return view;
    }
}
