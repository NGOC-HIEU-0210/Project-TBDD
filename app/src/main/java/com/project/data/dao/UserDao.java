package com.project.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.project.data.model.User;

@Dao
public interface UserDao {

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User findByEmail(String email);

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    User findById(long userId);

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(User user);

    @Update
    int update(User user);

    @Query("UPDATE users SET password = :newPassword WHERE userId = :userId")
    int updatePassword(long userId, String newPassword);
}