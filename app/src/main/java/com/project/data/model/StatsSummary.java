package com.project.data.model;

import java.util.ArrayList;
import java.util.List;

// Dữ liệu màn hình Thống kê của một tháng hoặc một năm
public class StatsSummary {

    // VD: 2026-11 (theo tháng) hoặc 2026 (theo năm)
    public String periodLabel = "";

    public long total;

    // Chi tiêu theo danh mục, sắp xếp từ cao xuống thấp
    public List<CategoryExpense> items = new ArrayList<>();

    // Các năm có thể chọn, năm mới nhất trước
    public List<Integer> years = new ArrayList<>();

    // Tỷ lệ của một khoản so với tổng chi, làm tròn đến hàng đơn vị
    public String percentText(long amount) {
        if (total <= 0 || amount <= 0) return "0%";
        long percent = Math.round(amount * 100.0 / total);
        return percent == 0 ? "<1%" : percent + "%";
    }
}
