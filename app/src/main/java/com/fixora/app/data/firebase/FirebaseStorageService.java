package com.fixora.app.data.firebase;

import android.net.Uri;

import androidx.annotation.NonNull;

import com.fixora.app.data.contracts.DataCallback;
import com.fixora.app.data.contracts.StorageService;

/**
 * Firebase Storage adapter placeholder for complaint & profile images.
 * Target paths: complaints/{uid}/{complaintId}.jpg and profiles/{uid}.jpg.
 */
public class FirebaseStorageService implements StorageService {

    public static final String PATH_COMPLAINTS = "complaints";
    public static final String PATH_PROFILES = "profiles";
    private static final String NOT_ENABLED = "Firebase Storage is not enabled. Running in SQLite Demo Mode.";

    @Override
    public void uploadComplaintImage(
            @NonNull String userId,
            @NonNull String complaintId,
            @NonNull Uri imageUri,
            @NonNull DataCallback<String> callback) {
        callback.onError(NOT_ENABLED);
    }

    @Override
    public void uploadProfileImage(
            @NonNull String userId,
            @NonNull Uri imageUri,
            @NonNull DataCallback<String> callback) {
        callback.onError(NOT_ENABLED);
    }

    @Override
    public void deleteFile(@NonNull String remoteOrLocalPath, @NonNull DataCallback<Boolean> callback) {
        callback.onError(NOT_ENABLED);
    }
}
