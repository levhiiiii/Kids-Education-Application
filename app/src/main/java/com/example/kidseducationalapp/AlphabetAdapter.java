package com.example.kidseducationalapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class AlphabetAdapter extends RecyclerView.Adapter<AlphabetAdapter.ViewHolder> {

    private final char[] letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_alphabet, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        char letter = letters[position];
        holder.tvLetter.setText(String.valueOf(letter));

        // Add click listener to open AlphabetDrawActivity with the selected letter
        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, AlphabetDrawActivity.class);
            intent.putExtra("LETTER", String.valueOf(letter));
            context.startActivity(intent);
        });
    }



    @Override
    public int getItemCount() {
        return letters.length;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvLetter;

        ViewHolder(View itemView) {
            super(itemView);
            tvLetter = itemView.findViewById(R.id.txtLetter);
        }
    }
}