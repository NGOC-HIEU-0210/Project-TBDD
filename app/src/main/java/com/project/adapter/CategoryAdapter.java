package com.project.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.project.R;
import com.project.data.model.CategoryItem;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    public interface Listener {
        void onEdit(CategoryItem item);

        void onDelete(CategoryItem item);
    }

    private final List<CategoryItem> items = new ArrayList<>();
    private final Listener listener;

    public CategoryAdapter(Listener listener) {
        this.listener = listener;
    }

    public void submit(List<CategoryItem> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        CategoryItem item = items.get(position);
        Context ctx = h.itemView.getContext();

        h.tvName.setText(item.category.name);

        h.tvBadge.setText(item.income ? "Thu" : "Chi");
        h.tvBadge.setBackgroundResource(item.income ? R.drawable.bg_badge_thu : R.drawable.bg_badge_chi);
        h.tvBadge.setTextColor(ContextCompat.getColor(ctx, item.income ? R.color.app_green : R.color.app_red));

        h.divider.setVisibility(position == items.size() - 1 ? View.GONE : View.VISIBLE);

        h.btnEdit.setOnClickListener(v -> listener.onEdit(item));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvBadge;
        final TextView btnEdit;
        final TextView btnDelete;
        final View divider;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvBadge = itemView.findViewById(R.id.tvBadge);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            divider = itemView.findViewById(R.id.divider);
        }
    }
}