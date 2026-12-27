package com.project.data.repository;

import android.content.Context;

import com.project.data.dao.TransactionDao;
import com.project.data.model.CategoryExpense;
import com.project.data.model.StatsSummary;
import com.project.data.model.TransactionType;
import com.project.utils.Callback;
import com.project.utils.CategoryExtrasStore;
import com.project.utils.DateUtils;
import com.project.utils.MonthPicker;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

public class StatsRepository extends BaseRepository {

    private final TransactionDao dao;
    private final CategoryExtrasStore extras;

    public StatsRepository(Context context) {
        super(context);
        this.dao = db.transactionDao();
        this.extras = new CategoryExtrasStore(context);
    }

    // Thống kê chi tiêu của một tháng
    public void loadMonth(long userId, int month, int year, Callback<StatsSummary> callback) {
        run(() -> build(userId, MonthPicker.shortLabel(month, year),
                DateUtils.startOfMonth(month, year), DateUtils.endOfMonth(month, year)), callback);
    }

    // Thống kê chi tiêu của một năm
    public void loadYear(long userId, int year, Callback<StatsSummary> callback) {
        run(() -> build(userId, String.valueOf(year),
                DateUtils.startOfYear(year), DateUtils.endOfYear(year)), callback);
    }

    private StatsSummary build(long userId, String label, long fromMillis, long toMillis) {
        StatsSummary s = new StatsSummary();
        s.periodLabel = label;
        s.items = mergeDeleted(
                dao.sumByCategory(userId, TransactionType.EXPENSE, fromMillis, toMillis));
        for (CategoryExpense e : s.items) s.total += e.total;
        s.years = availableYears(userId);
        return s;
    }

    // Các danh mục đã bị xóa được gộp chung thành một dòng "Đã xóa"
    private List<CategoryExpense> mergeDeleted(List<CategoryExpense> rows) {
        List<CategoryExpense> result = new ArrayList<>();
        CategoryExpense deleted = null;
        for (CategoryExpense e : rows) {
            boolean isDeleted = e.categoryName == null || extras.isCategoryDeleted(e.categoryId);
            if (!isDeleted) {
                result.add(e);
            } else if (deleted == null) {
                e.categoryName = "Đã xóa";
                deleted = e;
                result.add(e);
            } else {
                deleted.total += e.total;
            }
        }
        Collections.sort(result, (a, b) -> Long.compare(b.total, a.total));
        return result;
    }

    // Luôn có năm nay và năm trước; thêm các năm khác nếu có giao dịch chi
    private List<Integer> availableYears(long userId) {
        int current = DateUtils.getYear(new Date());
        int first = current - 1;
        int last = current;
        Long firstDate = dao.getFirstDate(userId, TransactionType.EXPENSE);
        Long lastDate = dao.getLastDate(userId, TransactionType.EXPENSE);
        if (firstDate != null) first = Math.min(first, DateUtils.getYear(new Date(firstDate)));
        if (lastDate != null) last = Math.max(last, DateUtils.getYear(new Date(lastDate)));

        List<Integer> years = new ArrayList<>();
        for (int y = last; y >= first; y--) years.add(y);
        return years;
    }
}
