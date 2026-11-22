package com.project.data.model;


import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;


@Entity(
        tableName = "budgets",
        foreignKeys = {
                @ForeignKey(
                        entity = User.class,
                        parentColumns = "userId",
                        childColumns = "userId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Category.class,
                        parentColumns = "id",
                        childColumns = "categoryId",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index(value = {"userId", "categoryId", "month", "year"}, unique = true),
                @Index("categoryId")
        }
)
public class Budget {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long userId;

    public long categoryId;

    public String name;

    @NonNull
    public BigDecimal limitAmount = BigDecimal.ZERO;

    public int month;

    public int year;

    public Budget() {}

    @Ignore
    public Budget(long userId, long categoryId, String name,
                  @NonNull BigDecimal limitAmount, int month, int year) {
        this.userId = userId;
        this.categoryId = categoryId;
        this.name = name;
        this.limitAmount = limitAmount;
        this.month = month;
        this.year = year;
    }
}

