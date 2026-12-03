package com.example.course2tp.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.course2tp.data.model.PracticalWork;
import java.util.List;

@Dao
public interface PracticalWorkDao {
    @Insert long insert(PracticalWork work);
    @Update void update(PracticalWork work);

    @Query("SELECT * FROM practical_works WHERE subjectId = :subjectId ORDER BY title")
    List<PracticalWork> getBySubject(long subjectId);

    @Query("SELECT * FROM practical_works WHERE id = :id")
    PracticalWork getById(long id);

    @Delete void delete(PracticalWork work);

    @Query("UPDATE practical_works SET courseId = 0 WHERE courseId = :courseId")
    void clearCourse(long courseId);
}