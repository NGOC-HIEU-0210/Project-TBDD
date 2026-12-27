package com.project.utils;

import android.content.Context;
import android.util.Log;

import com.project.data.AppDatabase;
import com.project.data.model.*;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;

/** Tạo tài khoản demo@gmail.com / 123456 kèm dữ liệu mẫu (chỉ tạo một lần). */
public final class DemoDataSeeder {

    private static final String TAG = "DemoDataSeeder";
    private static final String EMAIL = "demo@gmail.com";

    private DemoDataSeeder() {}

    public static void seedIfNeeded(Context context) {
        Context app = context.getApplicationContext();
        AppDatabase.databaseExecutor.execute(() -> {
            try {
                seed(app);
            } catch (Exception e) {
                Log.e(TAG, "Không nạp được dữ liệu mẫu", e);
            }
        });
    }

    private static void seed(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        CategoryExtrasStore extras = new CategoryExtrasStore(context);

        db.runInTransaction(() -> {
            if (db.userDao().findByEmail(EMAIL) != null) return;

            long userId = db.userDao().insert(
                    new User("Nguyễn Minh Đức", EMAIL, "", PasswordUtils.hash("123456")));

            long food = category(db, extras, userId, "Ăn uống", "Chi");
            long move = category(db, extras, userId, "Đi lại", "Chi");
            long shop = category(db, extras, userId, "Mua sắm", "Chi");
            long fun = category(db, extras, userId, "Giải trí", "Chi");
            long salary = category(db, extras, userId, "Lương / Phụ cấp", "Thu");

            long cash = db.paymentSourceDao().insert(
                    new PaymentSource(userId, "Tiền mặt", BigDecimal.valueOf(2500000)));
            long bank = db.paymentSourceDao().insert(
                    new PaymentSource(userId, "Ngân hàng (VCB)", BigDecimal.valueOf(8500000)));

            tx(db, bank, salary, "INCOME", 6000000, 1, "Lương tháng 11");
            tx(db, cash, food, "EXPENSE", 1200000, 5, "Đi chợ & ăn trưa");
            tx(db, cash, move, "EXPENSE", 450000, 8, "Đổ xăng & gửi xe");
            tx(db, bank, shop, "EXPENSE", 950000, 12, "Mua áo khoác");
            tx(db, bank, fun, "EXPENSE", 300000, 15, "Xem phim cuối tuần");

            db.budgetDao().insert(new Budget(userId, food, "Ăn uống",
                    BigDecimal.valueOf(1500000), 11, 2026));
            db.budgetDao().insert(new Budget(userId, shop, "Mua sắm",
                    BigDecimal.valueOf(800000), 11, 2026));
        });
    }

    private static long category(AppDatabase db, CategoryExtrasStore extras,
                                 long userId, String name, String type) {
        long id = db.categoryDao().insert(new Category(userId, name));
        extras.unmarkCategoryDeleted(id);
        extras.setCategoryType(id, type);
        return id;
    }


    private static void tx(AppDatabase db, long sourceId, long categoryId, String type,
                           long amount, int day, String note) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(2026, Calendar.NOVEMBER, day);
        Date date = c.getTime();
        db.transactionDao().insert(new Transaction(sourceId, categoryId,
                BigDecimal.valueOf(amount), date, note, type));
    }
}