package com.project.data.dao;
import androidx.room.Dao;
import com.project.data.model.Category;
import java.util.List;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Dao;

@Dao
public interface CategoryDao {
    @Query("SELECT * FROM categories WHERE userId = :userId ORDER BY id ASC")
    List<Category> getByUserId(long userId);

    @Query("SELECT COUNT(*) FROM transactions WHERE categoryId = :categoryId")
    int countTransactions(long categoryId);

    @Insert
    long insert(Category category);

    @Update
    void update(Category category);

    @Delete
    void delete(Category category);

    @Query("SELECT COUNT(*) FROM transactions WHERE categoryId = :categoryId AND type = :type")
    int countTransactionsByType(long categoryId, String type);
}
