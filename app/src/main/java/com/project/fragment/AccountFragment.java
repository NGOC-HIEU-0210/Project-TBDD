package com.project.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.project.R;
import com.project.activity.MainActivity;
import com.project.data.model.PaymentSource;
import com.project.utils.MoneyUtils;
import com.project.utils.ToastBanner;
import com.project.viewmodel.UserViewModel;

public class AccountFragment extends Fragment {

    private ToastBanner banner;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_account, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvName = view.findViewById(R.id.tvName);
        TextView tvEmail = view.findViewById(R.id.tvEmail);
        ViewGroup sourceList = view.findViewById(R.id.sourceList);
        banner = new ToastBanner(view.findViewById(R.id.tvToast));

        UserViewModel viewModel = new ViewModelProvider(this).get(UserViewModel.class);
        view.findViewById(R.id.btnChangePassword).setOnClickListener(v -> showForm(true));
        view.findViewById(R.id.btnAddSource).setOnClickListener(v -> showForm(false));
        view.findViewById(R.id.btnLogout).setOnClickListener(v -> viewModel.logout());
        getChildFragmentManager().setFragmentResultListener(AccountFormSheet.RESULT,
                getViewLifecycleOwner(), (key, result) -> banner.show(
                        result.getBoolean(AccountFormSheet.CHANGE_PASSWORD)
                                ? "Đổi mật khẩu thành công" : "Đã thêm nguồn tiền", ToastBanner.OK));

        viewModel.getSources().observe(getViewLifecycleOwner(), sources -> {
            sourceList.removeAllViews();
            for (int i = 0; i < sources.size(); i++) {
                PaymentSource source = sources.get(i);
                View row = getLayoutInflater().inflate(R.layout.item_account_source, sourceList, false);
                TextView name = row.findViewById(R.id.tvSourceName);
                TextView balance = row.findViewById(R.id.tvBalance);
                name.setText(source.name);
                balance.setText(MoneyUtils.vnd(source.balance));
                if (i == sources.size() - 1) {
                    row.setPadding(0, row.getPaddingTop(), 0, 0);
                }
                sourceList.addView(row);
            }
        });

        viewModel.getCurrentUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                tvName.setText(user.name != null && !user.name.isEmpty() ? user.name : "Người dùng");
                tvEmail.setText(user.email);
            }
        });

        viewModel.getMessage().observe(getViewLifecycleOwner(), event -> {
            UserViewModel.UiMessage m = event.getContentIfNotHandled();
            if (m != null) banner.show(m.text, m.type);
        });

        viewModel.getActionResult().observe(getViewLifecycleOwner(), event -> {
            Boolean success = event.getContentIfNotHandled();
            if (success != null && success) {
                // Đăng xuất thành công -> chuyển về LoginActivity
                Intent intent = new Intent(requireContext(), MainActivity.LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                requireActivity().finish();
            }
        });

        viewModel.loadAccount();
    }

    private void showForm(boolean changePassword) {
        if (getChildFragmentManager().findFragmentByTag("account_form") == null) {
            AccountFormSheet.newInstance(changePassword).showNow(getChildFragmentManager(), "account_form");
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (banner != null) banner.release();
    }
}