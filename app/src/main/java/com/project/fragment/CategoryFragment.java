package com.project.fragment;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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
import com.project.adapter.CategoryAdapter;
import com.project.data.model.CategoryItem;
import com.project.utils.ToastBanner;
import com.project.viewmodel.CategoryViewModel;

import java.util.List;

public class CategoryFragment extends Fragment {

    private CategoryViewModel viewModel;
    private CategoryAdapter adapter;
    private ToastBanner banner;

    private EditText etSearch;
    private TextView tvListTitle;
    private TextView tvEmpty;
    private RecyclerView rvCategories;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_category, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etSearch = view.findViewById(R.id.etSearch);
        tvListTitle = view.findViewById(R.id.tvListTitle);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        rvCategories = view.findViewById(R.id.rvCategories);
        FloatingActionButton fab = view.findViewById(R.id.fabAdd);
        banner = new ToastBanner(view.findViewById(R.id.tvToast));

        adapter = new CategoryAdapter(new CategoryAdapter.Listener() {
            @Override
            public void onEdit(CategoryItem item) {
                openForm(item.category.id);
            }

            @Override
            public void onDelete(CategoryItem item) {
                viewModel.requestDelete(item);
            }
        });
        rvCategories.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCategories.setAdapter(adapter);
        rvCategories.setNestedScrollingEnabled(false);

        fab.setOnClickListener(v -> openForm(0));

        viewModel = new ViewModelProvider(this).get(CategoryViewModel.class);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setQuery(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        viewModel.getItems().observe(getViewLifecycleOwner(), this::render);
        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> {
            CategoryViewModel.UiMessage m = event.getContentIfNotHandled();
            if (m != null) banner.show(m.text, m.type);
        });
        viewModel.getDeleteRequest().observe(getViewLifecycleOwner(), event -> {
            CategoryViewModel.DeleteRequest r = event.getContentIfNotHandled();
            if (r != null) confirmDelete(r);
        });
        viewModel.load();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (banner != null) banner.release();
    }

    private void render(List<CategoryItem> list) {
        if (list == null) return;
        tvListTitle.setText("Danh sách danh mục (" + list.size() + ")");
        adapter.submit(list);

        boolean empty = list.isEmpty();
        tvEmpty.setText(viewModel.hasQuery()
                ? "Không tìm thấy kết quả phù hợp"
                : "Chưa có danh mục nào. Nhấn + để thêm.");
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvCategories.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void openForm(long categoryId) {
        if (!viewModel.isLoaded()) return; // chưa tải xong
        if (getChildFragmentManager().findFragmentByTag(CategoryFormSheet.TAG) != null) return;
        CategoryFormSheet.newInstance(categoryId)
                .show(getChildFragmentManager(), CategoryFormSheet.TAG);
    }

    private void confirmDelete(CategoryViewModel.DeleteRequest r) {
        String typeLabel = r.item.income ? "Thu" : "Chi";
        String message = "Bạn có chắc chắn muốn xóa danh mục \"" + r.item.category.name
                + "\" (" + typeLabel + ")?";
        if (r.transactionCount > 0) {
            message += "\n\nDanh mục này đang có " + r.transactionCount + " giao dịch. "
                    + "Sau khi xóa, các giao dịch đó sẽ hiển thị danh mục là \"Đã xóa\".";
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xác nhận")
                .setMessage(message)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đồng ý", (d, which) -> viewModel.delete(r.item.category))
                .show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(ContextCompat.getColor(requireContext(), R.color.app_red));
    }
}