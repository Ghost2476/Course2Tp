package com.example.course2tp.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "practical_works",
        foreignKeys = @ForeignKey(entity = Subject.class, parentColumns = "id",
                childColumns = "subjectId", onDelete = ForeignKey.CASCADE),
        indices = {@Index("subjectId")})
public class PracticalWork {
    @PrimaryKey(autoGenerate = true) public long id;
    public long subjectId;
    public String title = "";
    public String pdfPath = "";
    public boolean bundled;
    public boolean hasText = true;
    public long courseId;
    public String solutionPdfPath = "";
    public boolean correctionsPublished;
}