package com.finalprojectgroupae.immunization.data.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class UserEntity {
    @PrimaryKey
    @NonNull
    public String username;
    
    public String name;
    public String password;
    public String role;
    public long createdAt;
    public long lastLoginAt;

    public UserEntity(@NonNull String username, String name, String password, String role) {
        this.username = username;
        this.name = name;
        this.password = password;
        this.role = role;
        this.createdAt = System.currentTimeMillis();
        this.lastLoginAt = 0;
    }
}



