package com.example.course2tp.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.course2tp.data.model.Subject;
import java.util.List;

@Dao
public interface SubjectDao {
    @Insert long insert(Subject subject);

    @Query("SELECT * FROM subjects WHERE id = :id")
    Subject getById(long id);

    @Query("SELECT * FROM subjects WHERE joinCode = :code LIMIT 1")
    Subject getByJoinCode(String code);

    @Query("SELECT * FROM subjects WHERE teacherId = :teacherId ORDER BY name")
    List<Subject> getByTeacher(long teacherId);

    @Query("SELECT s.* FROM subjects s JOIN enrollments e ON e.subjectId = s.id "
            + "WHERE e.userId = :userId ORDER BY s.name")
    List<Subject> getForStudent(long userId);
}