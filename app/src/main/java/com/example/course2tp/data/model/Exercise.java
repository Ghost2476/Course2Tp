package com.example.course2tp.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "exercises",
        foreignKeys = @ForeignKey(entity = PracticalWork.class, parentColumns = "id",
                childColumns = "practicalWorkId", onDelete = ForeignKey.CASCADE),
        indices = {@Index("practicalWorkId")})
public class Exercise {
    @PrimaryKey(autoGenerate = true) public long id;
    public long practicalWorkId;
    public int number;
    public String title = "";
    public String statement = "";
    public int pdfPage;
    public String solutionText = "";
    public int solutionPage;
}