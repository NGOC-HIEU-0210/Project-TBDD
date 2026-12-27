package com.project.fragment;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.project.R;
import com.project.data.model.CategoryExpense;
import com.project.data.model.StatsSummary;
import com.project.utils.MoneyUtils;
import com.project.utils.MonthPicker;
import com.project.utils.ToastBanner;
import com.project.view.DonutChartView;
import com.project.viewmodel.StatsViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class StatsFragment extends Fragment {

    private StatsViewModel viewModel;
    private ToastBanner banner;

    private TextView tabMonth;
    private TextView tabYear;
    private TextView tvMonth;
    private Spinner spYear;
    private TextView tvTotalLabel;
    private TextView tvTotal;
    private DonutChartView chart;
    private LinearLayout legend;
    private TextView tvEmpty;

    private List<Integer> years = new ArrayList<>(); // các năm đang có trong spYear

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_stats, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tabMonth = view.findViewById(R.id.tabMonth);
        tabYear = view.findViewById(R.id.tabYear);
        tvMonth = view.findViewById(R.id.tvMonth);
        spYear = view.findViewById(R.id.spYear);
        tvTotalLabel = view.findViewById(R.id.tvTotalLabel);
        tvTotal = view.findViewById(R.id.tvTotal);
        chart = view.findViewById(R.id.chart);
        legend = view.findViewById(R.id.legend);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        banner = new ToastBanner(view.findViewById(R.id.tvToast));
        years = new ArrayList<>();

        viewModel = new ViewModelProvider(this).get(StatsViewModel.class);

        tabMonth.setOnClickListener(v -> changeMode(false));
        tabYear.setOnClickListener(v -> changeMode(true));
        tvMonth.setOnClickListener(v -> MonthPicker.show(requireContext(),
                viewModel.getMonth(), viewModel.getMonthYear(), (month, year) -> {
                    viewModel.selectMonth(month, year);
                    updateFilter();
                }));
        spYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                viewModel.selectYear(years.get(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        viewModel.getSummary().observe(getViewLifecycleOwner(), this::render);
        viewModel.getError().observe(getViewLifecycleOwner(), event -> {
            String error = event.getContentIfNotHandled();
            if (error != null) banner.show(error, ToastBanner.ERR);
        });
        updateFilter();
        viewModel.load();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (banner != null) banner.release();
    }

    private void changeMode(boolean byYear) {
        viewModel.setByYear(byYear);
        updateFilter();
    }

    // Hiển thị ô chọn tháng hoặc ô chọn năm theo chế độ xem
    private void updateFilter() {
        boolean byYear = viewModel.isByYear();
        tabMonth.setSelected(!byYear);
        tabYear.setSelected(byYear);
        tvMonth.setVisibility(byYear ? View.GONE : View.VISIBLE);
        spYear.setVisibility(byYear ? View.VISIBLE : View.GONE);
        tvMonth.setText(MonthPicker.fieldLabel(viewModel.getMonth(), viewModel.getMonthYear()));
    }

    private void render(StatsSummary s) {
        if (s == null) return;
        renderYears(s.years);

        tvTotalLabel.setText("Tổng chi tiêu (" + s.periodLabel + ")");
        tvTotal.setText(MoneyUtils.vnd(BigDecimal.valueOf(s.total)));

        boolean empty = s.items.isEmpty();
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        chart.setVisibility(empty ? View.GONE : View.VISIBLE);
        legend.setVisibility(empty ? View.GONE : View.VISIBLE);

        long[] values = new long[s.items.size()];
        legend.removeAllViews();
        for (int i = 0; i < s.items.size(); i++) {
            values[i] = s.items.get(i).total;
            addLegendRow(s, i);
        }
        chart.setValues(values);
    }

    // Một dòng chú giải: ô màu, tên danh mục, số tiền (tỷ lệ %)
    private void addLegendRow(StatsSummary s, int index) {
        CategoryExpense e = s.items.get(index);
        View row = getLayoutInflater().inflate(R.layout.item_stats_legend, legend, false);
        row.findViewById(R.id.colorDot).setBackgroundTintList(
                ColorStateList.valueOf(DonutChartView.colorAt(index)));
        ((TextView) row.findViewById(R.id.tvName)).setText(e.categoryName);
        ((TextView) row.findViewById(R.id.tvAmount)).setText(
                MoneyUtils.vnd(BigDecimal.valueOf(e.total)) + " (" + s.percentText(e.total) + ")");
        row.findViewById(R.id.divider).setVisibility(
                index == s.items.size() - 1 ? View.GONE : View.VISIBLE);
        legend.addView(row);
    }

    private void renderYears(List<Integer> newYears) {
        if (years.equals(newYears)) return;
        years = newYears;
        List<String> labels = new ArrayList<>();
        for (int y : newYears) labels.add("Năm " + y);
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(requireContext(), R.layout.item_spinner, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spYear.setAdapter(adapter);
        spYear.setSelection(Math.max(0, newYears.indexOf(viewModel.getSelectedYear())));
    }
}
