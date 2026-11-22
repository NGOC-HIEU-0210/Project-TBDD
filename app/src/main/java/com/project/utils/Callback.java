package com.project.utils;

public interface Callback<T> {
    void onSuccess(T result);

    void onError(String message);
}

