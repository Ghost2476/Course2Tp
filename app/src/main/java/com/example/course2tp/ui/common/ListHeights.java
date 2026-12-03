package com.example.course2tp.ui.common;

import android.view.View;
import android.view.ViewGroup;
import android.widget.ListAdapter;
import android.widget.ListView;

public final class ListHeights {
    private ListHeights() { }

    public static void fit(ListView list) {
        list.setNestedScrollingEnabled(false);
        list.setVerticalScrollBarEnabled(false);
        list.setOverScrollMode(View.OVER_SCROLL_NEVER);
        list.post(() -> {
            ListAdapter adapter = list.getAdapter();
            if (adapter == null) return;
            int widthSpec = View.MeasureSpec.makeMeasureSpec(
                    list.getWidth(), View.MeasureSpec.EXACTLY);
            int total = 0;
            for (int i = 0; i < adapter.getCount(); i++) {
                View row = adapter.getView(i, null, list);
                row.measure(widthSpec, View.MeasureSpec.UNSPECIFIED);
                total += row.getMeasuredHeight();
                ViewGroup.LayoutParams lp = row.getLayoutParams();
                if (lp instanceof ViewGroup.MarginLayoutParams) {
                    total += ((ViewGroup.MarginLayoutParams) lp).topMargin
                            + ((ViewGroup.MarginLayoutParams) lp).bottomMargin;
                }
            }
            total += list.getDividerHeight() * Math.max(0, adapter.getCount() - 1);
            ViewGroup.LayoutParams params = list.getLayoutParams();
            params.height = total;
            list.setLayoutParams(params);
        });
    }
}