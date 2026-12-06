package com.project.activity.Category;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import androidx.sqlite.db.SupportSQLiteDatabase;
import com.project.R;
import com.project.data.AppDatabase;
import com.project.fragment.CategoryFragment;

public class CategoryActivity extends AppCompatActivity {

    private static final long DEMO_USER_ID = 1L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_category);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.test_root), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (savedInstanceState == null) {
            AppDatabase.databaseExecutor.execute(() -> {
                // Tạo user demo (id = 1) nếu chưa có, để khóa ngoại categories.userId hợp lệ.
                // Dùng SQL trực tiếp nên không cần sửa UserDao.
                SupportSQLiteDatabase sql = AppDatabase.getInstance(this)
                        .getOpenHelper().getWritableDatabase();
                sql.execSQL("INSERT OR IGNORE INTO users (userId, name, email, phone, password, createdAt) "
                        + "VALUES (" + DEMO_USER_ID + ", 'Demo', 'demo@haui.edu.vn', NULL, '123456', "
                        + System.currentTimeMillis() + ")");

                runOnUiThread(() -> {
                    CategoryFragment fragment = new CategoryFragment();
                    Bundle args = new Bundle();
                    args.putLong("user_id", DEMO_USER_ID);
                    fragment.setArguments(args);
                    getSupportFragmentManager()
                            .beginTransaction()
                            .replace(R.id.test_fragment_container, fragment)
                            .commit();
                });
            });
        }
    }
}
