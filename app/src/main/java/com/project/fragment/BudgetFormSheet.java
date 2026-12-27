package com.project.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.project.R;
import com.project.data.model.BudgetItem;
import com.project.data.model.Category;
import com.project.utils.DateUtils;
import com.project.utils.MonthPicker;
import com.project.utils.ToastBanner;
import com.project.viewmodel.BudgetViewModel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class BudgetFormSheet extends BottomSheetDialogFragment {

    public static final String TAG = "BudgetFormSheet";
    private static final String ARG_ID = "budget_id";
    private static final String STATE_MONTH = "state_month";
    private static final String STATE_YEAR = "state_year";
    private static final float LOCKED_ALPHA = 0.55f;

    private BudgetViewModel viewModel;
    private ToastBanner banner;

    private BudgetItem editing; // null = thêm mới
    private List<Category> categories = new ArrayList<>();
    private int month;
    private int year;

    private Spinner spCategory;
    private TextView tvMonth;
    private EditText etLimit;
    private Button btnSave;

    public static BudgetFormSheet newInstance(long budgetId) {
        BudgetFormSheet sheet = new BudgetFormSheet();
        Bundle args = new Bundle();
        args.putLong(ARG_ID, budgetId);
        sheet.setArguments(args);
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_budget_form, container, false);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() instanceof BottomSheetDialog) {
            BottomSheetBehavior<FrameLayout> behavior = ((BottomSheetDialog) getDialog()).getBehavior();
            behavior.setSkipCollapsed(true);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireParentFragment()).get(BudgetViewModel.class);
        long id = requireArguments().getLong(ARG_ID, 0);
        if (id != 0) editing = viewModel.findById(id);
        if (!viewModel.isLoaded() || (id != 0 && editing == null)) {
            dismissAllowingStateLoss(); // chưa tải xong hoặc ngân sách đã bị xóa
            return;
        }

        banner = new ToastBanner(view.findViewById(R.id.tvFormToast));
        spCategory = view.findViewById(R.id.spCategory);
        tvMonth = view.findViewById(R.id.tvMonth);
        etLimit = view.findViewById(R.id.etLimit);
        btnSave = view.findViewById(R.id.btnSave);

        TextView tvTitle = view.findViewById(R.id.tvFormTitle);
        tvTitle.setText(editing != null ? "Sửa ngân sách" : "Thêm ngân sách");
        btnSave.setText(editing != null ? "Cập nhật" : "Lưu ngân sách");

        if (editing != null) setupEdit(savedInstanceState);
        else setupAdd(savedInstanceState);

        view.findViewById(R.id.btnClose).setOnClickListener(v -> dismiss());
        btnSave.setOnClickListener(v -> onSaveClicked());

        viewModel.getSaveResult().observe(getViewLifecycleOwner(), event -> {
            Boolean success = event.getContentIfNotHandled();
            if (success == null) return;
            if (success) dismissAllowingStateLoss();
            else btnSave.setEnabled(true);
        });
        viewModel.getFormError().observe(getViewLifecycleOwner(), event -> {
            String error = event.getContentIfNotHandled();
            if (error != null) banner.show(error, ToastBanner.ERR);
        });
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_MONTH, month);
        outState.putInt(STATE_YEAR, year);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (banner != null) banner.release();
    }

    // Thêm: chọn danh mục chi, chọn tháng (mặc định tháng hiện tại)
    private void setupAdd(@Nullable Bundle savedInstanceState) {
        categories = viewModel.getExpenseCategories();
        List<String> names = new ArrayList<>();
        for (Category c : categories) names.add(c.name);
        setCategoryNames(names);

        Date today = new Date();
        month = DateUtils.getMonth(today);
        year = DateUtils.getYear(today);
        if (savedInstanceState != null) {
            month = savedInstanceState.getInt(STATE_MONTH, month);
            year = savedInstanceState.getInt(STATE_YEAR, year);
        }
        tvMonth.setText(MonthPicker.fieldLabel(month, year));
        tvMonth.setOnClickListener(v -> MonthPicker.show(requireContext(), month, year, (m, y) -> {
            month = m;
            year = y;
            tvMonth.setText(MonthPicker.fieldLabel(m, y));
        }));
    }

    // Sửa: khóa danh mục và tháng, chỉ cho đổi hạn mức
    private void setupEdit(@Nullable Bundle savedInstanceState) {
        List<String> names = new ArrayList<>();
        names.add(editing.categoryName);
        setCategoryNames(names);
        spCategory.setEnabled(false);
        spCategory.setAlpha(LOCKED_ALPHA);

        month = editing.budget.month;
        year = editing.budget.year;
        tvMonth.setText(MonthPicker.fieldLabel(month, year));
        tvMonth.setEnabled(false);
        tvMonth.setAlpha(LOCKED_ALPHA);

        if (savedInstanceState == null) {
            etLimit.setText(editing.budget.limitAmount.toBigInteger().toString());
        }
    }

    private void setCategoryNames(List<String> names) {
        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(requireContext(), R.layout.item_spinner, names);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);
    }

    // Bấm "Lưu ngân sách" / "Cập nhật"
    private void onSaveClicked() {
        if (editing == null && categories.isEmpty()) {
            banner.show("Chưa có danh mục chi nào, hãy thêm danh mục trước", ToastBanner.ERR);
            return;
        }
        BigDecimal limit = parseAmount(etLimit.getText().toString().trim());
        if (limit == null || limit.signum() <= 0) {
            banner.show("Hạn mức không hợp lệ, vui lòng nhập số lớn hơn 0", ToastBanner.ERR);
            etLimit.requestFocus();
            return;
        }
        // Sửa mà không thay đổi gì -> đóng form, không ghi DB
        if (editing != null && editing.budget.limitAmount.compareTo(limit) == 0) {
            dismiss();
            return;
        }

        btnSave.setEnabled(false);
        if (editing != null) {
            viewModel.updateLimit(editing.budget.id, limit);
        } else {
            viewModel.add(categories.get(spCategory.getSelectedItemPosition()), month, year, limit);
        }
    }

    @Nullable
    private static BigDecimal parseAmount(String text) {
        try {
            return new BigDecimal(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
