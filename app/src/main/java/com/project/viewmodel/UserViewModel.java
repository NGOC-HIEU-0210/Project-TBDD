package com.project.viewmodel;

import android.app.Application;
import android.util.Patterns;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.project.data.model.PaymentSource;
import com.project.data.model.User;
import com.project.data.repository.UserRepository;
import com.project.utils.Callback;
import com.project.utils.Event;
import com.project.utils.SessionManager;
import com.project.utils.ToastBanner;

import java.math.BigDecimal;
import java.util.List;

public class UserViewModel extends AndroidViewModel {

    public static class UiMessage {
        public final String text;
        public final int type;

        public UiMessage(String text, int type) {
            this.text = text;
            this.type = type;
        }
    }

    private final UserRepository repository;
    private final SessionManager session;

    private final MutableLiveData<Event<UiMessage>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> actionResult = new MutableLiveData<>();
    private final MutableLiveData<User> currentUser = new MutableLiveData<>();
    public enum RecoveryStep { EMAIL, OTP, PASSWORD }

    private final MutableLiveData<RecoveryStep> recoveryStep = new MutableLiveData<>(RecoveryStep.EMAIL);
    private String recoveryEmail;
    private String expectedOtp;
    private boolean busy;

    public UserViewModel(@NonNull Application application) {
        super(application);
        repository = new UserRepository(application);
        session = new SessionManager(application);
    }

    public LiveData<Event<UiMessage>> getMessage() { return message; }
    public LiveData<Event<Boolean>> getActionResult() { return actionResult; }
    public LiveData<User> getCurrentUser() { return currentUser; }
    public LiveData<RecoveryStep> getRecoveryStep() { return recoveryStep; }
    public String getExpectedOtp() { return expectedOtp; }

    // 1. Đăng ký tài khoản
    public void register(String name, String email, String phone, String password, String confirmPassword) {
        if (email == null || email.trim().isEmpty()) {
            postMessage("Vui lòng nhập email", ToastBanner.ERR);
            return;
        }
        if (password == null || password.length() < 6) {
            postMessage("Mật khẩu phải có ít nhất 6 ký tự", ToastBanner.ERR);
            return;
        }
        if (!password.equals(confirmPassword)) {
            postMessage("Mật khẩu xác nhận không khớp", ToastBanner.ERR);
            return;
        }

        repository.register(name, email, phone, password, new Callback<Long>() {
            @Override
            public void onSuccess(Long userId) {
                postMessage("Đăng ký tài khoản thành công", ToastBanner.OK);
                actionResult.setValue(new Event<>(true));
            }

            @Override
            public void onError(String error) {
                postMessage(error != null ? error : "Đăng ký thất bại", ToastBanner.ERR);
                actionResult.setValue(new Event<>(false));
            }
        });
    }

    // 2. Đăng nhập tài khoản
    public void login(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.isEmpty()) {
            postMessage("Vui lòng nhập đầy đủ email và mật khẩu", ToastBanner.ERR);
            return;
        }

        repository.login(email, password, new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                session.login(user.userId);
                postMessage("Đăng nhập thành công", ToastBanner.OK);
                actionResult.setValue(new Event<>(true));
            }

