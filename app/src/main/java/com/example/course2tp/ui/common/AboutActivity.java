package com.example.course2tp.ui.common;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.example.course2tp.R;
import com.example.course2tp.core.BaseActivity;
import com.google.android.material.button.MaterialButton;

public class AboutActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle(R.string.about_title);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(24), dp(56), dp(24), dp(24));

        TextView title = new TextView(this);
        title.setText(R.string.about_title);
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);

        TextView body = new TextView(this);
        body.setText(R.string.about_text);
        body.setTextSize(16);
        body.setPadding(0, dp(16), 0, dp(24));

        MaterialButton call = new MaterialButton(this);
        call.setText(R.string.about_call);
        call.setOnClickListener(v -> startActivity(
                new Intent(Intent.ACTION_DIAL, Uri.parse("tel:+21600000000"))));

        MaterialButton mail = new MaterialButton(this);
        mail.setText(R.string.about_mail);
        mail.setOnClickListener(v -> {
            Intent send = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
            send.putExtra(Intent.EXTRA_EMAIL, new String[]{"you@example.com"});
            send.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.about_title));
            startActivity(Intent.createChooser(send, getString(R.string.share_chooser)));
        });

        MaterialButton back = new MaterialButton(this);
        back.setText(R.string.about_back);
        back.setOnClickListener(v -> finish());

        root.addView(title, params(0));
        root.addView(body, params(0));
        root.addView(call, params(0));
        root.addView(mail, params(12));
        root.addView(back, params(12));

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(scroll);
        padSystemBars(scroll);
    }



    private LinearLayout.LayoutParams params(int topDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(topDp);
        return p;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}