package com.example.course2tp.data.repo;

import android.content.Context;

import com.example.course2tp.data.AppDatabase;
import com.example.course2tp.data.model.Attempt;

import java.util.List;

public class AttemptRepository {
    private final AppDatabase db;

    public AttemptRepository(Context context) {
        db = AppDatabase.getInstance(context);
    }

    public List<Attempt> getForWork(long userId, long workId) {
        return db.attemptDao().getByUserAndWork(userId, workId);
    }

    public void save(long userId, long questionId, String answer, String verdict,
                     String feedback) {
        Attempt attempt = db.attemptDao().find(userId, questionId);
        boolean isNew = attempt == null;
        if (isNew) {
            attempt = new Attempt();
            attempt.userId = userId;
            attempt.questionId = questionId;
        }
        attempt.answerText = answer;
        attempt.verdict = verdict;
        attempt.feedback = feedback;
        attempt.updatedAt = System.currentTimeMillis();
        if (isNew) attempt.id = db.attemptDao().insert(attempt);
        else db.attemptDao().update(attempt);
    }
    public void saveImage(long userId, long questionId, String path) {
        Attempt attempt = db.attemptDao().find(userId, questionId);
        boolean isNew = attempt == null;
        if (isNew) {
            attempt = new Attempt();
            attempt.userId = userId;
            attempt.questionId = questionId;
        }
        attempt.imagePath = path;
        attempt.updatedAt = System.currentTimeMillis();
        if (isNew) attempt.id = db.attemptDao().insert(attempt);
        else db.attemptDao().update(attempt);
    }
}