package com.example.course2tp.data.repo;

import android.content.Context;

import com.example.course2tp.core.JoinCodes;
import com.example.course2tp.data.AppDatabase;
import com.example.course2tp.data.model.Enrollment;
import com.example.course2tp.data.model.Subject;

import java.util.List;

public class SubjectRepository {
    public static final int JOIN_OK = 0;
    public static final int JOIN_UNKNOWN_CODE = 1;
    public static final int JOIN_ALREADY = 2;

    private final AppDatabase db;

    public SubjectRepository(Context context) {
        db = AppDatabase.getInstance(context);
    }

    public Subject create(long teacherId, String name) {
        for (int attempt = 0; attempt < 20; attempt++) {
            String code = JoinCodes.generate();
            if (db.subjectDao().getByJoinCode(code) == null) {
                Subject subject = new Subject();
                subject.name = name.trim();
                subject.teacherId = teacherId;
                subject.joinCode = code;
                subject.id = db.subjectDao().insert(subject);
                return subject;
            }
        }
        throw new IllegalStateException("Could not generate a unique join code");
    }

    public int join(long studentId, String rawCode) {
        Subject subject = db.subjectDao().getByJoinCode(JoinCodes.normalize(rawCode));
        if (subject == null) return JOIN_UNKNOWN_CODE;
        Enrollment enrollment = new Enrollment();
        enrollment.userId = studentId;
        enrollment.subjectId = subject.id;
        return db.enrollmentDao().insert(enrollment) == -1 ? JOIN_ALREADY : JOIN_OK;
    }

    public Subject getSubject(long id) {
        return db.subjectDao().getById(id);
    }

    public List<Subject> getForTeacher(long teacherId) {
        return db.subjectDao().getByTeacher(teacherId);
    }

    public List<Subject> getForStudent(long studentId) {
        return db.subjectDao().getForStudent(studentId);
    }
}