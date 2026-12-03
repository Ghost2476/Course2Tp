package com.example.course2tp.ui.common;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.text.style.BulletSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.LeadingMarginSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;

import com.example.course2tp.R;
import com.example.course2tp.importer.StatementParser;
import com.google.android.material.color.MaterialColors;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class StatementFormatter {
    private static final Pattern CODE = Pattern.compile(
            "\\b[A-Za-z]+_[A-Za-z0-9_]+\\b|\\([^()]*[*/+=^][^()]*\\)");

    private StatementFormatter() { }

    public static CharSequence format(Context context, String statement) {
        StatementParser.Parts p = StatementParser.parse(statement);
        SpannableStringBuilder out = new SpannableStringBuilder();
        int accent = MaterialColors.getColor(context,
                android.R.attr.colorPrimary, Color.BLUE);
        int tint = (accent & 0x00FFFFFF) | 0x1A000000;

        if (!p.task.isEmpty()) {
            heading(out, context.getString(R.string.stmt_task), accent);
            for (String line : p.task) paragraph(out, line, tint, false);
        }
        if (!p.requirements.isEmpty()) {
            heading(out, context.getString(R.string.stmt_requirements), accent);
            for (StatementParser.Item item : p.requirements) {
                int start = out.length();
                out.append(item.text);
                highlight(out, start, tint);
                out.append('\n');
                if (item.level > 1) {
                    out.setSpan(new LeadingMarginSpan.Standard(dp(context, 20)),
                            start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
                out.setSpan(new BulletSpan(dp(context, 10), accent),
                        start, out.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        if (!p.alsoDo.isEmpty()) {
            heading(out, context.getString(R.string.stmt_also), accent);
            for (String line : p.alsoDo) paragraph(out, line, tint, false);
        }
        if (!p.notes.isEmpty()) {
            heading(out, context.getString(R.string.stmt_note), accent);
            for (String line : p.notes) paragraph(out, line, tint, true);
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

    private static void paragraph(SpannableStringBuilder out, String text, int tint,
                                  boolean italic) {
        int start = out.length();
        out.append(text);
        highlight(out, start, tint);
        if (italic) {
            out.setSpan(new StyleSpan(Typeface.ITALIC), start, out.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        out.append('\n');
    }

    private static void highlight(SpannableStringBuilder out, int start, int tint) {
        Matcher m = CODE.matcher(out.subSequence(start, out.length()));
        while (m.find()) {
            out.setSpan(new TypefaceSpan("monospace"), start + m.start(), start + m.end(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            out.setSpan(new BackgroundColorSpan(tint), start + m.start(), start + m.end(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}