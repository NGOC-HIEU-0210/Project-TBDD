package com.project.data.repository;

import android.content.Context;
import android.os.Looper;
import android.util.Log;

import com.project.data.AppDatabase;
import com.project.utils.Callback;

import java.util.concurrent.Callable;
import android.os.Handler;

public abstract class BaseRepository {
    private static final String TAG = "Repository";
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    protected final AppDatabase db;

    protected BaseRepository(Context context) {
        this.db = AppDatabase.getInstance(context);
    }


    protected interface Work {
        void run() throws Exception;
    }

    protected <T> void run(Callable<T> work, Callback<T> callback) {
        AppDatabase.databaseExecutor.execute(() -> {
            try {
                T result = work.call();
                MAIN.post(() -> {
                    if (callback != null) callback.onSuccess(result);
                });
            } catch (Exception e) {
                postError(callback, e.getMessage());
            }
        });
    }

    protected void runVoid(Work work, Callback<Void> callback) {
        run(() -> {
            work.run();
            return null;
        }, callback);
    }

    private <T> void postError(Callback<T> callback, String message) {
        MAIN.post(() -> {
            if (callback != null) callback.onError(message);
        });
    }
}
