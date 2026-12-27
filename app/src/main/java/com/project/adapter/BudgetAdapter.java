package com.project.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.project.R;
import com.project.data.model.BudgetItem;
import com.project.utils.MoneyUtils;
import com.project.utils.MonthPicker;

import java.util.ArrayList;
import java.util.List;

public class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.ViewHolder> {

    public interface Listener {
        void onEdit(BudgetItem item);

        void onDelete(BudgetItem item);
    }

    private final List<BudgetItem> items = new ArrayList<>();
    private final Listener listener;

    public BudgetAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<BudgetItem> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_budget, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        BudgetItem item = items.get(position);
        Context ctx = h.itemView.getContext();
        boolean over = item.isOverLimit();
        int percent = item.percentSpent();

        h.tvCategory.setText(item.categoryName);
        h.tvMonth.setText("Tháng " + MonthPicker.shortLabel(item.budget.month, item.budget.year));

        // Trong hạn mức: nhãn % màu xanh lá, thanh xanh dương. Vượt hạn mức: tất cả màu đỏ
        h.tvBadge.setText(over ? "Vượt hạn mức" : percent + "%");
        h.tvBadge.setBackgroundResource(over ? R.drawable.bg_badge_chi : R.drawable.bg_badge_thu);
        h.tvBadge.setTextColor(ContextCompat.getColor(ctx, over ? R.color.app_red : R.color.app_green));

        h.progress.setIndicatorColor(
                ContextCompat.getColor(ctx, over ? R.color.app_red : R.color.app_primary));
        h.progress.setProgressCompat(percent, false);

        h.tvSpent.setText(MoneyUtils.vnd(item.spent));
        h.tvSpent.setTextColor(ContextCompat.getColor(ctx, over ? R.color.app_red : R.color.app_text));
        h.tvLimit.setText(MoneyUtils.vnd(item.budget.limitAmount));

        h.btnEdit.setOnClickListener(v -> listener.onEdit(item));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCategory;
        final TextView tvMonth;
        final TextView tvBadge;
        final LinearProgressIndicator progress;
        final TextView tvSpent;
        final TextView tvLimit;
        final TextView btnEdit;
        final TextView btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvMonth = itemView.findViewById(R.id.tvMonth);
            tvBadge = itemView.findViewById(R.id.tvBadge);
            progress = itemView.findViewById(R.id.progress);
            tvSpent = itemView.findViewById(R.id.tvSpent);
            tvLimit = itemView.findViewById(R.id.tvLimit);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
