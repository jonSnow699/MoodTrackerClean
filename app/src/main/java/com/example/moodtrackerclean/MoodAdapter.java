package com.example.moodtrackerclean;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MoodAdapter extends RecyclerView.Adapter<MoodAdapter.ViewHolder> {

    List<MoodEntity> list;

    public MoodAdapter(List<MoodEntity> list) {
        this.list = list;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_mood, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        MoodEntity mood = list.get(position);

        holder.moodText.setText(mood.mood);
        holder.noteText.setText(mood.note);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView moodText, noteText;

        public ViewHolder(View itemView) {
            super(itemView);
            moodText = itemView.findViewById(R.id.moodText);
            noteText = itemView.findViewById(R.id.noteText);
        }
    }
}