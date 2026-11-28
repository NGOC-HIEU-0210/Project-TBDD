package com.project.data.repository;

import android.content.Context;

import com.project.data.dao.TransactionDao;
import com.project.data.model.PaymentSource;
import com.project.data.model.Transaction;
import com.project.data.model.TransactionItem;
import com.project.data.model.TransactionOverview;
import com.project.data.model.TransactionType;
import com.project.utils.Callback;
import com.project.utils.DateUtils;
import com.project.utils.MoneyUtils;

import java.math.BigDecimal;

public class TransactionRepository extends BaseRepository {


    public static class SaveResult {
        public boolean overBudget;
        public String categoryName;
        public int month;
        public int year;
    }

    private final TransactionDao dao;

    public TransactionRepository(Context context) {
        super(context);
        this.dao = db.transactionDao();
    }

    // Tải dữ liệu màn hình Giao dịch
    public void loadOverview(long userId, Callback<TransactionOverview> callback) {
        run(() -> {
            TransactionOverview o = new TransactionOverview();
            o.items = dao.getItemsByUser(userId);
            o.categories = dao.getCategories(userId);
            o.paymentSources = dao.getPaymentSources(userId);

            // Tổng số dư = tổng số dư của tất cả nguồn tiền
            for (PaymentSource p : o.paymentSources) {
                o.totalBalance = o.totalBalance.add(p.balance);
            }
            // Tổng thu / Tổng chi
            for (TransactionItem item : o.items) {
                Transaction t = item.transaction;
                if (TransactionType.INCOME.equals(t.type)) {
                    o.totalIncome = o.totalIncome.add(t.amount);
                } else {
                    o.totalExpense = o.totalExpense.add(t.amount);
                }
            }
            return o;
        }, callback);
    }


    // Thêm giao dịch: lưu giao dịch + cộng/trừ số dư nguồn tiền
    public void add(long userId, Transaction t, Callback<SaveResult> callback) {
        run(() -> doAdd(userId, t), callback);
    }
    private SaveResult doAdd(long userId, Transaction t) {
        return db.runInTransaction(() -> {
            ensureEnoughBalance(t);
            dao.insert(t);
            dao.addToBalance(t.paymentSourceId, effect(t));
            return checkBudget(userId, t);
        });
    }

//    private SaveResult doAdd(long userId, Transaction t) {
//        return db.runInTransaction(() -> {
//            dao.insert(t);
//            dao.addToBalance(t.paymentSourceId, effect(t));
//            return checkBudget(userId, t);
//        });
//    }


    // Sửa giao dịch: hoàn lại số dư theo giao dịch cũ, rồi áp dụng giao dịch mới
    public void update(long userId, Transaction t, Callback<SaveResult> callback) {
        run(() -> doUpdate(userId, t), callback);
    }

//    private SaveResult doUpdate(long userId, Transaction t) {
//        return db.runInTransaction(() -> {
//            Transaction old = dao.getById(t.id);
//            if (old == null) {
//                throw new IllegalStateException("Giao dịch không còn tồn tại");
//            }
//            dao.addToBalance(old.paymentSourceId, -effect(old));
//            dao.update(t);
//            dao.addToBalance(t.paymentSourceId, effect(t));
//            return checkBudget(userId, t);
//        });
//    }



    private SaveResult doUpdate(long userId, Transaction t) {
        return db.runInTransaction(() -> {
            Transaction old = dao.getById(t.id);
            if (old == null) {
                throw new IllegalStateException("Giao dịch không còn tồn tại");
            }
            dao.addToBalance(old.paymentSourceId, -effect(old));
            ensureEnoughBalance(t);   // kiểm tra sau khi đã hoàn lại giao dịch cũ; lỗi thì tự rollback
            dao.update(t);
            dao.addToBalance(t.paymentSourceId, effect(t));
            return checkBudget(userId, t);
        });
    }

    // Xóa giao dịch: hoàn lại số dư rồi xóa
    public void delete(long transactionId, Callback<Void> callback) {
        runVoid(() -> doDelete(transactionId), callback);
    }

    private void doDelete(long transactionId) {
        db.runInTransaction(() -> {
            Transaction t = dao.getById(transactionId);
            if (t != null) {
                dao.addToBalance(t.paymentSourceId, -effect(t));
                dao.deleteById(transactionId);
            }
        });
    }

    // Tiện ích


    private static long effect(Transaction t) {
        long amount = t.amount.longValue();
        return TransactionType.INCOME.equals(t.type) ? amount : -amount;
    }

    private void ensureEnoughBalance(Transaction t) {
        if (!TransactionType.EXPENSE.equals(t.type)) return;
        Long bal = dao.getBalance(t.paymentSourceId);
        long current = bal == null ? 0 : bal;
        if (current < t.amount.longValue()) {
            throw new IllegalStateException("Số dư không đủ. Nguồn tiền này chỉ còn "
                    + MoneyUtils.vnd(BigDecimal.valueOf(current)));
        }
    }

    private SaveResult checkBudget(long userId, Transaction t) {
        SaveResult result = new SaveResult();
        if (!TransactionType.EXPENSE.equals(t.type)) return result;

        int month = DateUtils.getMonth(t.date);
        int year = DateUtils.getYear(t.date);

        Long limit = dao.getBudgetLimit(userId, t.categoryId, month, year);
        if (limit == null) return result;

        long spent = dao.sumInRange(userId, t.categoryId, TransactionType.EXPENSE,
                DateUtils.startOfMonth(month, year), DateUtils.endOfMonth(month, year));

        if (spent > limit) {
            result.overBudget = true;
            result.categoryName = dao.getCategoryName(t.categoryId);
            result.month = month;
            result.year = year;
        }
        return result;
    }
}
