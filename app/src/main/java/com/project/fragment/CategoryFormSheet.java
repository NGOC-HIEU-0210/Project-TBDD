package com.project.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.project.R;
import com.project.data.model.CategoryItem;
import com.project.utils.ToastBanner;
import com.project.viewmodel.CategoryViewModel;

public class CategoryFormSheet extends BottomSheetDialogFragment {

    public static final String TAG = "CategoryFormSheet";
    private static final String ARG_ID = "category_id";

    private CategoryViewModel viewModel;
    private ToastBanner banner;
    private CategoryItem editing;

    private EditText etName;
    private Spinner spType;
    private Button btnSave;

    public static CategoryFormSheet newInstance(long categoryId) {
        CategoryFormSheet sheet = new CategoryFormSheet();
        Bundle args = new Bundle();
        args.putLong(ARG_ID, categoryId);
        sheet.setArguments(args);
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_category_form, container, false);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() instanceof BottomSheetDialog) {
            BottomSheetBehavior<FrameLayout> behavior = ((BottomSheetDialog) getDialog()).getBehavior();
            behavior.setSkipCollapsed(true);
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireParentFragment()).get(CategoryViewModel.class);
        long id = requireArguments().getLong(ARG_ID, 0);

        if (id != 0) {
            editing = viewModel.findById(id);
            if (editing == null) { // danh mục không còn tồn tại / chưa tải xong
                dismissAllowingStateLoss();
                return;
            }
        }

        banner = new ToastBanner(view.findViewById(R.id.tvFormToast));
        etName = view.findViewById(R.id.etName);
        spType = view.findViewById(R.id.spType);
        btnSave = view.findViewById(R.id.btnSave);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), R.layout.item_spinner,
                new String[]{"Chi tiêu", "Thu nhập"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(adapter);

        TextView tvTitle = view.findViewById(R.id.tvFormTitle);
        tvTitle.setText(editing != null ? "Sửa danh mục" : "Thêm danh mục");
        btnSave.setText(editing != null ? "Cập nhật" : "Lưu danh mục");

        if (editing != null && savedInstanceState == null) {
            etName.setText(editing.category.name);
            spType.setSelection(editing.income ? 1 : 0);
        }

        view.findViewById(R.id.btnClose).setOnClickListener(v -> dismiss());
        btnSave.setOnClickListener(v -> onSaveClicked());

        viewModel.getSaveResult().observe(getViewLifecycleOwner(), event -> {
            Boolean success = event.getContentIfNotHandled();
            if (success == null) return;
            if (success) dismissAllowingStateLoss();
            else btnSave.setEnabled(true);
        });
        viewModel.getFormError().observe(getViewLifecycleOwner(), event -> {
            String error = event.getContentIfNotHandled();
            if (error != null) banner.show(error, ToastBanner.ERR);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (banner != null) banner.release();
    }

    private void onSaveClicked() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            banner.show("Vui lòng nhập tên danh mục", ToastBanner.ERR);
            etName.requestFocus();
            return;
        }
        boolean income = spType.getSelectedItemPosition() == 1;

        // Sửa mà không thay đổi gì -> chỉ đóng form
        if (editing != null && name.equals(editing.category.name) && income == editing.income) {
            dismiss();
            return;
        }

        btnSave.setEnabled(false);
        viewModel.save(editing != null ? editing.category : null, name, income);
    }
}