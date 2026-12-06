package com.project.data.repository;

import android.content.Context;

import com.project.data.AppDatabase;
import com.project.data.dao.CategoryDao;
import com.project.data.model.Category;
import com.project.data.model.CategoryItem;
import com.project.data.model.TransactionType;
import com.project.utils.Callback;
import com.project.utils.CategoryExtrasStore;

import java.util.ArrayList;
import java.util.List;

public class CategoryRepository extends BaseRepository {

    private static final String LABEL_INCOME = "Thu";
    private static final String LABEL_EXPENSE = "Chi";

    private final CategoryDao dao;
    private final CategoryExtrasStore extras;

    public CategoryRepository(Context context) {
        super(context);
        this.dao = db.categoryDao();
        this.extras = new CategoryExtrasStore(context);
    }

    // Tải danh sách danh mục (chưa bị xóa) kèm loại Thu/Chi
    public void load(long userId, Callback<List<CategoryItem>> callback) {
        run(() -> {
            List<Category> list = dao.getByUserId(userId);
            if (list == null || list.isEmpty()) {
                seedDefaults(userId);
                list = dao.getByUserId(userId);
            }
            List<CategoryItem> result = new ArrayList<>();
            if (list != null) {
                for (Category c : list) {
                    if (extras.isCategoryDeleted(c.id)) continue;
                    result.add(new CategoryItem(c, isIncome(c)));
                }
            }
            return result;
        }, callback);
    }

    // Số giao dịch đang dùng danh mục (để cảnh báo khi xóa)
    public void countTransactions(long categoryId, Callback<Integer> callback) {
        run(() -> dao.countTransactions(categoryId), callback);
    }

    // Thêm (editing == null) hoặc sửa danh mục
    public void save(long userId, Category editing, String name, boolean income,
                     Callback<Void> callback) {
        runVoid(() -> doSave(userId, editing, name, income), callback);
    }

    // Xóa: không có giao dịch -> xóa hẳn; có giao dịch -> chỉ ẩn (giao dịch cũ hiển thị "Đã xóa")
    public void delete(Category category, Callback<Void> callback) {
        runVoid(() -> doDelete(category), callback);
    }

    // ---------- Nội bộ ----------

    private void doSave(long userId, Category editing, String name, boolean income) {
        String type = income ? LABEL_INCOME : LABEL_EXPENSE;

        Category hidden = null; // danh mục đã xóa (còn trong DB vì có giao dịch) trùng tên
        for (Category c : dao.getByUserId(userId)) {
            boolean other = editing == null || c.id != editing.id;
            if (!other || !c.name.equalsIgnoreCase(name)) continue;
            if (extras.isCategoryDeleted(c.id)) {
                hidden = c;
            } else {
                throw new IllegalStateException("Tên danh mục đã tồn tại");
            }
        }

        if (editing == null) {
            if (hidden != null) {
                Category revived = new Category(userId, name);
                revived.id = hidden.id;
                dao.update(revived);
                extras.unmarkCategoryDeleted(hidden.id);
                extras.setCategoryType(hidden.id, type);
            } else {
                long newId = dao.insert(new Category(userId, name));
                if (newId > 0) {
                    extras.unmarkCategoryDeleted(newId);
                    extras.setCategoryType(newId, type);
                }
            }
        } else {
            if (hidden != null) {
                throw new IllegalStateException(
                        "Tên này trùng với một danh mục đã xóa trước đó, vui lòng chọn tên khác");
            }
            Category updated = new Category(editing.userId, name);
            updated.id = editing.id;
            dao.update(updated);
            extras.setCategoryType(editing.id, type);
        }
    }

    private void doDelete(Category category) {
        int count = dao.countTransactions(category.id);
        boolean removed = false;
        if (count == 0) {
            try {
                dao.delete(category);
                removed = true;
            } catch (Exception ignored) {
                // vừa phát sinh giao dịch -> chuyển sang cách ẩn bên dưới
            }
        }
        if (removed) extras.forgetCategory(category.id);
        else extras.markCategoryDeleted(category.id);
    }

    private void seedDefaults(long userId) {
        for (Category def : AppDatabase.defaultCategoriesFor(userId)) {
            try {
                long id = dao.insert(def);
                if (id > 0) {
                    def.id = id;
                    extras.unmarkCategoryDeleted(id);
                    extras.setCategoryType(id, extras.getCategoryType(def));
                }
            } catch (Exception ignored) {
                // trùng tên -> bỏ qua
            }
        }
    }

    // Loại đã lưu thì dùng; chưa có thì suy ra từ giao dịch thật (khớp với màn Giao dịch),
    // không có giao dịch thì đoán theo tên.
    private boolean isIncome(Category c) {
        if (extras.hasCategoryType(c.id)) {
            return LABEL_INCOME.equalsIgnoreCase(extras.getCategoryType(c));
        }
        String type = extras.getCategoryType(c); // mặc định theo tên
        if (dao.countTransactionsByType(c.id, TransactionType.INCOME) > 0) {
            type = LABEL_INCOME;
        } else if (dao.countTransactionsByType(c.id, TransactionType.EXPENSE) > 0) {
            type = LABEL_EXPENSE;
        }
        extras.setCategoryType(c.id, type);
        return LABEL_INCOME.equals(type);
    }
}