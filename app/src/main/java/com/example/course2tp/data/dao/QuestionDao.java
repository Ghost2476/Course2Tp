package com.example.course2tp.data.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.course2tp.data.model.Question;
import java.util.List;

@Dao
public interface QuestionDao {
    @Insert long insert(Question question);
    @Update void update(Question question);
    @Delete void delete(Question question);

    @Query("SELECT * FROM questions WHERE exerciseId = :exerciseId ORDER BY position")
    List<Question> getByExercise(long exerciseId);

    @Query("SELECT q.* FROM questions q JOIN exercises e ON q.exerciseId = e.id "
            + "WHERE e.practicalWorkId = :workId ORDER BY e.number, q.position")
    List<Question> getByWork(long workId);

    @Query("SELECT * FROM questions WHERE id = :id")
    Question getById(long id);
}