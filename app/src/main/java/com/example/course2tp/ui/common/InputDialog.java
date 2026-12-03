package com.example.course2tp.ui.common;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.StringRes;

import com.example.course2tp.R;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.function.Consumer;

public final class InputDialog {
    private InputDialog() { }

    public static void show(Context context, @StringRes int title,
                            @StringRes int hint, Consumer<String> onOk) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_input, null);
        TextInputLayout layout = view.findViewById(R.id.inputLayout);
        TextInputEditText input = view.findViewById(R.id.input);
        layout.setHint(context.getString(hint));

        new MaterialAlertDialogBuilder(context)
                .setTitle(title)
                .setView(view)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    String value = input.getText() == null
                            ? "" : input.getText().toString().trim();
                    if (!value.isEmpty()) onOk.accept(value);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}