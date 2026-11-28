package com.project.data.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;


public class TransactionOverview {

    public List<TransactionItem> items = new ArrayList<>();
    public List<Category> categories = new ArrayList<>();
    public List<PaymentSource> paymentSources = new ArrayList<>();

    public BigDecimal totalBalance = BigDecimal.ZERO;
    public BigDecimal totalIncome = BigDecimal.ZERO;
    public BigDecimal totalExpense = BigDecimal.ZERO;
}
