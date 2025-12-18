package com.finalprojectgroupae.immunization.data.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.finalprojectgroupae.immunization.data.database.entity.UserEntity;

@Dao
public interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertUser(UserEntity user);

    @Update
    void updateUser(UserEntity user);

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    UserEntity getUserByUsername(String username);

    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    UserEntity authenticateUser(String username, String password);

    @Query("SELECT * FROM users WHERE username = :username AND role = :role LIMIT 1")
    UserEntity getUserByUsernameAndRole(String username, String role);

    @Query("UPDATE users SET lastLoginAt = :timestamp WHERE username = :username")
    void updateLastLogin(String username, long timestamp);

    @Query("UPDATE users SET password = :newPassword WHERE username = :username")
    void updatePassword(String username, String newPassword);

    @Query("DELETE FROM users WHERE username = :username")
    void deleteUser(String username);

    @Query("SELECT * FROM users ORDER BY name ASC")
    java.util.List<UserEntity> getAllUsers();

    @Query("SELECT * FROM users WHERE role = :role ORDER BY name ASC")
    java.util.List<UserEntity> getUsersByRole(String role);
}



