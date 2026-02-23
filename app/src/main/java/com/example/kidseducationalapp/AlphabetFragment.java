package com.example.kidseducationalapp;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.TextView;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AlphabetFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AlphabetFragment extends Fragment {

    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;

    public AlphabetFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment AlphabetFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static AlphabetFragment newInstance(String param1, String param2) {
        AlphabetFragment fragment = new AlphabetFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_alphabet, container, false);

        String alpha[] = new String[26];
        for (int i = 0, j = 65; i < 26; i++, j++) {
            alpha[i] = Character.toString((char) j);
        }

        GridView gv = view.findViewById(R.id.gridview1);

        // Custom adapter using styled item layout
        BaseAdapter adapter = new BaseAdapter() {
            @Override
            public int getCount() {
                return alpha.length;
            }

            @Override
            public Object getItem(int position) {
                return alpha[position];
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
                            .inflate(R.layout.item_alphabet_grid, parent, false);
                } else {
                    itemView = convertView;
                }
                TextView tv = itemView.findViewById(R.id.tvAlphabetLetter);
                tv.setText(alpha[position]);
                return itemView;
            }
        };
        gv.setAdapter(adapter);

        // Entrance animation for grid items
        LayoutAnimationController animController = AnimationUtils
                .loadLayoutAnimation(getContext(), R.anim.layout_grid_scale_up);
        gv.setLayoutAnimation(animController);

        gv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // Bounce effect on tap
                view.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100)
                        .withEndAction(() -> view.animate().scaleX(1f).scaleY(1f).setDuration(100).start())
                        .start();

                Intent i1 = new Intent(getContext(), Alphalatter.class);
                i1.putExtra("name", alpha[position]);
                startActivity(i1);
            }


        });

        return view;

    }
}
