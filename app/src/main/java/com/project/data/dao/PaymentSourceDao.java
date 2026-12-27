package com.project.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.project.data.model.PaymentSource;

import java.util.List;

@Dao
public interface PaymentSourceDao {
    @Query("SELECT * FROM payment_sources WHERE userId = :userId ORDER BY id")
    LiveData<List<PaymentSource>> observeByUser(long userId);

    @Insert
    long insert(PaymentSource paymentSource);
}