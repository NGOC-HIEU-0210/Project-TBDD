package com.project.data.model;


import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Date;

@Entity(
        tableName = "users",
        indices = {@Index(value = {"email"}, unique = true)}
)
public class User {

    @PrimaryKey(autoGenerate = true)
    public long userId;

    public String name;

    @NonNull
    public String email = "";

    public String phone;

    @NonNull
    public String password = "";

    @NonNull
    public Date createdAt = new Date();

    public User() {}

    @Ignore
    public User(String name, @NonNull String email, String phone, @NonNull String passwordHash) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.password = passwordHash;
        this.createdAt = new Date();
    }
}
