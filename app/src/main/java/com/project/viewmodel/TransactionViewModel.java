package com.project.viewmodel;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.project.data.model.Transaction;
import com.project.data.model.TransactionOverview;
import com.project.data.repository.TransactionRepository;
import com.project.utils.Callback;
import com.project.utils.Event;
import com.project.utils.SessionManager;
import com.project.utils.ToastBanner;

import java.math.BigDecimal;
import java.util.Date;

public class TransactionViewModel extends AndroidViewModel {


    public static class UiMessage {
        public final String text;
        public final int type;

        public UiMessage(String text, int type) {
            this.text = text;
            this.type = type;
        }
    }

    private final TransactionRepository repository;
    private final SessionManager session;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final MutableLiveData<TransactionOverview> overview = new MutableLiveData<>();
    private final MutableLiveData<Event<UiMessage>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> saveResult = new MutableLiveData<>();

    public TransactionViewModel(@NonNull Application application) {
        super(application);
        repository = new TransactionRepository(application);
        session = new SessionManager(application);
    }

    public LiveData<TransactionOverview> getOverview() {
        return overview;
    }

    public LiveData<Event<UiMessage>> getMessage() {
        return message;
    }


    public LiveData<Event<Boolean>> getSaveResult() {
        return saveResult;
    }

    // Tải danh sách + tổng quan
    public void load() {
        repository.loadOverview(session.getUserId(), new Callback<TransactionOverview>() {
            @Override
            public void onSuccess(TransactionOverview result) {
                overview.setValue(result);
            }

            @Override
            public void onError(String error) {
                postMessage(error != null ? error : "Không thể tải giao dịch", ToastBanner.ERR);
            }
        });
    }

    // Thêm (id = 0) hoặc sửa (id > 0) giao dịch
    public void save(long id, String type, BigDecimal amount, long categoryId,
                     long paymentSourceId, Date date, String note) {
        Transaction t = new Transaction(paymentSourceId, categoryId, amount, date, note, type);
        final boolean isNew = id == 0;

        Callback<TransactionRepository.SaveResult> callback =
                new Callback<TransactionRepository.SaveResult>() {
                    @Override
                    public void onSuccess(TransactionRepository.SaveResult result) {
                        postMessage(isNew ? "Thêm thành công" : "Cập nhật thành công", ToastBanner.OK);
                        saveResult.setValue(new Event<>(true));
                        load();

                        // Khoản chi làm vượt ngân sách -> cảnh báo màu cam (sau 0,4 giây)
                        if (result != null && result.overBudget) {
                            final String warn = "Cảnh báo: Chi tiêu \"" + result.categoryName
                                    + "\" đã vượt ngân sách tháng "
                                    + result.month + "/" + result.year + "!";
                            mainHandler.postDelayed(() -> postMessage(warn, ToastBanner.WARN), 400);
                        }
                    }

                    @Override
                    public void onError(String error) {
                        saveResult.setValue(new Event<>(false));
                        postMessage(error != null ? error : "Không thể lưu giao dịch", ToastBanner.ERR);
                    }
                };

        if (isNew) {
            repository.add(session.getUserId(), t, callback);
        } else {
            t.id = id;
            repository.update(session.getUserId(), t, callback);
        }
    }

    // Xóa giao dịch
    public void delete(long id) {
        repository.delete(id, new Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                postMessage("Đã xóa giao dịch", ToastBanner.OK);
                load();
            }

            @Override
            public void onError(String error) {
                postMessage(error != null ? error : "Không thể xóa giao dịch", ToastBanner.ERR);
            }
        });
    }

    private void postMessage(String text, int type) {
        message.setValue(new Event<>(new UiMessage(text, type)));
    }
}
