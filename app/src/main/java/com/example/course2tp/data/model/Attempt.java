package com.example.course2tp.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "attempts",
        foreignKeys = {
                @ForeignKey(entity = User.class, parentColumns = "id",
                        childColumns = "userId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Question.class, parentColumns = "id",
                        childColumns = "questionId", onDelete = ForeignKey.CASCADE)},
        indices = {@Index(value = {"userId", "questionId"}, unique = true),
                @Index("questionId")})
public class Attempt {
    public static final String VERDICT_NONE = "NONE";
    public static final String VERDICT_CORRECT = "CORRECT";
    public static final String VERDICT_ALMOST = "ALMOST";
    public static final String VERDICT_WRONG = "WRONG";
    public static final String VERDICT_UNVERIFIED = "UNVERIFIED";

    @PrimaryKey(autoGenerate = true) public long id;
    public long userId;
    public long questionId;
    public String answerText = "";
    public String imagePath = "";
    public String verdict = VERDICT_NONE;
    public String feedback = "";
    public long updatedAt;
}