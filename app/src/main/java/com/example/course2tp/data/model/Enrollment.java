package com.example.course2tp.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "enrollments",
        foreignKeys = {
                @ForeignKey(entity = User.class, parentColumns = "id",
                        childColumns = "userId", onDelete = ForeignKey.CASCADE),
                @ForeignKey(entity = Subject.class, parentColumns = "id",
                        childColumns = "subjectId", onDelete = ForeignKey.CASCADE)},
        indices = {@Index(value = {"userId", "subjectId"}, unique = true),
                @Index("subjectId")})
public class Enrollment {
    @PrimaryKey(autoGenerate = true) public long id;
    public long userId;
    public long subjectId;
}