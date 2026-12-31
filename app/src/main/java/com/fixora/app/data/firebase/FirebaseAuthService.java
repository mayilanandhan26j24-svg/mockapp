package com.fixora.app.data.firebase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.data.contracts.AuthService;
import com.fixora.app.data.contracts.DataCallback;
import com.fixora.app.models.User;

/**
 * Firebase Authentication adapter placeholder.
 * Replace stub bodies with FirebaseAuth calls once google-services.json and
 * firebase-auth dependencies are added (see firebase/SETUP_FIREBASE.md).
 */
public class FirebaseAuthService implements AuthService {

    private static final String NOT_ENABLED = "Firebase Auth is not enabled. Running in SQLite Demo Mode.";

    @Override
    public void signIn(@NonNull String email, @NonNull String password, @NonNull DataCallback<User> callback) {
        callback.onError(NOT_ENABLED);
    }

    @Override
    public void signUp(
            @NonNull String fullName,
            @NonNull String email,
            @NonNull String phone,
            @NonNull String apartmentName,
            @NonNull String flatNumber,
            @NonNull String password,
            @NonNull DataCallback<User> callback) {
        callback.onError(NOT_ENABLED);
    }

    @Override
    public void sendPasswordReset(@NonNull String email, @NonNull DataCallback<Boolean> callback) {
        callback.onError(NOT_ENABLED);
    }

    @Override
    public void signOut() {
        // Call FirebaseAuth.getInstance().signOut() once enabled.
    }

    @Nullable
    @Override
    public User getCurrentUser() {
        return null;
    }

    @Override
    public boolean isSignedIn() {
        return false;
    }
}
