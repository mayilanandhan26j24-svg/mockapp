package com.fixora.app.data.contracts;

import android.net.Uri;

import androidx.annotation.NonNull;

public interface StorageService {
    void uploadComplaintImage(
            @NonNull String userId,
            @NonNull String complaintId,
            @NonNull Uri imageUri,
            @NonNull DataCallback<String> callback);

    void uploadProfileImage(
            @NonNull String userId,
            @NonNull Uri imageUri,
            @NonNull DataCallback<String> callback);

    void deleteFile(@NonNull String remoteOrLocalPath, @NonNull DataCallback<Boolean> callback);
}
