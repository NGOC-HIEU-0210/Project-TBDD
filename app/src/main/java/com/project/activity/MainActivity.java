package com.project.activity;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.project.R;
import com.project.fragment.CategoryFragment;
import com.project.fragment.PlaceholderFragment;
import com.project.fragment.TransactionFragment;
import com.project.utils.DemoDataSeeder;

public class MainActivity extends AppCompatActivity {

    private static final String KEY_TAB = "current_tab";

    private static final int[] TAB_IDS = {
            R.id.tab_transactions, R.id.tab_categories, R.id.tab_budgets,
            R.id.tab_stats, R.id.tab_account
    };
    private static final String[] TITLES = {
            "Giao dịch", "Danh mục", "Ngân sách", "Thống kê", "Tài khoản"
    };
    private static final String[] SUBTITLES = {
            "Theo dõi thu chi & số dư ví", "Quản lý & tìm kiếm danh mục",
            "Hạn mức chi tiêu theo tháng", "Biểu đồ phân bổ chi tiêu",
            "Thông tin cá nhân & bảo mật"
    };

    private final TextView[] tabs = new TextView[TAB_IDS.length];
    private int currentTab = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_transaction); // layout có thanh tab + fragment_container
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        for (int i = 0; i < TAB_IDS.length; i++) {
            final int index = i;
            tabs[i] = findViewById(TAB_IDS[i]);
            tabs[i].setOnClickListener(v -> selectTab(index));
        }

        // Nạp dữ liệu mẫu (chỉ lần đầu) rồi mới hiển thị màn hình để không bị rỗng
        final int startTab = savedInstanceState != null ? savedInstanceState.getInt(KEY_TAB, 0) : 0;
        if (savedInstanceState == null) {
            DemoDataSeeder.seedIfNeeded(this, () -> selectTab(startTab));
        } else {
            currentTab = startTab;      // fragment đã được hệ thống khôi phục
            updateTabSelection();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAB, currentTab);
    }

    private void selectTab(int index) {
        if (index == currentTab) return;
        currentTab = index;
        updateTabSelection();

        Fragment fragment;
        switch (index) {
            case 0:
                fragment = new TransactionFragment();
                break;
            case 1:
                fragment = new CategoryFragment();
                break;
            default:
                fragment = PlaceholderFragment.newInstance(TITLES[index], SUBTITLES[index]);
                break;
        }
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commitAllowingStateLoss();
    }

    private void updateTabSelection() {
        for (int i = 0; i < tabs.length; i++) {
            tabs[i].setSelected(i == currentTab);
        }
    }
}