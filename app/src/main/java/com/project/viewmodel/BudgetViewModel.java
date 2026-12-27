package com.project.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.project.data.model.Budget;
import com.project.data.model.BudgetItem;
import com.project.data.model.Category;
import com.project.data.model.CategoryItem;
import com.project.data.repository.BudgetRepository;
import com.project.data.repository.CategoryRepository;
import com.project.utils.Callback;
import com.project.utils.Event;
import com.project.utils.SessionManager;
import com.project.utils.ToastBanner;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class BudgetViewModel extends AndroidViewModel {

    public static class UiMessage {
        public final String text;
        public final int type;

        public UiMessage(String text, int type) {
            this.text = text;
            this.type = type;
        }
    }

    private final BudgetRepository repository;
    private final CategoryRepository categoryRepository;
    private final SessionManager session;

    // null = chưa tải xong
    private List<Category> expenseCategories;

    private final MutableLiveData<List<BudgetItem>> items = new MutableLiveData<>();
    private final MutableLiveData<Event<UiMessage>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> saveResult = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> formError = new MutableLiveData<>();

    public BudgetViewModel(@NonNull Application application) {
        super(application);
        repository = new BudgetRepository(application);
        categoryRepository = new CategoryRepository(application);
        session = new SessionManager(application);
    }

    public LiveData<List<BudgetItem>> getItems() {
        return items;
    }

    public LiveData<Event<UiMessage>> getMessage() {
        return message;
    }

    public LiveData<Event<Boolean>> getSaveResult() {
        return saveResult;
    }

    // Lỗi khi lưu (VD: trùng ngân sách trong tháng) - hiển thị ngay trong form
    public LiveData<Event<String>> getFormError() {
        return formError;
    }

    public boolean isLoaded() {
        return items.getValue() != null && expenseCategories != null;
    }

    // Các danh mục loại Chi để chọn trong form
    public List<Category> getExpenseCategories() {
        return expenseCategories != null ? expenseCategories : new ArrayList<>();
    }

    @Nullable
    public BudgetItem findById(long id) {
        List<BudgetItem> list = items.getValue();
        if (list == null) return null;
        for (BudgetItem i : list) {
            if (i.budget.id == id) return i;
        }
        return null;
    }

    // Tải danh sách ngân sách và danh mục chi
    public void load() {
        loadBudgets();
        categoryRepository.load(session.getUserId(), new Callback<List<CategoryItem>>() {
            @Override
            public void onSuccess(List<CategoryItem> result) {
                List<Category> list = new ArrayList<>();
                for (CategoryItem i : result) {
                    if (!i.income) list.add(i.category);
                }
                expenseCategories = list;
            }

            @Override
            public void onError(String error) {
                postMessage(error != null ? error : "Không thể tải danh mục", ToastBanner.ERR);
            }
        });
    }

    private void loadBudgets() {
        repository.load(session.getUserId(), new Callback<List<BudgetItem>>() {
            @Override
            public void onSuccess(List<BudgetItem> result) {
                items.setValue(result);
            }

            @Override
            public void onError(String error) {
                postMessage(error != null ? error : "Không thể tải ngân sách", ToastBanner.ERR);
            }
        });
    }

    // Thêm ngân sách
    public void add(Category category, int month, int year, BigDecimal limit) {
        Budget b = new Budget(session.getUserId(), category.id, category.name, limit, month, year);
        repository.add(b, saveCallback("Thêm thành công"));
    }

    // Sửa hạn mức
    public void updateLimit(long budgetId, BigDecimal limit) {
        repository.updateLimit(session.getUserId(), budgetId, limit,
                saveCallback("Cập nhật thành công"));
    }

    private Callback<Void> saveCallback(String successText) {
        return new Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                postMessage(successText, ToastBanner.OK);
                saveResult.setValue(new Event<>(true));
                loadBudgets();
            }

            @Override
            public void onError(String error) {
                saveResult.setValue(new Event<>(false));
                formError.setValue(new Event<>(error != null ? error : "Không thể lưu ngân sách"));
            }
        };
    }

    // Xóa ngân sách
    public void delete(long budgetId) {
        repository.delete(session.getUserId(), budgetId, new Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                postMessage("Đã xóa ngân sách", ToastBanner.OK);
                loadBudgets();
            }

            @Override
            public void onError(String error) {
                postMessage(error != null ? error : "Không thể xóa ngân sách", ToastBanner.ERR);
            }
        });
    }

    private void postMessage(String text, int type) {
        message.setValue(new Event<>(new UiMessage(text, type)));
    }
}
