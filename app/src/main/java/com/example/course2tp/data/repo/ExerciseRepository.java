package com.example.course2tp.data.repo;

import android.content.Context;

import com.example.course2tp.data.AppDatabase;
import com.example.course2tp.data.model.Exercise;
import com.example.course2tp.data.model.PracticalWork;
import com.example.course2tp.data.model.Question;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ExerciseRepository {
    private final AppDatabase db;

    public ExerciseRepository(Context context) {
        db = AppDatabase.getInstance(context);
    }

    public PracticalWork getWork(long id) {
        return db.practicalWorkDao().getById(id);
    }

    public void updateWork(PracticalWork work) {
        db.practicalWorkDao().update(work);
    }

    public List<Exercise> getExercises(long workId) {
        return db.exerciseDao().getByWork(workId);
    }

    public Exercise getExercise(long id) {
        return db.exerciseDao().getById(id);
    }

    public List<Question> getQuestions(long exerciseId) {
        return db.questionDao().getByExercise(exerciseId);
    }

    public long insertNew(Exercise exercise, boolean drawing) {
        List<Exercise> existing = db.exerciseDao().getByWork(exercise.practicalWorkId);
        exercise.number = existing.isEmpty() ? 1 : existing.get(existing.size() - 1).number + 1;
        long id = db.exerciseDao().insert(exercise);
        Question q = new Question();
        q.exerciseId = id;
        q.text = exercise.statement;
        q.referenceAnswer = exercise.solutionText;
        q.checkMode = drawing ? Question.MODE_SELF_CHECK : Question.MODE_AI_TEXT;
        db.questionDao().insert(q);
        return id;
    }

    public void saveEdits(Exercise exercise, boolean drawing) {
        db.runInTransaction(() -> {
            db.exerciseDao().update(exercise);
            List<Question> questions = db.questionDao().getByExercise(exercise.id);
            String mode = drawing ? Question.MODE_SELF_CHECK : Question.MODE_AI_TEXT;
            for (Question q : questions) {
                q.checkMode = mode;
                if (questions.size() == 1) {
                    q.text = exercise.statement;
                    q.referenceAnswer = exercise.solutionText;
                }
                db.questionDao().update(q);
            }
        });
    }

    public void saveAll(Exercise exercise, List<Question> questions, boolean drawing) {
        db.runInTransaction(() -> {
            db.exerciseDao().update(exercise);
            String mode = drawing ? Question.MODE_SELF_CHECK : Question.MODE_AI_TEXT;
            Set<Long> keep = new HashSet<>();
            int position = 0;
            for (Question q : questions) {
                q.exerciseId = exercise.id;
                q.position = position++;
                q.checkMode = mode;
                if (q.id == 0) q.id = db.questionDao().insert(q);
                else db.questionDao().update(q);
                keep.add(q.id);
            }
            for (Question old : db.questionDao().getByExercise(exercise.id)) {
                if (!keep.contains(old.id)) db.questionDao().delete(old);
            }
        });
    }

    public void delete(Exercise exercise) {
        db.exerciseDao().delete(exercise);
    }
}