package com.project.data.repository;

import android.content.Context;

import com.project.data.dao.BudgetDao;
import com.project.data.dao.TransactionDao;
import com.project.data.model.Budget;
import com.project.data.model.BudgetItem;
import com.project.data.model.TransactionType;
import com.project.utils.Callback;
import com.project.utils.CategoryExtrasStore;
import com.project.utils.DateUtils;

import java.math.BigDecimal;
import java.util.List;

public class BudgetRepository extends BaseRepository {

    private final BudgetDao dao;
    private final TransactionDao transactionDao;
    private final CategoryExtrasStore extras;

    public BudgetRepository(Context context) {
        super(context);
        this.dao = db.budgetDao();
        this.transactionDao = db.transactionDao();
        this.extras = new CategoryExtrasStore(context);
    }

    // Tải danh sách ngân sách kèm số tiền đã chi của từng ngân sách
    public void load(long userId, Callback<List<BudgetItem>> callback) {
        run(() -> {
            List<BudgetItem> items = dao.getItemsByUser(userId);
            for (BudgetItem item : items) {
                Budget b = item.budget;
                item.categoryName = extras.resolveTransactionCategoryDisplayName(
                        b.categoryId, item.categoryName);
                item.spent = BigDecimal.valueOf(transactionDao.sumInRange(
                        userId, b.categoryId, TransactionType.EXPENSE,
                        DateUtils.startOfMonth(b.month, b.year),
                        DateUtils.endOfMonth(b.month, b.year)));
            }
            return items;
        }, callback);
    }

    // Thêm ngân sách: danh mục chưa được có ngân sách trong tháng đã chọn
    public void add(Budget budget, Callback<Void> callback) {
        runVoid(() -> doAdd(budget), callback);
    }

    private void doAdd(Budget b) {
        db.runInTransaction(() -> {
            if (dao.countInMonth(b.userId, b.categoryId, b.month, b.year) > 0) {
                throw new IllegalStateException("Danh mục \"" + b.name
                        + "\" đã có ngân sách trong tháng " + b.month + "/" + b.year);
            }
            dao.insert(b);
        });
    }

    // Sửa ngân sách: chỉ đổi hạn mức
    public void updateLimit(long userId, long budgetId, BigDecimal limit, Callback<Void> callback) {
        runVoid(() -> {
            if (dao.updateLimit(budgetId, userId, limit) == 0) {
                throw new IllegalStateException("Ngân sách không còn tồn tại");
            }
        }, callback);
    }

    // Xóa ngân sách
    public void delete(long userId, long budgetId, Callback<Void> callback) {
        runVoid(() -> dao.deleteById(budgetId, userId), callback);
    }
}
