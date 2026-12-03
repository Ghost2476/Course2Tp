package com.example.course2tp.data.repo;

import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;
import android.util.Patterns;

import com.example.course2tp.core.PasswordHasher;
import com.example.course2tp.data.AppDatabase;
import com.example.course2tp.data.model.User;

import java.util.Locale;

public class AuthRepository {
    public static final int OK = 0;
    public static final int EMAIL_TAKEN = 1;
    public static final int INVALID = 2;

    private final AppDatabase db;

    public AuthRepository(Context context) {
        db = AppDatabase.getInstance(context);
    }

    public int signUp(String name, String email, String password, String role) {
        String cleanName = name == null ? "" : name.trim();
        String cleanEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (cleanName.isEmpty()
                || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches()
                || password == null || password.length() < 6) {
            return INVALID;
        }
        if (db.userDao().findByEmail(cleanEmail) != null) return EMAIL_TAKEN;

        User user = new User();
        user.name = cleanName;
        user.email = cleanEmail;
        user.role = role;
        user.salt = PasswordHasher.newSalt();
        user.passwordHash = PasswordHasher.hash(password, user.salt);
        try {
            db.userDao().insert(user);
        } catch (SQLiteConstraintException e) {
            return EMAIL_TAKEN;
        }
        return OK;
    }

    public User login(String email, String password) {
        if (email == null || password == null) return null;
        User user = db.userDao().findByEmail(email.trim().toLowerCase(Locale.ROOT));
        if (user == null) return null;
        return PasswordHasher.matches(password, user.salt, user.passwordHash) ? user : null;
    }

    public User getUser(long id) {
        return db.userDao().getById(id);
    }
}