package com.project.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.project.R;
import com.project.fragment.AccountFragment;
import com.project.fragment.BudgetFragment;
import com.project.fragment.CategoryFragment;
import com.project.fragment.PlaceholderFragment;
import com.project.fragment.StatsFragment;
import com.project.fragment.TransactionFragment;
import com.project.utils.DemoDataSeeder;
import com.project.utils.SessionManager;
import com.project.utils.ToastBanner;
import com.project.viewmodel.UserViewModel.RecoveryStep;
import com.project.viewmodel.UserViewModel;

public class MainActivity extends AppCompatActivity {

    private static final String KEY_TAB = "current_tab";

    private static final int[] TAB_IDS = {
            R.id.tab_transactions, R.id.tab_categories, R.id.tab_budgets,
            R.id.tab_stats, R.id.tab_account
    };
    private static final String[] TITLES = {
            "Giao dịch", "Danh mục", "Ngân sách", "Thống kê", "Tài khoản"
    };
    private static final String[] SUBTITLES = {
            "Theo dõi thu chi & số dư ví", "Quản lý & tìm kiếm danh mục",
            "Hạn mức chi tiêu theo tháng", "Biểu đồ phân bổ chi tiêu",
            "Thông tin cá nhân & bảo mật"
    };

    private final TextView[] tabs = new TextView[TAB_IDS.length];
    private int currentTab = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Kiểm tra phiên đăng nhập, nếu chưa đăng nhập thì chuyển về LoginActivity
        SessionManager session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_transaction); // layout có thanh tab + fragment_container
        WindowCompat.getInsetsController(getWindow(), findViewById(R.id.main))
                .setAppearanceLightStatusBars(false);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            findViewById(R.id.bottom_nav_container).setPadding(0, 0, 0, systemBars.bottom);
            return insets;
        });

        for (int i = 0; i < TAB_IDS.length; i++) {
            final int index = i;
            tabs[i] = findViewById(TAB_IDS[i]);
            tabs[i].setOnClickListener(v -> selectTab(index));
        }

        // Nạp dữ liệu mẫu (chỉ lần đầu) rồi mới hiển thị màn hình để không bị rỗng
        final int startTab = savedInstanceState != null ? savedInstanceState.getInt(KEY_TAB, 0) : 0;
        if (savedInstanceState == null) {
            selectTab(startTab);
        } else {
            currentTab = startTab;      // fragment đã được hệ thống khôi phục
            updateTabSelection();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAB, currentTab);
    }

    private void selectTab(int index) {
        if (index == currentTab) return;
        currentTab = index;
        updateTabSelection();

        Fragment fragment;
        switch (index) {
            case 0:
                fragment = new TransactionFragment();
                break;
            case 1:
                fragment = new CategoryFragment();
                break;
            case 2:
                fragment = new BudgetFragment();
                break;
            case 3:
                fragment = new StatsFragment();
                break;
            case 4:
                fragment = new AccountFragment();
                break;
            default:
                fragment = PlaceholderFragment.newInstance(TITLES[index], SUBTITLES[index]);
                break;
        }
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commitAllowingStateLoss();
    }

    private void updateTabSelection() {
        for (int i = 0; i < tabs.length; i++) {
            tabs[i].setSelected(i == currentTab);
        }
    }

    // ===================== LoginActivity =====================
    public static class LoginActivity extends AppCompatActivity {

        private UserViewModel viewModel;
        private ToastBanner banner;
        private EditText etEmail, etPassword;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_login);
            DemoDataSeeder.seedIfNeeded(this); // tạo tài khoản demo nếu chưa có
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });

            etEmail = findViewById(R.id.etEmail);
            etPassword = findViewById(R.id.etPassword);
            MaterialButton btnLogin = findViewById(R.id.btnLogin);
            TextView tvRegister = findViewById(R.id.tvRegister);
            TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
            banner = new ToastBanner(findViewById(R.id.tvToast));

            viewModel = new ViewModelProvider(this).get(UserViewModel.class);

            btnLogin.setOnClickListener(v -> {
                String email = etEmail.getText().toString();
                String password = etPassword.getText().toString();
                viewModel.login(email, password);
            });

            tvRegister.setOnClickListener(v -> {
                startActivity(new Intent(this, RegisterActivity.class));
            });

            ActivityResultLauncher<Intent> recovery = registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(), result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            etPassword.setText("");
                            Toast.makeText(this, "Đặt lại mật khẩu thành công", Toast.LENGTH_SHORT).show();
                        }
                    });
            tvForgotPassword.setOnClickListener(v ->
                    recovery.launch(new Intent(this, ForgotPasswordActivity.class)));

            viewModel.getMessage().observe(this, event -> {
                UserViewModel.UiMessage m = event.getContentIfNotHandled();
                if (m != null) banner.show(m.text, m.type);
            });

            viewModel.getActionResult().observe(this, event -> {
                Boolean success = event.getContentIfNotHandled();
                if (success != null && success) {
                    // Đăng nhập thành công -> chuyển sang MainActivity
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }
            });
        }

        @Override
        protected void onDestroy() {
            super.onDestroy();
            if (banner != null) banner.release();
        }
    }

    // ===================== RegisterActivity =====================
    public static class RegisterActivity extends AppCompatActivity {

        private UserViewModel viewModel;
        private ToastBanner banner;
        private EditText etName, etEmail, etPhone, etPassword, etConfirmPassword;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_register);
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });

            etName = findViewById(R.id.etName);
            etEmail = findViewById(R.id.etEmail);
            etPhone = findViewById(R.id.etPhone);
            etPassword = findViewById(R.id.etPassword);
            etConfirmPassword = findViewById(R.id.etConfirmPassword);
            MaterialButton btnRegister = findViewById(R.id.btnRegister);
            TextView tvBackToLogin = findViewById(R.id.tvBackToLogin);
            banner = new ToastBanner(findViewById(R.id.tvToast));

            viewModel = new ViewModelProvider(this).get(UserViewModel.class);

            btnRegister.setOnClickListener(v -> {
                String name = etName.getText().toString();
                String email = etEmail.getText().toString();
                String phone = etPhone.getText().toString();
                String password = etPassword.getText().toString();
                String confirmPassword = etConfirmPassword.getText().toString();
                viewModel.register(name, email, phone, password, confirmPassword);
            });

            tvBackToLogin.setOnClickListener(v -> finish());

            viewModel.getMessage().observe(this, event -> {
                UserViewModel.UiMessage m = event.getContentIfNotHandled();
                if (m != null) banner.show(m.text, m.type);
            });

            viewModel.getActionResult().observe(this, event -> {
                Boolean success = event.getContentIfNotHandled();
                if (success != null && success) {
                    // Đăng ký thành công -> quay về màn hình đăng nhập
                    finish();
                }
            });
        }

        @Override
        protected void onDestroy() {
            super.onDestroy();
            if (banner != null) banner.release();
        }
    }

    // ===================== ForgotPasswordActivity =====================
    public static class ForgotPasswordActivity extends AppCompatActivity {

        private ToastBanner banner;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_forgot_password);
            View root = findViewById(R.id.recoveryRoot);
            View content = findViewById(R.id.recoveryContent);
            WindowCompat.getInsetsController(getWindow(), root).setAppearanceLightStatusBars(false);
            ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.ime() | WindowInsetsCompat.Type.displayCutout());
                v.setPadding(0, bars.top, 0, 0);
                content.setPadding(bars.left, 0, bars.right, bars.bottom);
                return insets;
            });

            UserViewModel viewModel = new ViewModelProvider(this).get(UserViewModel.class);
            TextView instruction = findViewById(R.id.tvStep);
            View emailStep = findViewById(R.id.layoutStep1);
            View otpStep = findViewById(R.id.layoutStep2);
            View passwordStep = findViewById(R.id.layoutStep3);
            EditText email = findViewById(R.id.etEmail);
            EditText otp = findViewById(R.id.etOtp);
            EditText password = findViewById(R.id.etNewPassword);
            EditText confirm = findViewById(R.id.etConfirmPassword);
            banner = new ToastBanner(findViewById(R.id.tvToast));

            bindSubmit(email, R.id.btnSendOtp, () -> viewModel.requestOtp(email.getText().toString()));
            bindSubmit(otp, R.id.btnVerifyOtp, () -> viewModel.verifyOtp(otp.getText().toString()));
            bindSubmit(confirm, R.id.btnResetPassword, () ->
                    viewModel.resetPassword(password.getText().toString(), confirm.getText().toString()));
            findViewById(R.id.tvBackToLogin).setOnClickListener(v -> finish());

            viewModel.getRecoveryStep().observe(this, step -> {
                emailStep.setVisibility(step == RecoveryStep.EMAIL ? View.VISIBLE : View.GONE);
                otpStep.setVisibility(step == RecoveryStep.OTP ? View.VISIBLE : View.GONE);
                passwordStep.setVisibility(step == RecoveryStep.PASSWORD ? View.VISIBLE : View.GONE);
                if (step == RecoveryStep.OTP) {
                    instruction.setText(R.string.recovery_otp);
                    banner.showPersistent(getString(R.string.recovery_otp_banner, viewModel.getExpectedOtp()),
                            ToastBanner.OK);
                } else if (step == RecoveryStep.PASSWORD) {
                    banner.hide();
                    instruction.setText(R.string.recovery_password);
                }
            });

            viewModel.getMessage().observe(this, event -> {
                UserViewModel.UiMessage message = event.getContentIfNotHandled();
                if (message == null) return;
                if (viewModel.getRecoveryStep().getValue() == RecoveryStep.OTP) {
                    otp.requestFocus();
                    otp.setError(message.text);
                } else {
                    banner.show(message.text, message.type);
                }
            });
            viewModel.getActionResult().observe(this, event -> {
                if (Boolean.TRUE.equals(event.getContentIfNotHandled())) {
                    setResult(Activity.RESULT_OK);
                    finish();
                }
            });
        }

        private void bindSubmit(EditText field, int buttonId, Runnable submit) {
            findViewById(buttonId).setOnClickListener(v -> {
                WindowCompat.getInsetsController(getWindow(), v).hide(WindowInsetsCompat.Type.ime());
                submit.run();
            });
            field.setOnEditorActionListener((v, actionId, event) ->
                    actionId == EditorInfo.IME_ACTION_DONE && findViewById(buttonId).performClick());
        }

        @Override
        protected void onDestroy() {
            super.onDestroy();
            banner.release();
        }
    }

    // ===================== ChangePasswordActivity =====================
    public static class ChangePasswordActivity extends AppCompatActivity {

        private UserViewModel viewModel;
        private ToastBanner banner;
        private EditText etOldPassword, etNewPassword, etConfirmPassword;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_change_password);
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });

            ImageView btnBack = findViewById(R.id.btnBack);
            etOldPassword = findViewById(R.id.etOldPassword);
            etNewPassword = findViewById(R.id.etNewPassword);
            etConfirmPassword = findViewById(R.id.etConfirmPassword);
            MaterialButton btnChangePassword = findViewById(R.id.btnChangePassword);
            banner = new ToastBanner(findViewById(R.id.tvToast));

            viewModel = new ViewModelProvider(this).get(UserViewModel.class);

            btnBack.setOnClickListener(v -> finish());

            btnChangePassword.setOnClickListener(v -> {
                String oldPass = etOldPassword.getText().toString();
                String newPass = etNewPassword.getText().toString();
                String confirmPass = etConfirmPassword.getText().toString();
                viewModel.changePassword(oldPass, newPass, confirmPass);
            });

            viewModel.getMessage().observe(this, event -> {
                UserViewModel.UiMessage m = event.getContentIfNotHandled();
                if (m != null) banner.show(m.text, m.type);
            });

            viewModel.getActionResult().observe(this, event -> {
                Boolean success = event.getContentIfNotHandled();
                if (success != null && success) {
                    finish();
                }
            });
        }

        @Override
        protected void onDestroy() {
            super.onDestroy();
            if (banner != null) banner.release();
        }
    }
}