package com.project.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.project.data.model.StatsSummary;
import com.project.data.repository.StatsRepository;
import com.project.utils.Callback;
import com.project.utils.DateUtils;
import com.project.utils.Event;
import com.project.utils.SessionManager;

import java.util.Date;

public class StatsViewModel extends AndroidViewModel {

    private final StatsRepository repository;
    private final SessionManager session;

    // Mốc thời gian đang chọn (mặc định: tháng hiện tại)
    private boolean byYear = false;
    private int month;
    private int monthYear;    // năm của chế độ "Theo tháng"
    private int selectedYear; // năm của chế độ "Theo năm"

    // Số thứ tự lần tải, để bỏ qua kết quả cũ khi người dùng đổi mốc liên tục
    private int requestId = 0;

    private final MutableLiveData<StatsSummary> summary = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> error = new MutableLiveData<>();

    public StatsViewModel(@NonNull Application application) {
        super(application);
        repository = new StatsRepository(application);
        session = new SessionManager(application);

        Date today = new Date();
        month = DateUtils.getMonth(today);
        monthYear = DateUtils.getYear(today);
        selectedYear = monthYear;
    }

    public LiveData<StatsSummary> getSummary() {
        return summary;
    }

    public LiveData<Event<String>> getError() {
        return error;
    }

    public boolean isByYear() {
        return byYear;
    }

    public int getMonth() {
        return month;
    }

    public int getMonthYear() {
        return monthYear;
    }

    public int getSelectedYear() {
        return selectedYear;
    }

    // Đổi chế độ xem Theo tháng / Theo năm
    public void setByYear(boolean value) {
        if (byYear == value) return;
        byYear = value;
        load();
    }

    public void selectMonth(int month, int year) {
        this.month = month;
        this.monthYear = year;
        load();
    }

    public void selectYear(int year) {
        if (selectedYear == year) return;
        selectedYear = year;
        load();
    }

    // Truy vấn lại dữ liệu theo mốc thời gian đang chọn
    public void load() {
        final int id = ++requestId;
        Callback<StatsSummary> callback = new Callback<StatsSummary>() {
            @Override
            public void onSuccess(StatsSummary result) {
                if (id == requestId) summary.setValue(result);
            }

            @Override
            public void onError(String message) {
                if (id != requestId) return;
                error.setValue(new Event<>(message != null ? message : "Không thể tải thống kê"));
            }
        };
        if (byYear) {
            repository.loadYear(session.getUserId(), selectedYear, callback);
        } else {
            repository.loadMonth(session.getUserId(), month, monthYear, callback);
        }
    }
}
