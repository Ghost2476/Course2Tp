package com.example.course2tp.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.course2tp.data.model.Exercise;
import java.util.List;

@Dao
public interface ExerciseDao {
    @Insert long insert(Exercise exercise);
    @Update void update(Exercise exercise);

    @Query("SELECT * FROM exercises WHERE practicalWorkId = :workId ORDER BY number")
    List<Exercise> getByWork(long workId);

    @Query("SELECT * FROM exercises WHERE id = :id")
    Exercise getById(long id);

    @Query("DELETE FROM exercises WHERE practicalWorkId = :workId")
    void deleteByWork(long workId);

    @Delete void delete(Exercise exercise);
}