package com.example.kidseducationalapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

public class FruitFragment extends Fragment {

    String[] fruits = {
            "Apple", "Banana", "Grape", "Mango",
            "Orange", "Blueberry", "Raspberry"
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_fruit, container, false);
        ListView listView = v.findViewById(R.id.listView1);

        // Custom adapter using styled item layout
        BaseAdapter adapter = new BaseAdapter() {
            @Override
            public int getCount() {
                return fruits.length;
            }

            @Override
            public Object getItem(int position) {
                return fruits[position];
            }

            @Override
            public long getItemId(int position) {
                return position;
            }

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View itemView;
                if (convertView == null) {
                    itemView = LayoutInflater.from(getContext())
                            .inflate(R.layout.item_fruit_list, parent, false);
                } else {
                    itemView = convertView;
                }
                TextView tv = itemView.findViewById(R.id.tvFruitName);
                tv.setText(fruits[position]);
                return itemView;
            }
        };

        listView.setAdapter(adapter);

        // Entrance animation for list items
        LayoutAnimationController animController = AnimationUtils
                .loadLayoutAnimation(getContext(), R.anim.layout_list_fall_down);
        listView.setLayoutAnimation(animController);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            // Tap animation
            view.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80)
                    .withEndAction(() -> view.animate().scaleX(1f).scaleY(1f).setDuration(80).start())
                    .start();

            Intent intent = new Intent(getActivity(), FruitActivity.class);

            // ONLY FIX: lowercase
            intent.putExtra("fruit", fruits[position].toLowerCase());

            startActivity(intent);
        });

        return v;
    }
}
