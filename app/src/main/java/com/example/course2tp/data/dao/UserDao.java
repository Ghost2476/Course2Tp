package com.example.course2tp.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.example.course2tp.data.model.User;

@Dao
public interface UserDao {
    @Insert long insert(User user);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User findByEmail(String email);

    @Query("SELECT * FROM users WHERE id = :id")
    User getById(long id);
}