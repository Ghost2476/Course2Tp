package com.example.course2tp.ui.common;

import android.content.Context;
import android.text.TextUtils;

import com.example.course2tp.R;
import com.example.course2tp.importer.ImportReport;

public final class ImportMessages {
    private ImportMessages() { }

    public static String describe(Context context, ImportReport r, boolean course) {
        if (r.failed) return context.getString(R.string.import_parse_failed);
        if (r.noText) return context.getString(R.string.import_no_text);
        if (r.noneFound) {
            return context.getString(course ? R.string.import_none_course : R.string.import_none_tp);
        }
        String message = context.getString(
                course ? R.string.import_course_ok : R.string.import_tp_ok, r.items);
        if (!r.missingNumbers.isEmpty()) {
            message += "\n" + context.getString(R.string.import_gap,
                    TextUtils.join(", ", r.missingNumbers));
        }
        return message;
    }
    public static void showResult(Context context, String message) {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(context)
                .setTitle(R.string.import_result_title)
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}