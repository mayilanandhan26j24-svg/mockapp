package com.fixora.app.data.local;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;

import androidx.annotation.NonNull;

import com.fixora.app.data.contracts.DataCallback;
import com.fixora.app.data.contracts.StorageService;
import com.fixora.app.utils.ImageHelper;

import java.io.File;

public class LocalStorageService implements StorageService {

    private final Context appContext;

    public LocalStorageService(@NonNull Context context) {
        this.appContext = context.getApplicationContext();
    }

    @Override
    public void uploadComplaintImage(
            @NonNull String userId,
            @NonNull String complaintId,
            @NonNull Uri imageUri,
            @NonNull DataCallback<String> callback) {
        saveLocally("complaint_" + userId + "_" + complaintId + ".jpg", imageUri, callback);
    }

    @Override
    public void uploadProfileImage(
            @NonNull String userId,
            @NonNull Uri imageUri,
            @NonNull DataCallback<String> callback) {
        saveLocally("profile_" + userId + ".jpg", imageUri, callback);
    }

    @Override
    public void deleteFile(@NonNull String remoteOrLocalPath, @NonNull DataCallback<Boolean> callback) {
        File file = new File(remoteOrLocalPath);
        if (!file.exists() || file.delete()) {
            callback.onSuccess(true);
        } else {
            callback.onError("Could not remove local image.");
        }
    }

    private void saveLocally(String fileName, Uri uri, DataCallback<String> callback) {
        if (!ImageHelper.isImageSizeAllowed(appContext, uri, ImageHelper.DEFAULT_MAX_SIZE_BYTES)) {
            callback.onError("Image is too large. Please choose a photo under 5 MB.");
            return;
        }
        Bitmap bitmap = ImageHelper.decodeSampledBitmap(
                appContext, uri, ImageHelper.DEFAULT_MAX_DIMENSION, ImageHelper.DEFAULT_MAX_DIMENSION);
        if (bitmap == null) {
            callback.onError("Could not read selected image.");
            return;
        }
        File saved = ImageHelper.saveBitmapToCache(
                appContext, bitmap, fileName, ImageHelper.DEFAULT_JPEG_QUALITY);
        bitmap.recycle();
        if (saved == null) {
            callback.onError("Could not save image locally.");
            return;
        }
        callback.onSuccess(saved.getAbsolutePath());
    }
}
