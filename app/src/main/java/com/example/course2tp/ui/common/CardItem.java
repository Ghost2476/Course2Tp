package com.example.course2tp.ui.common;

public class CardItem {
    public final long id;
    public final String title;
    public final String subtitle;
    public final int kind;

    public CardItem(long id, String title, String subtitle) {
        this(id, title, subtitle, 0);
    }

    public CardItem(long id, String title, String subtitle, int kind) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.kind = kind;
    }
}