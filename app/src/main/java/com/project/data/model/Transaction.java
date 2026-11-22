package com.project.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.math.BigDecimal;
import java.util.Date;


@Entity(
        tableName = "transactions",
        foreignKeys = {
                @ForeignKey(
                        entity = PaymentSource.class,
                        parentColumns = "id",
                        childColumns = "paymentSourceId",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Category.class,
                        parentColumns = "id",
                        childColumns = "categoryId",
                        onDelete = ForeignKey.RESTRICT
                )
        },
        indices = {
                @Index("paymentSourceId"),
                @Index("categoryId"),
                @Index("date")
        }
)
public class Transaction {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long paymentSourceId;

    public long categoryId;

    @NonNull
    public BigDecimal amount = BigDecimal.ZERO;

    @NonNull
    public Date date = new Date();

    public String note;

    @NonNull
    public String type = TransactionType.EXPENSE;

    public Transaction() {}

    @Ignore
    public Transaction(long paymentSourceId, long categoryId, @NonNull BigDecimal amount,
                       @NonNull Date date, String note, @NonNull String type) {
        this.paymentSourceId = paymentSourceId;
        this.categoryId = categoryId;
        this.amount = amount;
        this.date = date;
        this.note = note;
        this.type = type;
    }
}


