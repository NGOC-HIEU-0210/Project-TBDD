package com.project.fragment;

import android.graphics.Outline;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.project.R;
import com.project.utils.ToastBanner;
import com.project.viewmodel.UserViewModel;

public class AccountFormSheet extends BottomSheetDialogFragment {

    static final String RESULT = "account_saved";
    static final String CHANGE_PASSWORD = "change_password";
    private ToastBanner banner;

    static AccountFormSheet newInstance(boolean changePassword) {
        Bundle args = new Bundle();
        args.putBoolean(CHANGE_PASSWORD, changePassword);
        AccountFormSheet sheet = new AccountFormSheet();
        sheet.setArguments(args);
        return sheet;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.dialog_account_form, container, false);
    }

    @Override
    public void onStart() {
        super.onStart();
        BottomSheetDialog dialog = (BottomSheetDialog) requireDialog();
        dialog.getBehavior().setSkipCollapsed(true);
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        View sheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (sheet != null) {
            // Giữ hai góc trên bo tròn cả khi Material mở rộng bảng.
            sheet.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    int radius = Math.round(20 * view.getResources().getDisplayMetrics().density);
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight() + radius, radius);
                }
            });
            sheet.setClipToOutline(true);
        }
        dialog.getWindow().setDimAmount(0.5f);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Kết quả lưu thuộc riêng biểu mẫu, không dùng chung với kết quả đăng xuất.
        UserViewModel model = new ViewModelProvider(this).get(UserViewModel.class);
        banner = new ToastBanner(view.findViewById(R.id.tvToast));
        boolean changePassword = requireArguments().getBoolean(CHANGE_PASSWORD);
        TextView save = view.findViewById(R.id.btnSave);
        view.findViewById(R.id.btnClose).setOnClickListener(v -> dismiss());
        if (changePassword) {
            view.findViewById(R.id.sourceFields).setVisibility(View.GONE);
            view.findViewById(R.id.passwordFields).setVisibility(View.VISIBLE);
            TextView title = view.findViewById(R.id.tvFormTitle);
            title.setText(R.string.change_account_password);
            save.setText(R.string.save_account_password);
            EditText current = view.findViewById(R.id.etOldPassword);
            EditText password = view.findViewById(R.id.etNewPassword);
            EditText confirm = view.findViewById(R.id.etConfirmPassword);
            save.setOnClickListener(v -> model.changePassword(current.getText().toString(),
                    password.getText().toString(), confirm.getText().toString()));
        } else {
            EditText name = view.findViewById(R.id.etSourceName);
            EditText balance = view.findViewById(R.id.etBalance);
            save.setOnClickListener(v -> model.addSource(name.getText().toString(),
                    balance.getText().toString()));
        }

        model.getMessage().observe(getViewLifecycleOwner(), event -> {
            UserViewModel.UiMessage message = event.getContentIfNotHandled();
            if (message != null && message.type != ToastBanner.OK) {
                banner.show(message.text, message.type);
            }
        });
        model.getActionResult().observe(getViewLifecycleOwner(), event -> {
            if (Boolean.TRUE.equals(event.getContentIfNotHandled())) {
                getParentFragmentManager().setFragmentResult(RESULT, requireArguments());
                dismissAllowingStateLoss();
            }
        });
    }

    @Override
    public void onDestroyView() {
        banner.release();
        super.onDestroyView();
    }
}
