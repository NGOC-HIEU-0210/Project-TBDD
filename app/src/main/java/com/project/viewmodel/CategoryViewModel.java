package com.project.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.project.data.model.Category;
import com.project.data.model.CategoryItem;
import com.project.data.repository.CategoryRepository;
import com.project.utils.Callback;
import com.project.utils.Event;
import com.project.utils.SessionManager;
import com.project.utils.ToastBanner;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CategoryViewModel extends AndroidViewModel {

    public static class UiMessage {
        public final String text;
        public final int type;

        public UiMessage(String text, int type) {
            this.text = text;
            this.type = type;
        }
    }

    public static class DeleteRequest {
        public final CategoryItem item;
        public final int transactionCount;

        public DeleteRequest(CategoryItem item, int transactionCount) {
            this.item = item;
            this.transactionCount = transactionCount;
        }
    }

    private final CategoryRepository repository;
    private final SessionManager session;

    private List<CategoryItem> all = new ArrayList<>();
    private String query = "";
    private boolean loaded = false;

    private final MutableLiveData<List<CategoryItem>> items = new MutableLiveData<>();
    private final MutableLiveData<Event<UiMessage>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> saveResult = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> formError = new MutableLiveData<>();
    private final MutableLiveData<Event<DeleteRequest>> deleteRequest = new MutableLiveData<>();

    public CategoryViewModel(@NonNull Application application) {
        super(application);
        repository = new CategoryRepository(application);
        session = new SessionManager(application);
    }

    public LiveData<List<CategoryItem>> getItems() {
        return items;
    }

    public LiveData<Event<UiMessage>> getMessage() {
        return message;
    }

    public LiveData<Event<Boolean>> getSaveResult() {
        return saveResult;
    }

    /** Lỗi khi lưu (VD: trùng tên) - hiển thị ngay trong form. */
    public LiveData<Event<String>> getFormError() {
        return formError;
    }

    /** Yêu cầu xác nhận xóa (kèm số giao dịch liên quan). */
    public LiveData<Event<DeleteRequest>> getDeleteRequest() {
        return deleteRequest;
    }

    public boolean isLoaded() {
        return loaded;
    }

    public boolean hasQuery() {
        return !query.trim().isEmpty();
    }

    @Nullable
    public CategoryItem findById(long id) {
        for (CategoryItem i : all) {
            if (i.category.id == id) return i;
        }
        return null;
    }

    // Tải danh sách
    public void load() {
        repository.load(session.getUserId(), new Callback<List<CategoryItem>>() {
            @Override
            public void onSuccess(List<CategoryItem> result) {
                all = result != null ? result : new ArrayList<>();
                loaded = true;
                publish();
            }

            @Override
            public void onError(String error) {
                postMessage(error != null ? error : "Không thể tải danh mục", ToastBanner.ERR);
            }
        });
    }

    // Tìm kiếm theo tên
    public void setQuery(String text) {
        query = text == null ? "" : text;
        publish();
    }

    // Thêm (editing == null) hoặc sửa danh mục
    public void save(@Nullable Category editing, String name, boolean income) {
        final boolean isNew = editing == null;
        repository.save(session.getUserId(), editing, name, income, new Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                postMessage(isNew ? "Thêm thành công" : "Cập nhật thành công", ToastBanner.OK);
                saveResult.setValue(new Event<>(true));
                load();
            }

            @Override
            public void onError(String error) {
                saveResult.setValue(new Event<>(false));
                formError.setValue(new Event<>(error != null ? error : "Không thể lưu danh mục"));
            }
        });
    }

    // Bước 1 của xóa: đếm giao dịch rồi để Fragment hỏi xác nhận
    public void requestDelete(CategoryItem item) {
        repository.countTransactions(item.category.id, new Callback<Integer>() {
            @Override
            public void onSuccess(Integer count) {
                deleteRequest.setValue(new Event<>(
                        new DeleteRequest(item, count == null ? 0 : count)));
            }

            @Override
            public void onError(String error) {
                postMessage(error != null ? error : "Không thể kiểm tra danh mục", ToastBanner.ERR);
            }
        });
    }

    // Bước 2: xác nhận xóa
    public void delete(Category category) {
        repository.delete(category, new Callback<Void>() {
            @Override
            public void onSuccess(Void result) {
                postMessage("Đã xóa danh mục", ToastBanner.OK);
                load();
            }

            @Override
            public void onError(String error) {
                postMessage(error != null ? error : "Không thể xóa danh mục", ToastBanner.ERR);
            }
        });
    }

    private void publish() {
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<CategoryItem> out = new ArrayList<>();
        for (CategoryItem i : all) {
            String name = i.category.name == null ? "" : i.category.name.toLowerCase(Locale.ROOT);
            if (q.isEmpty() || name.contains(q)) out.add(i);
        }
        items.setValue(out);
    }

    private void postMessage(String text, int type) {
        message.setValue(new Event<>(new UiMessage(text, type)));
    }
}