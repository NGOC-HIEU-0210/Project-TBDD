package com.project.adapter;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.project.R;
import com.project.data.model.Transaction;

import com.project.data.model.TransactionItem;
import com.project.data.model.TransactionType;
import com.project.utils.MoneyUtils;


import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    public interface Listener {
        void onEdit(TransactionItem item);

        void onDelete(TransactionItem item);
    }

    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    private final List<TransactionItem> items = new ArrayList<>();
    private final Listener listener;

    public TransactionAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<TransactionItem> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        TransactionItem item = items.get(position);
        Transaction t = item.transaction;
        Context ctx = h.itemView.getContext();
        boolean income = TransactionType.INCOME.equals(t.type);

        h.tvCategory.setText(item.categoryName);

        h.tvBadge.setText(income ? "Thu" : "Chi");
        h.tvBadge.setBackgroundResource(income ? R.drawable.bg_badge_thu : R.drawable.bg_badge_chi);
        h.tvBadge.setTextColor(ContextCompat.getColor(ctx, income ? R.color.app_green : R.color.app_red));

        StringBuilder sub = new StringBuilder();
        sub.append(DATE_FORMAT.format(t.date)).append(" • ").append(item.paymentSourceName);
        if (!TextUtils.isEmpty(t.note)) sub.append(" • ").append(t.note);
        h.tvSub.setText(sub);

        h.tvAmount.setText((income ? "+" : "-") + MoneyUtils.vnd(t.amount));
        h.tvAmount.setTextColor(ContextCompat.getColor(ctx, income ? R.color.app_green : R.color.app_red));

        h.divider.setVisibility(position == items.size() - 1 ? View.GONE : View.VISIBLE);

        h.btnEdit.setOnClickListener(v -> listener.onEdit(item));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCategory;
        final TextView tvBadge;
        final TextView tvSub;
        final TextView tvAmount;
        final TextView btnEdit;
        final TextView btnDelete;
        final View divider;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvBadge = itemView.findViewById(R.id.tvBadge);
            tvSub = itemView.findViewById(R.id.tvSub);
            tvAmount = itemView.findViewById(R.id.tvAmount);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            divider = itemView.findViewById(R.id.divider);
        }
    }
}
