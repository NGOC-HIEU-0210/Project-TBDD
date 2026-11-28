package com.project.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.sqlite.db.SupportSQLiteDatabase;

import com.project.data.AppDatabase;

import java.util.Calendar;


public final class DemoDataSeeder {

    private static final String TAG = "DemoDataSeeder";

    private DemoDataSeeder() {}

    public static void seedIfNeeded(Context context, Runnable onDone) {
        Context app = context.getApplicationContext();
        AppDatabase.databaseExecutor.execute(() -> {
            try {
                seed(app);
            } catch (Exception e) {
                Log.e(TAG, "Không nạp được dữ liệu mẫu", e);
            }
            new Handler(Looper.getMainLooper()).post(onDone);
        });
    }

    private static void seed(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        long userId = new SessionManager(context).getUserId();

        db.runInTransaction(() -> {
            SupportSQLiteDatabase sdb = db.getOpenHelper().getWritableDatabase();

            try (Cursor c = sdb.query("SELECT COUNT(*) FROM users WHERE userId = " + userId)) {
                if (c.moveToFirst() && c.getLong(0) > 0) return; // đã có dữ liệu
            }

            // Người dùng demo (mật khẩu chưa mã hóa - chỉ để chạy thử)
            ContentValues u = new ContentValues();
            u.put("userId", userId);
            u.put("name", "Nguyễn Minh Đức");
            u.put("email", "demo@haui.edu.vn");
            u.put("password", "123456");
            u.put("createdAt", System.currentTimeMillis());
            sdb.insert("users", SQLiteDatabase.CONFLICT_REPLACE, u);

            // Danh mục (id 1..5)
            String[] cats = {"Ăn uống", "Đi lại", "Mua sắm", "Giải trí", "Lương / Phụ cấp"};
            for (int i = 0; i < cats.length; i++) {
                ContentValues c = new ContentValues();
                c.put("id", i + 1);
                c.put("userId", userId);
                c.put("name", cats[i]);
                sdb.insert("categories", SQLiteDatabase.CONFLICT_REPLACE, c);
            }

            // Nguồn tiền (id 1..2)
            sdb.insert("payment_sources", SQLiteDatabase.CONFLICT_REPLACE, source(1, userId, "Tiền mặt", 2500000));
            sdb.insert("payment_sources", SQLiteDatabase.CONFLICT_REPLACE, source(2, userId, "Ngân hàng (VCB)", 8500000));

            // Giao dịch mẫu
            tx(sdb, 1, 2, 5, "INCOME", 6000000, day(2026, 11, 1), "Lương tháng 11");
            tx(sdb, 2, 1, 1, "EXPENSE", 1200000, day(2026, 11, 5), "Đi chợ & ăn trưa");
            tx(sdb, 3, 1, 2, "EXPENSE", 450000, day(2026, 11, 8), "Đổ xăng & gửi xe");
            tx(sdb, 4, 2, 3, "EXPENSE", 950000, day(2026, 11, 12), "Mua áo khoác");
            tx(sdb, 5, 2, 4, "EXPENSE", 300000, day(2026, 11, 15), "Xem phim cuối tuần");

            // Ngân sách mẫu (để thử cảnh báo vượt hạn mức)
            budget(sdb, 1, userId, 1, "Ăn uống", 1500000, 11, 2026);
            budget(sdb, 2, userId, 3, "Mua sắm", 800000, 11, 2026);
        });
    }

    private static ContentValues source(long id, long userId, String name, long balance) {
        ContentValues v = new ContentValues();
        v.put("id", id);
        v.put("userId", userId);
        v.put("name", name);
        v.put("balance", balance);
        v.put("currency", "VND");
        return v;
    }

    private static void tx(SupportSQLiteDatabase sdb, long id, long sourceId, long categoryId,
                           String type, long amount, long date, String note) {
        ContentValues v = new ContentValues();
        v.put("id", id);
        v.put("paymentSourceId", sourceId);
        v.put("categoryId", categoryId);
        v.put("amount", amount);
        v.put("date", date);
        v.put("note", note);
        v.put("type", type);
        sdb.insert("transactions", SQLiteDatabase.CONFLICT_REPLACE, v);
    }

    private static void budget(SupportSQLiteDatabase sdb, long id, long userId, long categoryId,
                               String name, long limit, int month, int year) {
        ContentValues v = new ContentValues();
        v.put("id", id);
        v.put("userId", userId);
        v.put("categoryId", categoryId);
        v.put("name", name);
        v.put("limitAmount", limit);
        v.put("month", month);
        v.put("year", year);
        sdb.insert("budgets", SQLiteDatabase.CONFLICT_REPLACE, v);
    }

    private static long day(int year, int month, int dayOfMonth) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(year, month - 1, dayOfMonth, 0, 0, 0);
        return c.getTimeInMillis();
    }
}
