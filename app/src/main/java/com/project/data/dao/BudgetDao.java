package com.project.data.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.project.data.model.Budget;
import com.project.data.model.BudgetItem;

import java.math.BigDecimal;
import java.util.List;

@Dao
public interface BudgetDao {

    // Danh sách ngân sách của 1 người dùng (tháng mới nhất trước), kèm tên danh mục hiện tại
    @Query("SELECT b.*, c.name AS categoryName "
            + "FROM budgets b "
            + "INNER JOIN categories c ON c.id = b.categoryId "
            + "WHERE b.userId = :userId "
            + "ORDER BY b.year DESC, b.month DESC, b.id ASC")
    List<BudgetItem> getItemsByUser(long userId);

    // Kiểm tra trùng: mỗi danh mục chỉ có 1 ngân sách trong 1 tháng
    @Query("SELECT COUNT(*) FROM budgets "
            + "WHERE userId = :userId AND categoryId = :categoryId AND month = :month AND year = :year")
    int countInMonth(long userId, long categoryId, int month, int year);

    @Insert
    long insert(Budget budget);

    // Khi sửa chỉ được đổi hạn mức (danh mục và tháng bị khóa)
    @Query("UPDATE budgets SET limitAmount = :limitAmount WHERE id = :id AND userId = :userId")
    int updateLimit(long id, long userId, BigDecimal limitAmount);

    @Query("DELETE FROM budgets WHERE id = :id AND userId = :userId")
    int deleteById(long id, long userId);
}