            @Override
            public void onError(String error) {
                postMessage(error != null ? error : "Đăng nhập thất bại", ToastBanner.ERR);
                actionResult.setValue(new Event<>(false));
            }
        });
    }

    // 3. Quên mật khẩu - Bước 1: Gửi/tạo OTP giả lập
    public void requestOtp(String email) {
        if (busy || recoveryStep.getValue() != RecoveryStep.EMAIL) return;
        if (email == null || email.trim().isEmpty()) {
            postMessage("Vui lòng nhập email đăng ký", ToastBanner.ERR);
            return;
        }
        String address = email.trim();
        if (!Patterns.EMAIL_ADDRESS.matcher(address).matches()) {
            postMessage("Email không đúng định dạng", ToastBanner.ERR);
            return;
        }
        busy = true;
        repository.checkEmailExists(address, new Callback<Boolean>() {
            @Override
            public void onSuccess(Boolean exists) {
                busy = false;
                if (Boolean.TRUE.equals(exists)) {
                    recoveryEmail = address;
                    expectedOtp = String.valueOf(100000 + (int) (Math.random() * 900000));
                    recoveryStep.setValue(RecoveryStep.OTP);
                } else {
                    postMessage("Email không tồn tại trong hệ thống", ToastBanner.ERR);
                }
            }

            @Override
            public void onError(String error) {
                busy = false;
                postMessage(error != null ? error : "Không thể kiểm tra email", ToastBanner.ERR);
            }
        });
    }

    public void verifyOtp(String inputOtp) {
        if (recoveryStep.getValue() != RecoveryStep.OTP) return;
        if (expectedOtp == null || !expectedOtp.equals(inputOtp)) {
            postMessage("Mã OTP không chính xác", ToastBanner.ERR);
            return;
        }
        expectedOtp = null;
        recoveryStep.setValue(RecoveryStep.PASSWORD);
    }

    public void resetPassword(String newPassword, String confirmPassword) {
        if (busy || recoveryStep.getValue() != RecoveryStep.PASSWORD) return;
        if (newPassword == null || newPassword.length() < 6) {
            postMessage("Mật khẩu mới phải có ít nhất 6 ký tự", ToastBanner.ERR);
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            postMessage("Xác nhận mật khẩu mới không khớp", ToastBanner.ERR);
            return;
        }

        busy = true;
        repository.resetPassword(recoveryEmail, newPassword, new Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                recoveryEmail = null;
                actionResult.setValue(new Event<>(true));
            }

            @Override
            public void onError(String error) {
                busy = false;
                postMessage(error != null ? error : "Đặt lại mật khẩu thất bại", ToastBanner.ERR);
                actionResult.setValue(new Event<>(false));
            }
        });
    }

    // 4. Đổi mật khẩu
    public void changePassword(String oldPassword, String newPassword, String confirmPassword) {
        if (busy) return;
        long userId = session.getUserId();
        if (userId == SessionManager.NO_USER) {
            postMessage("Vui lòng đăng nhập lại", ToastBanner.ERR);
            return;
        }
        if (oldPassword == null || oldPassword.isEmpty()) {
            postMessage("Vui lòng nhập mật khẩu hiện tại", ToastBanner.ERR);
            return;
        }
        if (newPassword == null || newPassword.length() < 6) {
            postMessage("Mật khẩu mới phải có ít nhất 6 ký tự", ToastBanner.ERR);
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            postMessage("Xác nhận mật khẩu mới không khớp", ToastBanner.ERR);
            return;
        }

        busy = true;
        repository.changePassword(userId, oldPassword, newPassword, new Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                postMessage("Đổi mật khẩu thành công", ToastBanner.OK);
                actionResult.setValue(new Event<>(true));
            }

            @Override
            public void onError(String error) {
                busy = false;
                postMessage(error != null ? error : "Đổi mật khẩu thất bại", ToastBanner.ERR);
                actionResult.setValue(new Event<>(false));
            }
        });
    }

    // 5. Tải thông tin tài khoản hiện tại
    public void loadAccount() {
        long userId = session.getUserId();
        if (userId == SessionManager.NO_USER) return;

        repository.findById(userId, new Callback<User>() {
            @Override
            public void onSuccess(User user) {
                if (user != null) {
                    currentUser.setValue(user);
                } else {
                    // Fallback to demo user if not found in db yet
                    User demo = new User("Nguyễn Minh Đức", "demo@haui.edu.vn", "0987654321", "");
                    demo.userId = userId;
                    currentUser.setValue(demo);
                }
            }

            @Override
            public void onError(String error) {
                postMessage(error != null ? error : "Không thể tải thông tin tài khoản", ToastBanner.ERR);
            }
        });
    }

    public LiveData<List<PaymentSource>> getSources() {
        return repository.observeSources(session.getUserId());
    }

    public void addSource(String name, String initialBalance) {
        if (busy) return;
        if (name.trim().isEmpty()) {
            postMessage("Vui lòng nhập tên ví / ngân hàng", ToastBanner.ERR);
            return;
        }
        long amount;
        try {
            amount = initialBalance.isEmpty() ? 0 : Long.parseLong(initialBalance);
            if (amount < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            postMessage("Số dư ban đầu không hợp lệ", ToastBanner.ERR);
            return;
        }
        PaymentSource source = new PaymentSource(session.getUserId(), name.trim(), BigDecimal.valueOf(amount));
        busy = true;
        repository.addSource(source, new Callback<Long>() {
            @Override
            public void onSuccess(Long id) {
                actionResult.setValue(new Event<>(true));
            }

            @Override
            public void onError(String error) {
                busy = false;
                postMessage("Không thể lưu nguồn tiền", ToastBanner.ERR);
            }
        });
    }

    // Đăng xuất
    public void logout() {
        session.logout();
        postMessage("Đã đăng xuất", ToastBanner.OK);
        actionResult.setValue(new Event<>(true));
    }

    private void postMessage(String text, int type) {
        message.setValue(new Event<>(new UiMessage(text, type)));
    }
}