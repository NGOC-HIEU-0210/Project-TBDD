package com.project.data.model;


import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;

@Entity(
        tableName = "payment_sources",
        foreignKeys = @ForeignKey(
                entity = User.class,
                parentColumns = "userId",
                childColumns = "userId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("userId")}
)
public class PaymentSource {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long userId;

    @NonNull
    public String name = "";

    @NonNull
    public BigDecimal balance = BigDecimal.ZERO;

    @NonNull
    public String currency = "VND";

    public PaymentSource() {}

    @Ignore
    public PaymentSource(long userId, @NonNull String name, @NonNull BigDecimal balance) {
        this.userId = userId;
        this.name = name;
        this.balance = balance;
        this.currency = "VND";
    }
}

