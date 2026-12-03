package com.example.course2tp.data.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "subjects",
        foreignKeys = @ForeignKey(entity = User.class, parentColumns = "id",
                childColumns = "teacherId", onDelete = ForeignKey.CASCADE),
        indices = {@Index("teacherId"), @Index(value = "joinCode", unique = true)})
public class Subject {
    @PrimaryKey(autoGenerate = true) public long id;
    public String name = "";
    public long teacherId;
    public String joinCode = "";
}