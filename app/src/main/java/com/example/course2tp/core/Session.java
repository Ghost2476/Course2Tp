package com.example.course2tp.core;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.course2tp.data.model.User;

public final class Session {
    private static final String FILE = "session";
    private static final String KEY_USER = "user_id";
    private static final String KEY_ROLE = "role";

    private Session() { }

    public static void start(Context context, User user) {
        prefs(context).edit().putLong(KEY_USER, user.id).putString(KEY_ROLE, user.role).apply();
    }

    public static long userId(Context context) {
        return prefs(context).getLong(KEY_USER, -1);
    }

    public static String role(Context context) {
        return prefs(context).getString(KEY_ROLE, null);
    }

    public static boolean isLoggedIn(Context context) {
        return userId(context) != -1;
    }

    public static void end(Context context) {
        prefs(context).edit().clear().apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext()
                .getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }
}