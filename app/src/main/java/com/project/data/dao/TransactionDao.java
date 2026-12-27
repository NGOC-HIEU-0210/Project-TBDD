package com.project.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.project.data.model.Category;
import com.project.data.model.CategoryExpense;
import com.project.data.model.PaymentSource;
import com.project.data.model.Transaction;
import com.project.data.model.TransactionItem;

import java.util.List;

@Dao
public interface TransactionDao {

    // ---------- CRUD giao dịch ----------
    @Insert
    long insert(Transaction transaction);

    @Update
    int update(Transaction transaction);

    @Query("DELETE FROM transactions WHERE id = :id")
    int deleteById(long id);

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    Transaction getById(long id);

    // Lịch sử giao dịch (mới nhất trước) của 1 người dùng
    @Query("SELECT t.*, "
            + "COALESCE(c.name, 'Đã xóa') AS categoryName, "
            + "p.name AS paymentSourceName "
            + "FROM transactions t "
            + "INNER JOIN payment_sources p ON p.id = t.paymentSourceId "
            + "LEFT JOIN categories c ON c.id = t.categoryId "
            + "WHERE p.userId = :userId "
            + "ORDER BY t.date DESC, t.id DESC")
    List<TransactionItem> getItemsByUser(long userId);

    // Dữ liệu cho form
    @Query("SELECT * FROM categories WHERE userId = :userId ORDER BY id")
    List<Category> getCategories(long userId);

    @Query("SELECT * FROM payment_sources WHERE userId = :userId ORDER BY id")
    List<PaymentSource> getPaymentSources(long userId);

    @Query("SELECT name FROM categories WHERE id = :categoryId")
    String getCategoryName(long categoryId);

    // Số dư nguồn tiền (cộng/trừ khi thêm - sửa - xóa)
    @Query("UPDATE payment_sources SET balance = balance + :delta WHERE id = :sourceId")
    int addToBalance(long sourceId, long delta);

    //  Cảnh báo vượt ngân sách
    @Query("SELECT limitAmount FROM budgets "
            + "WHERE userId = :userId AND categoryId = :categoryId AND month = :month AND year = :year "
            + "LIMIT 1")
    Long getBudgetLimit(long userId, long categoryId, int month, int year);

    @Query("SELECT COALESCE(SUM(t.amount), 0) FROM transactions t "
            + "INNER JOIN payment_sources p ON p.id = t.paymentSourceId "
            + "WHERE p.userId = :userId AND t.categoryId = :categoryId AND t.type = :type "
            + "AND t.date BETWEEN :fromMillis AND :toMillis")
    long sumInRange(long userId, long categoryId, String type, long fromMillis, long toMillis);

    @Query("SELECT balance FROM payment_sources WHERE id = :sourceId")
    Long getBalance(long sourceId);

    //  Thống kê: tổng chi theo từng danh mục trong khoảng thời gian (cao xuống thấp)
    @Query("SELECT t.categoryId AS categoryId, c.name AS categoryName, SUM(t.amount) AS total "
            + "FROM transactions t "
            + "INNER JOIN payment_sources p ON p.id = t.paymentSourceId "
            + "LEFT JOIN categories c ON c.id = t.categoryId "
            + "WHERE p.userId = :userId AND t.type = :type "
            + "AND t.date BETWEEN :fromMillis AND :toMillis "
            + "GROUP BY t.categoryId, c.name "
            + "ORDER BY total DESC")
    List<CategoryExpense> sumByCategory(long userId, String type, long fromMillis, long toMillis);

    // Ngày của giao dịch đầu tiên / cuối cùng (để biết có thể xem thống kê những năm nào)
    @Query("SELECT MIN(t.date) FROM transactions t "
            + "INNER JOIN payment_sources p ON p.id = t.paymentSourceId "
            + "WHERE p.userId = :userId AND t.type = :type")
    Long getFirstDate(long userId, String type);

    @Query("SELECT MAX(t.date) FROM transactions t "
            + "INNER JOIN payment_sources p ON p.id = t.paymentSourceId "
            + "WHERE p.userId = :userId AND t.type = :type")
    Long getLastDate(long userId, String type);
}
