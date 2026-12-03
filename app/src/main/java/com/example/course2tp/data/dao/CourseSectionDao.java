package com.example.course2tp.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.course2tp.data.model.CourseSection;
import java.util.List;

@Dao
public interface CourseSectionDao {
    @Insert long insert(CourseSection section);

    @Query("SELECT * FROM course_sections WHERE courseId = :courseId ORDER BY id")
    List<CourseSection> getByCourse(long courseId);

    @Query("SELECT s.* FROM course_sections s JOIN courses c ON s.courseId = c.id "
            + "WHERE c.subjectId = :subjectId ORDER BY c.id, s.id")
    List<CourseSection> getBySubject(long subjectId);

    @Query("SELECT * FROM course_sections WHERE id = :id")
    CourseSection getById(long id);

    @Query("DELETE FROM course_sections WHERE courseId = :courseId")
    void deleteByCourse(long courseId);
}