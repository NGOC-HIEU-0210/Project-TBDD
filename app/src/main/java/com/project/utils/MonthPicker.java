package com.project.utils;

import android.content.Context;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.NumberPicker;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.Locale;

// Hộp thoại chọn tháng + năm (dùng chung cho màn Ngân sách và Thống kê)
public final class MonthPicker {

    private static final int MIN_YEAR = 2000;
    private static final int MAX_YEAR = 2100;

    public interface Listener {
        void onPicked(int month, int year);
    }

    private MonthPicker() {}

    public static void show(Context context, int month, int year, Listener listener) {
        NumberPicker monthPicker = createPicker(context, 1, 12, month);
        String[] monthNames = new String[12];
        for (int i = 0; i < 12; i++) monthNames[i] = "Tháng " + (i + 1);
        monthPicker.setDisplayedValues(monthNames);
        NumberPicker yearPicker = createPicker(context, MIN_YEAR, MAX_YEAR, year);
        yearPicker.setWrapSelectorWheel(false);

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        addPicker(row, monthPicker);
        addPicker(row, yearPicker);

        new MaterialAlertDialogBuilder(context)
                .setTitle("Chọn tháng")
                .setView(row)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Chọn", (d, which) -> {
                    // Nhận cả giá trị người dùng đang gõ dở bằng bàn phím
                    monthPicker.clearFocus();
                    yearPicker.clearFocus();
                    listener.onPicked(monthPicker.getValue(), yearPicker.getValue());
                })
                .show();
    }

    // VD: 2026-11
    public static String shortLabel(int month, int year) {
        return String.format(Locale.US, "%04d-%02d", year, month);
    }

    // VD: Tháng 11/2026
    public static String fieldLabel(int month, int year) {
        return String.format(Locale.US, "Tháng %02d/%04d", month, year);
    }

    private static NumberPicker createPicker(Context context, int min, int max, int value) {
        NumberPicker picker = new NumberPicker(context);
        picker.setMinValue(min);
        picker.setMaxValue(max);
        picker.setValue(value);
        return picker;
    }

    private static void addPicker(LinearLayout row, NumberPicker picker) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        int margin = Math.round(16 * row.getResources().getDisplayMetrics().density);
        lp.setMargins(margin, 0, margin, 0);
        row.addView(picker, lp);
    }
}
