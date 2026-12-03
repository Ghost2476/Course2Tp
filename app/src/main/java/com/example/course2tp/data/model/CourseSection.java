package com.example.course2tp.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "course_sections",
        foreignKeys = @ForeignKey(entity = CourseDocument.class, parentColumns = "id",
                childColumns = "courseId", onDelete = ForeignKey.CASCADE),
        indices = {@Index("courseId")})
public class CourseSection {
    @PrimaryKey(autoGenerate = true) public long id;
    public long courseId;
    public String number = "";
    public String title = "";
    public int startPage;
    public int endPage;
    public String text = "";
}