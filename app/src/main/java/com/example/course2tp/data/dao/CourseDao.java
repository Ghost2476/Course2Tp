package com.example.course2tp.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.course2tp.data.model.CourseDocument;
import java.util.List;

@Dao
public interface CourseDao {
    @Insert long insert(CourseDocument course);
    @Update void update(CourseDocument course);

    @Query("SELECT * FROM courses WHERE subjectId = :subjectId ORDER BY title")
    List<CourseDocument> getBySubject(long subjectId);

    @Query("SELECT * FROM courses WHERE id = :id")
    CourseDocument getById(long id);

    @Delete void delete(CourseDocument course);
}