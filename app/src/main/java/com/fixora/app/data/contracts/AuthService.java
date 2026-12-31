package com.fixora.app.data.contracts;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.models.User;

public interface AuthService {
    void signIn(@NonNull String email, @NonNull String password, @NonNull DataCallback<User> callback);

    void signUp(
            @NonNull String fullName,
            @NonNull String email,
            @NonNull String phone,
            @NonNull String apartmentName,
            @NonNull String flatNumber,
            @NonNull String password,
            @NonNull DataCallback<User> callback);

    void sendPasswordReset(@NonNull String email, @NonNull DataCallback<Boolean> callback);

    void signOut();

    @Nullable
    User getCurrentUser();

    boolean isSignedIn();
}
