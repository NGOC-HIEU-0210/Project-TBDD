package com.project.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.project.R;
import com.project.adapter.BudgetAdapter;
import com.project.data.model.BudgetItem;
import com.project.utils.ToastBanner;
import com.project.viewmodel.BudgetViewModel;

import java.util.List;

public class BudgetFragment extends Fragment {

    private BudgetViewModel viewModel;
    private BudgetAdapter adapter;
    private ToastBanner banner;

    private View cardEmpty;
    private RecyclerView rvBudgets;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_budget, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        cardEmpty = view.findViewById(R.id.cardEmpty);
        rvBudgets = view.findViewById(R.id.rvBudgets);
        banner = new ToastBanner(view.findViewById(R.id.tvToast));

        adapter = new BudgetAdapter(new BudgetAdapter.Listener() {
            @Override
            public void onEdit(BudgetItem item) {
                openForm(item.budget.id);
            }

            @Override
            public void onDelete(BudgetItem item) {
                confirmDelete(item);
            }
        });
        rvBudgets.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvBudgets.setAdapter(adapter);

        view.findViewById(R.id.fabAdd).setOnClickListener(v -> openForm(0));

        viewModel = new ViewModelProvider(this).get(BudgetViewModel.class);
        viewModel.getItems().observe(getViewLifecycleOwner(), this::render);
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> {
            BudgetViewModel.UiMessage m = event.getContentIfNotHandled();
            if (m != null) banner.show(m.text, m.type);
        });
        viewModel.load();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (banner != null) banner.release();
    }

    private void render(List<BudgetItem> list) {
        if (list == null) return;
        adapter.submit(list);
        boolean empty = list.isEmpty();
        cardEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvBudgets.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    // budgetId = 0: thêm mới
    private void openForm(long budgetId) {
        if (!viewModel.isLoaded()) return; // chưa tải xong
        if (getChildFragmentManager().findFragmentByTag(BudgetFormSheet.TAG) != null) return;
        BudgetFormSheet.newInstance(budgetId)
                .show(getChildFragmentManager(), BudgetFormSheet.TAG);
    }

    private void confirmDelete(BudgetItem item) {
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xác nhận")
                .setMessage("Bạn có chắc muốn xóa ngân sách không?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đồng ý", (d, which) -> viewModel.delete(item.budget.id))
                .show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(requireContext(), R.color.app_red));
    }
}
