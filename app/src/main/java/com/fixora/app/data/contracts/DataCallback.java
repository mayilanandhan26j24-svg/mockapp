package com.fixora.app.data.contracts;

import androidx.annotation.NonNull;

public interface DataCallback<T> {
    void onSuccess(@NonNull T result);

    void onError(@NonNull String message);
}
