package com.project.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.project.data.AppDatabase;
import com.project.data.dao.CategoryDao;
import com.project.data.dao.PaymentSourceDao;
import com.project.data.dao.UserDao;
import com.project.data.model.Category;
import com.project.data.model.PaymentSource;
import com.project.data.model.User;
import com.project.utils.Callback;
import com.project.utils.PasswordUtils;

import java.math.BigDecimal;
import java.util.List;

public class UserRepository extends BaseRepository {

    private final UserDao userDao;
    private final CategoryDao categoryDao;
    private final PaymentSourceDao paymentSourceDao;

    public UserRepository(Context context) {
        super(context);
        this.userDao = db.userDao();
        this.categoryDao = db.categoryDao();
        this.paymentSourceDao = db.paymentSourceDao();
    }

    public void login(String email, String rawPassword, Callback<User> callback) {
        run(() -> {
            User user = userDao.findByEmail(email.trim());
            if (user == null) {
                throw new IllegalStateException("Email không tồn tại trong hệ thống");
            }
            String hashedInput = PasswordUtils.hash(rawPassword);
            if (!user.password.equals(rawPassword) && !user.password.equals(hashedInput)) {
                throw new IllegalStateException("Mật khẩu không chính xác");
            }
            return user;
        }, callback);
    }

    public void register(String name, String email, String phone, String rawPassword, Callback<Long> callback) {
        run(() -> {
            User existing = userDao.findByEmail(email.trim());
            if (existing != null) {
                throw new IllegalStateException("Email đã được đăng ký bởi tài khoản khác");
            }
            if (rawPassword == null || rawPassword.length() < 6) {
                throw new IllegalStateException("Mật khẩu phải có ít nhất 6 ký tự");
            }
            String hashedPassword = PasswordUtils.hash(rawPassword);
            User newUser = new User(name, email.trim(), phone, hashedPassword);
            long userId = userDao.insert(newUser);
            if (userId > 0) {
                // Seed default category and payment source for new user
                try {
                    for (Category cat : AppDatabase.defaultCategoriesFor(userId)) {
                        categoryDao.insert(cat);
                    }
//                    PaymentSource ps = AppDatabase.defaultPaymentSourceFor(userId);
//                    paymentSourceDao.insert(ps);
//                    paymentSourceDao.insert(new PaymentSource(userId, "Ngân hàng (VCB)", BigDecimal.ZERO));
                } catch (Exception ignored) {}
            }
            return userId;
        }, callback);
    }

    public void findById(long userId, Callback<User> callback) {
        run(() -> userDao.findById(userId), callback);
    }

    public LiveData<List<PaymentSource>> observeSources(long userId) {
        return paymentSourceDao.observeByUser(userId);
    }

    public void addSource(PaymentSource source, Callback<Long> callback) {
        run(() -> paymentSourceDao.insert(source), callback);
    }

    public void changePassword(long userId, String oldPassword, String newPassword, Callback<Void> callback) {
        runVoid(() -> {
            User user = userDao.findById(userId);
            if (user == null) {
                throw new IllegalStateException("Không tìm thấy thông tin tài khoản");
            }
            String hashedOld = PasswordUtils.hash(oldPassword);
            if (!user.password.equals(oldPassword) && !user.password.equals(hashedOld)) {
                throw new IllegalStateException("Mật khẩu hiện tại không chính xác");
            }
            if (newPassword == null || newPassword.length() < 6) {
                throw new IllegalStateException("Mật khẩu mới phải có ít nhất 6 ký tự");
            }
            String hashedNew = PasswordUtils.hash(newPassword);
            userDao.updatePassword(userId, hashedNew);
        }, callback);
    }

    public void resetPassword(String email, String newPassword, Callback<Void> callback) {
        runVoid(() -> {
            User user = userDao.findByEmail(email.trim());
            if (user == null) {
                throw new IllegalStateException("Email không tồn tại trong hệ thống");
            }
            if (newPassword == null || newPassword.length() < 6) {
                throw new IllegalStateException("Mật khẩu mới phải có ít nhất 6 ký tự");
            }
            String hashedNew = PasswordUtils.hash(newPassword);
            userDao.updatePassword(user.userId, hashedNew);
        }, callback);
    }

    public void checkEmailExists(String email, Callback<Boolean> callback) {
        run(() -> userDao.findByEmail(email.trim()) != null, callback);
    }
}