package com.project.adapter;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.project.R;
import com.project.data.model.Category;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    public interface OnCategoryActionListener {
        void onEdit(Category category, String typeLabel);
        void onDelete(Category category, String typeLabel);
    }

    public interface TypeResolver {
        String resolveType(Category category); // Trả về "Chi" hoặc "Thu"
    }

    private List<Category> items;
    private final TypeResolver typeResolver;
    private final OnCategoryActionListener listener;

    public CategoryAdapter(List<Category> items, TypeResolver typeResolver, OnCategoryActionListener listener) {
        this.items = items;
        this.typeResolver = typeResolver;
        this.listener = listener;
    }

    public void setItems(List<Category> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = items.get(position);
        String typeLabel = typeResolver.resolveType(category);

        holder.tvName.setText(category.name);
        holder.tvType.setText(typeLabel);

        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.RECTANGLE);
        badgeBg.setCornerRadius(24f);

        if ("Thu".equalsIgnoreCase(typeLabel)) {
            badgeBg.setColor(Color.parseColor("#DCFCE7"));
            holder.tvType.setTextColor(Color.parseColor("#16A34A"));
        } else {
            badgeBg.setColor(Color.parseColor("#FEE2E2"));
            holder.tvType.setTextColor(Color.parseColor("#EF4444"));
        }
        holder.tvType.setBackground(badgeBg);

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(category, typeLabel));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(category, typeLabel));
    }

    @Override
    public int getItemCount() {
        return items == null ? 0 : items.size();
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvType;
        MaterialButton btnEdit, btnDelete;

        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCategoryName);
            tvType = itemView.findViewById(R.id.tvCategoryType);
            btnEdit = itemView.findViewById(R.id.btnEditCategory);
            btnDelete = itemView.findViewById(R.id.btnDeleteCategory);
        }
    }
}