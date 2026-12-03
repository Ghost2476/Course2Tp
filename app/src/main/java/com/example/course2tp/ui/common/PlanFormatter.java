package com.example.course2tp.ui.common;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;

import com.example.course2tp.R;
import com.example.course2tp.ai.AiCoach;
import com.google.android.material.color.MaterialColors;

import java.util.Locale;

public final class PlanFormatter {
    private PlanFormatter() { }

    public static CharSequence format(Context context, AiCoach.Reply r) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        int accent = MaterialColors.getColor(context, android.R.attr.colorPrimary, Color.BLUE);
        int tint = (accent & 0x00FFFFFF) | 0x1A000000;

        if (!r.text.isEmpty()) {
            int start = out.length();
            out.append(r.text);
            out.setSpan(new StyleSpan(Typeface.BOLD), start, out.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            out.append('\n');
        }
        if (!r.diagram.isEmpty()) {
            heading(out, context.getString(R.string.ws_plan_structure), accent);
            mono(out, r.diagram, tint);
        }
        if (!r.skeleton.isEmpty()) {
            heading(out, context.getString(R.string.ws_plan_skeleton), accent);
            mono(out, r.skeleton, tint);
        }
        if (!r.questions.isEmpty()) {
            heading(out, context.getString(R.string.ws_plan_questions), accent);
            for (String q : r.questions) out.append("• ").append(q).append('\n');
        }
        while (out.length() > 0 && out.charAt(out.length() - 1) == '\n') {
            out.delete(out.length() - 1, out.length());
        }
        return out;
    }

    private static void heading(SpannableStringBuilder out, String label, int accent) {
        if (out.length() > 0) out.append('\n');
        int start = out.length();
        out.append(label.toUpperCase(Locale.getDefault()));
        out.setSpan(new StyleSpan(Typeface.BOLD), start, out.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.setSpan(new ForegroundColorSpan(accent), start, out.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.setSpan(new RelativeSizeSpan(0.8f), start, out.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.append('\n');
    }

    private static void mono(SpannableStringBuilder out, String text, int tint) {
        int start = out.length();
        out.append(text);
        out.setSpan(new TypefaceSpan("monospace"), start, out.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.setSpan(new BackgroundColorSpan(tint), start, out.length(),
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        out.append('\n');
    }
}