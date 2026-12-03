package com.example.course2tp.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "questions",
        foreignKeys = @ForeignKey(entity = Exercise.class, parentColumns = "id",
                childColumns = "exerciseId", onDelete = ForeignKey.CASCADE),
        indices = {@Index("exerciseId")})
public class Question {
    public static final String MODE_AI_TEXT = "AI_TEXT";
    public static final String MODE_SELF_CHECK = "SELF_CHECK";

    @PrimaryKey(autoGenerate = true) public long id;
    public long exerciseId;
    public int position;
    public String label = "";
    public String text = "";
    public String referenceAnswer = "";
    public long sectionId;
    public String checkMode = MODE_AI_TEXT;
    public String hint1 = "";
    public String hint2 = "";
    public String hint3 = "";
}