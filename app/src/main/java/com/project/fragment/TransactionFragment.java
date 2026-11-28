package com.project.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.project.R;
import com.project.adapter.TransactionAdapter;
import com.project.data.model.TransactionItem;
import com.project.data.model.TransactionOverview;
import com.project.utils.MoneyUtils;
import com.project.utils.ToastBanner;
import com.project.viewmodel.TransactionViewModel;


public class TransactionFragment extends Fragment {

    private TransactionViewModel viewModel;
    private TransactionAdapter adapter;
    private ToastBanner banner;

    private TextView tvBalance;
    private TextView tvIncome;
    private TextView tvExpense;
    private TextView tvListTitle;
    private TextView tvEmpty;
    private RecyclerView rvTransactions;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_transaction, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvBalance = view.findViewById(R.id.tvBalance);
        tvIncome = view.findViewById(R.id.tvIncome);
        tvExpense = view.findViewById(R.id.tvExpense);
        tvListTitle = view.findViewById(R.id.tvListTitle);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        rvTransactions = view.findViewById(R.id.rvTransactions);
        FloatingActionButton fab = view.findViewById(R.id.fabAdd);
        banner = new ToastBanner(view.findViewById(R.id.tvToast));

        adapter = new TransactionAdapter(new TransactionAdapter.Listener() {
            @Override
            public void onEdit(TransactionItem item) {
                openForm(item.transaction.id);
            }

            @Override
            public void onDelete(TransactionItem item) {
                confirmDelete(item);
            }
        });
        rvTransactions.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTransactions.setAdapter(adapter);
        rvTransactions.setNestedScrollingEnabled(false);

        fab.setOnClickListener(v -> openForm(0));

        viewModel = new ViewModelProvider(this).get(TransactionViewModel.class);
        viewModel.getOverview().observe(getViewLifecycleOwner(), this::render);
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> {
            TransactionViewModel.UiMessage m = event.getContentIfNotHandled();
            if (m != null) banner.show(m.text, m.type);
        });
        viewModel.load();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (banner != null) banner.release();
    }

    private void render(TransactionOverview o) {
        if (o == null) return;
        tvBalance.setText(MoneyUtils.vnd(o.totalBalance));
        tvIncome.setText("+" + MoneyUtils.vnd(o.totalIncome));
        tvExpense.setText("-" + MoneyUtils.vnd(o.totalExpense));
        tvListTitle.setText("Lịch sử giao dịch (" + o.items.size() + ")");

        adapter.submit(o.items);
        boolean empty = o.items.isEmpty();
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvTransactions.setVisibility(empty ? View.GONE : View.VISIBLE);
    }


    private void openForm(long transactionId) {
        if (viewModel.getOverview().getValue() == null) return; // chưa tải xong
        if (getChildFragmentManager().findFragmentByTag(TransactionFormSheet.TAG) != null) return;
        TransactionFormSheet.newInstance(transactionId)
                .show(getChildFragmentManager(), TransactionFormSheet.TAG);
    }


    private void confirmDelete(TransactionItem item) {
        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xác nhận")
                .setMessage("Bạn có chắc muốn xóa giao dịch này không?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đồng ý", (d, which) -> viewModel.delete(item.transaction.id))
                .show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(requireContext(), R.color.app_red));
    }
}
