package com.example.course2tp.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import com.example.course2tp.data.model.Enrollment;

@Dao
public interface EnrollmentDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insert(Enrollment enrollment);
}