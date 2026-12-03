package com.example.course2tp.data.model;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "users", indices = {@Index(value = "email", unique = true)})
public class User {
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_TEACHER = "TEACHER";

    @PrimaryKey(autoGenerate = true) public long id;
    public String name = "";
    public String email = "";
    public String passwordHash = "";
    public String salt = "";
    public String role = ROLE_STUDENT;
}