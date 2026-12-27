package com.project.data.model;

import androidx.room.Embedded;
import androidx.room.Ignore;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Một dòng trên màn hình Ngân sách: ngân sách + tên danh mục + số tiền đã chi trong tháng
public class BudgetItem {

    @Embedded
    public Budget budget;

    public String categoryName;

    // Không nằm trong bảng budgets, được tính từ các giao dịch chi của tháng
    @Ignore
    public BigDecimal spent = BigDecimal.ZERO;

    // Vượt hạn mức khi đã chi > hạn mức (cùng điều kiện với cảnh báo ở màn Giao dịch)
    public boolean isOverLimit() {
        return spent.compareTo(budget.limitAmount) > 0;
    }

    // Phần trăm đã chi, làm tròn xuống để chưa chi hết thì không hiện 100%
    public int percentSpent() {
        if (budget.limitAmount.signum() <= 0) return spent.signum() > 0 ? 100 : 0;
        BigDecimal percent = spent.multiply(BigDecimal.valueOf(100))
                .divide(budget.limitAmount, 0, RoundingMode.DOWN);
        return percent.min(BigDecimal.valueOf(100)).intValue();
    }
}
