package com.example.kidseducationalapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NumberAdapter extends RecyclerView.Adapter<NumberAdapter.ViewHolder> {

    Context context;
    List<String> numbers;

    // ✅ ADD: constant key (safe, no logic change)
    public static final String EXTRA_NUMBER_INDEX = "NUMBER_INDEX";
    public static final String EXTRA_NUMBER_VALUE = "NUMBER_VALUE";

    public NumberAdapter(Context context, List<String> numbers) {
        this.context = context;
        this.numbers = numbers;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_number, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        holder.txtNumber.setText(numbers.get(position));

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, NumActivity.class);
            intent.putExtra("number_index", position);
            context.startActivity(intent);
        });




    // 👉 LONG CLICK → DrawNumberActivity (trace/draw)
        holder.itemView.setOnLongClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, DrawNumberActivity.class);
            intent.putExtra(EXTRA_NUMBER_INDEX, position);
            intent.putExtra(EXTRA_NUMBER_VALUE, position + 1);
            context.startActivity(intent);
            return true;
        });
    }


    @Override
    public int getItemCount() {
        return numbers.size(); // works for 1–100
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNumber;

        ViewHolder(View itemView) {
            super(itemView);
            txtNumber = itemView.findViewById(R.id.txtNumber);
        }
    }
}
