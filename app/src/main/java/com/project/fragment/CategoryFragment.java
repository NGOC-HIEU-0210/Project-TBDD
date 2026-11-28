package com.project.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.project.R;
import com.project.adapter.CategoryAdapter;
import com.project.data.AppDatabase;
import com.project.data.dao.CategoryDao;
import com.project.data.model.Category;
import com.project.utils.CategoryExtrasStore;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class CategoryFragment extends Fragment {
    private EditText edtSearchCategory;
    private RecyclerView rvCategories;
    private TextView tvEmptySearch;

    private CategoryAdapter adapter;
    private CategoryDao categoryDao;
    private CategoryExtrasStore extrasStore;

    private final List<Category> allCategories = new ArrayList<>(); // chỉ gồm danh mục chưa bị xóa
    private long currentUserId = 1L;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category, container, false);

        edtSearchCategory = view.findViewById(R.id.edtSearchCategory);
        rvCategories = view.findViewById(R.id.rvCategories);
        tvEmptySearch = view.findViewById(R.id.tvEmptySearch);
        FloatingActionButton fabAddCategory = view.findViewById(R.id.fabAddCategory);

        if (getArguments() != null && getArguments().containsKey("user_id")) {
            currentUserId = getArguments().getLong("user_id", 1L);
        }

        categoryDao = AppDatabase.getInstance(requireContext()).categoryDao();
        extrasStore = new CategoryExtrasStore(requireContext());

        setupRecyclerView();
        setupSearch();
        fabAddCategory.setOnClickListener(v -> openCategoryFormDialog(null, "Chi"));

        seedDefaultsIfEmpty();
        return view;
    }

    private void setupRecyclerView() {
        adapter = new CategoryAdapter(
                new ArrayList<>(),
                category -> extrasStore.getCategoryType(category),
                new CategoryAdapter.OnCategoryActionListener() {
                    @Override
                    public void onEdit(Category category, String typeLabel) {
                        openCategoryFormDialog(category, typeLabel);
                    }

                    @Override
                    public void onDelete(Category category, String typeLabel) {
                        confirmDeleteCategory(category, typeLabel);
                    }
                }
        );

        rvCategories.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCategories.addItemDecoration(
                new DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        );
        rvCategories.setAdapter(adapter);
    }

    private void setupSearch() {
        edtSearchCategory.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applySearchFilter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // ---------- Dữ liệu ----------

    private void ui(Runnable r) {
        if (isAdded() && getActivity() != null) getActivity().runOnUiThread(r);
    }

    private void toast(String m) {
        if (isAdded()) Toast.makeText(requireContext(), m, Toast.LENGTH_SHORT).show();
    }

    /** Tạo danh mục mặc định cho user chưa có danh mục nào. user phải tồn tại (xem MainActivity). */
    private void seedDefaultsIfEmpty() {
        AppDatabase.databaseExecutor.execute(() -> {
            String error = null;
            List<Category> existing = categoryDao.getByUserId(currentUserId);
            if (existing == null || existing.isEmpty()) {
                // Nguồn dữ liệu gốc: AppDatabase.defaultCategoriesFor
                for (Category def : AppDatabase.defaultCategoriesFor(currentUserId)) {
                    try {
                        long id = categoryDao.insert(def);
                        if (id > 0) {
                            def.id = id;
                            extrasStore.unmarkCategoryDeleted(id);
                            extrasStore.setCategoryType(id, extrasStore.getCategoryType(def));
                        }
                    } catch (Exception e) {
                        error = e.getMessage();
                    }
                }
            }
            final String err = error;
            if (err != null) ui(() -> toast("Không tạo được danh mục mặc định: " + err));
            reloadListFromDb();
        });
    }

    /** Lấy từ DB và loại các danh mục đã bị xóa (đánh dấu trong extrasStore). */
    private List<Category> loadVisibleFromDb() {
        List<Category> list = categoryDao.getByUserId(currentUserId);
        List<Category> visible = new ArrayList<>();
        if (list != null) {
            for (Category c : list) {
                if (!extrasStore.isCategoryDeleted(c.id)) visible.add(c);
            }
        }
        return visible;
    }

    private void reloadListFromDb() {
        AppDatabase.databaseExecutor.execute(() -> {
            List<Category> visible = loadVisibleFromDb();
            ui(() -> {
                allCategories.clear();
                allCategories.addAll(visible);
                applySearchFilter(edtSearchCategory.getText().toString());
            });
        });
    }

    // ---------- Tìm kiếm (Bảng 2.8) ----------

    private void applySearchFilter(String rawQuery) {
        String query = rawQuery == null ? "" : rawQuery.trim().toLowerCase(Locale.ROOT);
        List<Category> filtered = new ArrayList<>();

        for (Category item : allCategories) {
            String name = item.name == null ? "" : item.name.toLowerCase(Locale.ROOT);
            if (query.isEmpty() || name.contains(query)) {
                filtered.add(item);
            }
        }

        adapter.setItems(filtered);
        boolean empty = filtered.isEmpty();
        rvCategories.setVisibility(empty ? View.GONE : View.VISIBLE);
        tvEmptySearch.setVisibility(empty ? View.VISIBLE : View.GONE);
    }

    // ---------- Thêm / Sửa ----------

    private void openCategoryFormDialog(@Nullable Category editingCategory, String currentType) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View sheetView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_category_form, null, false);
        dialog.setContentView(sheetView);

        TextView tvSheetTitle = sheetView.findViewById(R.id.tvSheetTitle);
        ImageButton btnCloseSheet = sheetView.findViewById(R.id.btnCloseSheet);
        EditText edtCategoryName = sheetView.findViewById(R.id.edtCategoryName);
        Spinner spnCategoryType = sheetView.findViewById(R.id.spnCategoryType);
        MaterialButton btnSaveCategory = sheetView.findViewById(R.id.btnSaveCategory);

        String[] types = {"Chi", "Thu"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, types);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategoryType.setAdapter(spinnerAdapter);

        if (editingCategory != null) {
            tvSheetTitle.setText("Sửa danh mục");
            btnSaveCategory.setText("Cập nhật");
            edtCategoryName.setText(editingCategory.name);
            spnCategoryType.setSelection("Thu".equalsIgnoreCase(currentType) ? 1 : 0);
        } else {
            tvSheetTitle.setText("Thêm danh mục");
            btnSaveCategory.setText("Lưu");
            spnCategoryType.setSelection(0);
        }

        btnCloseSheet.setOnClickListener(v -> dialog.dismiss());

        btnSaveCategory.setOnClickListener(v -> {
            final String name = edtCategoryName.getText().toString().trim();
            final String selectedType = (String) spnCategoryType.getSelectedItem();

            if (name.isEmpty()) {
                edtCategoryName.setError("Vui lòng nhập tên danh mục");
                edtCategoryName.requestFocus();
                return;
            }

            // Sửa mà không thay đổi gì -> chỉ đóng form, không ghi DB
            if (editingCategory != null
                    && name.equals(editingCategory.name)
                    && selectedType.equalsIgnoreCase(currentType)) {
                dialog.dismiss();
                return;
            }

            long ignoreId = editingCategory != null ? editingCategory.id : -1L;
            if (isDuplicateName(name, ignoreId)) {
                edtCategoryName.setError("Tên danh mục đã tồn tại");
                edtCategoryName.requestFocus();
                return;
            }

            AppDatabase.databaseExecutor.execute(() -> {
                final String error = saveCategory(editingCategory, name, selectedType);
                ui(() -> {
                    if (error != null) {
                        edtCategoryName.setError(error);
                        edtCategoryName.requestFocus();
                        return;
                    }
                    if (dialog.isShowing()) dialog.dismiss();
                    toast(editingCategory == null ? "Thêm thành công" : "Cập nhật thành công");
                    reloadListFromDb();
                });
            });
        });

        dialog.show();
    }

    /** Chạy ở luồng nền. Trả về null nếu thành công, hoặc thông báo lỗi. */
    private String saveCategory(@Nullable Category editing, String name, String type) {
        try {
            // Tìm danh mục đã bị xóa (còn nằm trong DB vì có giao dịch) mà trùng tên
            Category hidden = null;
            for (Category c : categoryDao.getByUserId(currentUserId)) {
                boolean other = editing == null || c.id != editing.id;
                if (other && c.name.equalsIgnoreCase(name) && extrasStore.isCategoryDeleted(c.id)) {
                    hidden = c;
                }
            }

            if (editing == null) {
                if (hidden != null) {
                    // Tạo lại danh mục trùng tên với danh mục đã xóa: dùng lại bản ghi cũ
                    Category revived = new Category(currentUserId, name);
                    revived.id = hidden.id;
                    categoryDao.update(revived);
                    extrasStore.unmarkCategoryDeleted(hidden.id);
                    extrasStore.setCategoryType(hidden.id, type);
                } else {
                    long newId = categoryDao.insert(new Category(currentUserId, name));
                    if (newId > 0) {
                        extrasStore.unmarkCategoryDeleted(newId);
                        extrasStore.setCategoryType(newId, type);
                    }
                }
            } else {
                if (hidden != null) {
                    return "Tên này trùng với một danh mục đã xóa trước đó, vui lòng chọn tên khác";
                }
                // Tạo object mới, không sửa trực tiếp item đang hiển thị
                Category updated = new Category(editing.userId, name);
                updated.id = editing.id;
                categoryDao.update(updated);
                extrasStore.setCategoryType(editing.id, type);
            }
            return null;
        } catch (Exception e) {
            return "Không thể lưu: " + e.getMessage();
        }
    }

    private boolean isDuplicateName(String candidateName, long ignoreId) {
        String target = candidateName.trim().toLowerCase(Locale.ROOT);
        for (Category item : allCategories) {
            if (item.id == ignoreId) continue;
            String existingName = item.name == null ? "" : item.name.trim().toLowerCase(Locale.ROOT);
            if (existingName.equals(target)) {
                return true;
            }
        }
        return false;
    }

    // ---------- Xóa ----------

    private void confirmDeleteCategory(Category category, String typeLabel) {
        // Bước 2: kiểm tra giao dịch liên quan rồi mới hỏi xác nhận
        AppDatabase.databaseExecutor.execute(() -> {
            final int count = categoryDao.countTransactions(category.id);
            ui(() -> {
                String message = "Bạn có chắc chắn muốn xóa danh mục \"" + category.name
                        + "\" (" + typeLabel + ")?";
                if (count > 0) {
                    message += "\n\nDanh mục này đang có " + count + " giao dịch. "
                            + "Sau khi xóa, các giao dịch đó sẽ hiển thị danh mục là \"Đã xóa\".";
                }

                new AlertDialog.Builder(requireContext())
                        .setTitle("Xác nhận xóa")
                        .setMessage(message)
                        .setPositiveButton("Xóa", (d, w) -> performDelete(category))
                        .setNegativeButton("Hủy", null)
                        .show();
            });
        });
    }

    private void performDelete(Category category) {
        AppDatabase.databaseExecutor.execute(() -> {
            int count = categoryDao.countTransactions(category.id);
            boolean removedFromDb = false;

            // Không có giao dịch -> xóa hẳn. Có giao dịch -> giữ bản ghi (khóa ngoại RESTRICT) và chỉ ẩn đi.
            if (count == 0) {
                try {
                    categoryDao.delete(category);
                    removedFromDb = true;
                } catch (Exception ignored) {
                    // vừa phát sinh giao dịch -> chuyển sang cách ẩn bên dưới
                }
            }

            if (removedFromDb) extrasStore.forgetCategory(category.id);
            else extrasStore.markCategoryDeleted(category.id);

            ui(() -> {
                toast("Đã xóa danh mục");
                reloadListFromDb();
            });
        });
    }
}
