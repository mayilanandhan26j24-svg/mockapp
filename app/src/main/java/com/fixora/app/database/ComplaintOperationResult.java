package com.fixora.app.database;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public final class ComplaintOperationResult<T> {

    private final boolean success;
    @Nullable
    private final T data;
    @Nullable
    private final String errorMessage;

    private ComplaintOperationResult(boolean success, @Nullable T data, @Nullable String errorMessage) {
        this.success = success;
        this.data = data;
        this.errorMessage = errorMessage;
    }

    @NonNull
    public static <T> ComplaintOperationResult<T> success(@NonNull T data) {
        return new ComplaintOperationResult<>(true, data, null);
    }

    @NonNull
    public static <T> ComplaintOperationResult<T> failure(@NonNull String errorMessage) {
        return new ComplaintOperationResult<>(false, null, errorMessage);
    }

    public boolean isSuccess() {
        return success;
    }

    @Nullable
    public T getData() {
        return data;
    }

    @Nullable
    public String getErrorMessage() {
        return errorMessage;
    }
}
