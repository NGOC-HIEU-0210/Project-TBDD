package com.project.data.model;

import androidx.room.Embedded;


public class TransactionItem {

    @Embedded
    public Transaction transaction;

    public String categoryName;

    public String paymentSourceName;
}
