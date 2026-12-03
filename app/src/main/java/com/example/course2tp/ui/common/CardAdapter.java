package com.example.course2tp.ui.common;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.course2tp.R;

import java.util.ArrayList;
import java.util.List;

public class CardAdapter extends RecyclerView.Adapter<CardAdapter.Holder> {

    public interface OnItemClick {
        void onClick(CardItem item);
    }

    private final List<CardItem> items = new ArrayList<>();
    private final OnItemClick listener;

    public CardAdapter(OnItemClick listener) {
        this.listener = listener;
    }

    public void submit(List<CardItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_card, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        CardItem item = items.get(position);
        holder.title.setText(item.title);
        boolean hasSubtitle = item.subtitle != null && !item.subtitle.isEmpty();
        holder.subtitle.setVisibility(hasSubtitle ? View.VISIBLE : View.GONE);
        holder.subtitle.setText(item.subtitle);
        holder.itemView.setOnClickListener(v -> listener.onClick(item));

        holder.itemView.setOnLongClickListener(v -> {
            if (longListener == null) return false;
            longListener.onClick(item);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
    private OnItemClick longListener;

    public void setOnItemLongClick(OnItemClick listener) {
        this.longListener = listener;
    }
    static class Holder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView subtitle;

        Holder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.cardTitle);
            subtitle = itemView.findViewById(R.id.cardSubtitle);
        }
    }
}