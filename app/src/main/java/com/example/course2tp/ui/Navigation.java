package com.example.course2tp.ui;

import android.content.Context;
import android.content.Intent;

import com.example.course2tp.core.Session;
import com.example.course2tp.data.model.User;
import com.example.course2tp.ui.auth.LoginActivity;
import com.example.course2tp.ui.student.StudentHomeActivity;
import com.example.course2tp.ui.teacher.TeacherHomeActivity;

public final class Navigation {
    private Navigation() { }

    public static void openHome(Context from, String role) {
        Class<?> target = User.ROLE_TEACHER.equals(role)
                ? TeacherHomeActivity.class : StudentHomeActivity.class;
        startClearingTask(from, target);
    }

    public static void logout(Context from) {
        Session.end(from);
        startClearingTask(from, LoginActivity.class);
    }

    private static void startClearingTask(Context from, Class<?> target) {
        Intent intent = new Intent(from, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        from.startActivity(intent);
    }
}