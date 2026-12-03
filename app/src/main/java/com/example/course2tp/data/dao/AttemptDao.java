package com.example.course2tp.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.course2tp.data.model.Attempt;
import java.util.List;

@Dao
public interface AttemptDao {
    @Insert long insert(Attempt attempt);
    @Update void update(Attempt attempt);

    @Query("SELECT * FROM attempts WHERE userId = :userId AND questionId = :questionId LIMIT 1")
    Attempt find(long userId, long questionId);

    @Query("SELECT a.* FROM attempts a JOIN questions q ON a.questionId = q.id "
            + "JOIN exercises e ON q.exerciseId = e.id "
            + "WHERE a.userId = :userId AND e.practicalWorkId = :workId")
    List<Attempt> getByUserAndWork(long userId, long workId);
}