package com.example.course2tp.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.course2tp.data.dao.*;
import com.example.course2tp.data.model.*;

@Database(entities = {User.class, Subject.class, Enrollment.class,
        CourseDocument.class, CourseSection.class, PracticalWork.class,
        Exercise.class, Question.class, Attempt.class},
        version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract UserDao userDao();
    public abstract SubjectDao subjectDao();
    public abstract EnrollmentDao enrollmentDao();
    public abstract CourseDao courseDao();
    public abstract CourseSectionDao courseSectionDao();
    public abstract PracticalWorkDao practicalWorkDao();
    public abstract ExerciseDao exerciseDao();
    public abstract QuestionDao questionDao();
    public abstract AttemptDao attemptDao();

    private static AppDatabase instance;

    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "course2tp.db")
                    .fallbackToDestructiveMigration()
                    .build();
        }
        return instance;
    }
}