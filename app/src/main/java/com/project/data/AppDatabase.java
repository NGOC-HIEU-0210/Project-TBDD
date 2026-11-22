package com.project.data;


import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;


import com.project.data.dao.BudgetDao;
import com.project.data.dao.CategoryDao;
import com.project.data.dao.PaymentSourceDao;
import com.project.data.dao.TransactionDao;
import com.project.data.dao.UserDao;
import com.project.data.model.Budget;
import com.project.data.model.Category;
import com.project.data.model.PaymentSource;
import com.project.data.model.Transaction;
import com.project.data.model.User;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;


@Database(
        entities = {
                User.class,
                PaymentSource.class,
                Category.class,
                Transaction.class,
                Budget.class
        },
        version = 1,
        exportSchema = true
)
@TypeConverters(Converters.class)
public abstract class AppDatabase extends RoomDatabase {

    public static final String DB_NAME = "expense_manager.db";

    public abstract UserDao userDao();
    public abstract PaymentSourceDao paymentSourceDao();
    public abstract CategoryDao categoryDao();
    public abstract TransactionDao transactionDao();
    public abstract BudgetDao budgetDao();

    public static final ExecutorService databaseExecutor = Executors.newFixedThreadPool(4);

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DB_NAME)

                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }


    public static List<Category> defaultCategoriesFor(long userId) {
        return Arrays.asList(
                new Category(userId, "Ăn uống"),
                new Category(userId, "Đi lại"),
                new Category(userId, "Mua sắm"),
                new Category(userId, "Giải trí"),
                new Category(userId, "Lương"),
                new Category(userId, "Thưởng")
        );
    }

    public static PaymentSource defaultPaymentSourceFor(long userId) {
        return new PaymentSource(userId, "Tiền mặt", BigDecimal.ZERO);
    }
}
