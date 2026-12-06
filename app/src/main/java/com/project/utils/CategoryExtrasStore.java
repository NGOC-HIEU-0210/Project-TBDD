package com.project.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.project.data.model.Category;

import java.util.HashSet;
import java.util.Set;

public class CategoryExtrasStore {

    private static final String PREF_NAME = "category_feature_extras";
    private static final String KEY_TYPE_PREFIX = "type_cat_";
    private static final String KEY_DELETED_IDS = "deleted_category_ids";

    private final SharedPreferences prefs;

    public CategoryExtrasStore(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public String getCategoryType(Category category) {
        if (category == null) return "Chi";
        String saved = prefs.getString(KEY_TYPE_PREFIX + category.id, null);
        if (saved != null) return saved;

        // Mặc định theo tên danh mục gốc trong AppDatabase.defaultCategoriesFor
        String n = category.name == null ? "" : category.name.trim();
        if (n.equalsIgnoreCase("Lương") || n.equalsIgnoreCase("Thưởng")) {
            return "Thu";
        }
        return "Chi";
    }

    public void setCategoryType(long categoryId, String type) {
        prefs.edit().putString(KEY_TYPE_PREFIX + categoryId, type).apply();
    }

    /** Đánh dấu "đã xóa" (ẩn khỏi danh sách, giao dịch cũ hiển thị "Đã xóa"). */
    public void markCategoryDeleted(long categoryId) {
        Set<String> deleted = new HashSet<>(prefs.getStringSet(KEY_DELETED_IDS, new HashSet<>()));
        deleted.add(String.valueOf(categoryId));
        prefs.edit()
                .putStringSet(KEY_DELETED_IDS, deleted)
                .remove(KEY_TYPE_PREFIX + categoryId)
                .apply();
    }

    /** MỚI: bỏ đánh dấu (dùng khi tạo lại danh mục trùng tên, hoặc id mới trùng id cũ sau khi DB bị xóa). */
    public void unmarkCategoryDeleted(long categoryId) {
        Set<String> deleted = new HashSet<>(prefs.getStringSet(KEY_DELETED_IDS, new HashSet<>()));
        if (deleted.remove(String.valueOf(categoryId))) {
            prefs.edit().putStringSet(KEY_DELETED_IDS, deleted).apply();
        }
    }

    /** MỚI: xóa sạch thông tin phụ của danh mục đã bị xóa thật khỏi database. */
    public void forgetCategory(long categoryId) {
        unmarkCategoryDeleted(categoryId);
        prefs.edit().remove(KEY_TYPE_PREFIX + categoryId).apply();
    }

    public boolean isCategoryDeleted(long categoryId) {
        Set<String> deleted = prefs.getStringSet(KEY_DELETED_IDS, new HashSet<>());
        return deleted.contains(String.valueOf(categoryId));
    }

    // Dùng khi màn hình Giao dịch cần hiển thị tên danh mục của giao dịch cũ
    public String resolveTransactionCategoryDisplayName(long categoryId, String activeCategoryName) {
        if (isCategoryDeleted(categoryId) || activeCategoryName == null || activeCategoryName.trim().isEmpty()) {
            return "Đã xóa";
        }
        return activeCategoryName;
    }

    public boolean hasCategoryType(long categoryId) {
        return prefs.contains(KEY_TYPE_PREFIX + categoryId);
    }
}
