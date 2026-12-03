package com.example.course2tp.ui.common;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.course2tp.R;

import java.util.List;

public final class CardList {
    private final LinearLayout container;
    private final CardAdapter.OnItemClick click;
    private CardAdapter.OnItemClick longClick;

    public CardList(LinearLayout container, CardAdapter.OnItemClick click) {
        this.container = container;
        this.click = click;
    }

    public void setOnItemLongClick(CardAdapter.OnItemClick listener) {
        this.longClick = listener;
    }

    public void submit(List<CardItem> items) {
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(container.getContext());
        for (CardItem item : items) {
            View view = inflater.inflate(R.layout.item_card, container, false);
            ((TextView) view.findViewById(R.id.cardTitle)).setText(item.title);
            TextView subtitle = view.findViewById(R.id.cardSubtitle);
            boolean hasSubtitle = item.subtitle != null && !item.subtitle.isEmpty();
            subtitle.setVisibility(hasSubtitle ? View.VISIBLE : View.GONE);
            subtitle.setText(item.subtitle);
            view.setOnClickListener(v -> click.onClick(item));
            view.setOnLongClickListener(v -> {
                if (longClick == null) return false;
                longClick.onClick(item);
                return true;
            });
            container.addView(view);
        }
    }
}