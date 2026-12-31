package com.fixora.app.utils;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.provider.OpenableColumns;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public final class ImageHelper {

    public static final int DEFAULT_MAX_DIMENSION = 1080;
    public static final int DEFAULT_JPEG_QUALITY = 80;
    public static final long DEFAULT_MAX_SIZE_BYTES = 5L * 1024L * 1024L;

    private ImageHelper() {
    }

    @Nullable
    public static Bitmap decodeSampledBitmap(
            @NonNull Context context,
            @NonNull Uri uri,
            int maxWidth,
            int maxHeight) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;

        try (InputStream stream = context.getContentResolver().openInputStream(uri)) {
            if (stream == null) {
                return null;
            }
            BitmapFactory.decodeStream(stream, null, bounds);
        } catch (IOException | SecurityException e) {
            return null;
        }

        BitmapFactory.Options decodeOptions = new BitmapFactory.Options();
        decodeOptions.inSampleSize = calculateInSampleSize(
                bounds.outWidth, bounds.outHeight, maxWidth, maxHeight);
        decodeOptions.inPreferredConfig = Bitmap.Config.ARGB_8888;

        try (InputStream stream = context.getContentResolver().openInputStream(uri)) {
            if (stream == null) {
                return null;
            }
            return BitmapFactory.decodeStream(stream, null, decodeOptions);
        } catch (IOException | SecurityException e) {
            return null;
        }
    }

    public static int calculateInSampleSize(
            int rawWidth,
            int rawHeight,
            int reqWidth,
            int reqHeight) {
        int inSampleSize = 1;
        if (rawHeight > reqHeight || rawWidth > reqWidth) {
            int halfHeight = rawHeight / 2;
            int halfWidth = rawWidth / 2;
            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    @NonNull
    public static byte[] compressToJpegBytes(@NonNull Bitmap bitmap, int quality) {
        int clampedQuality = Math.max(10, Math.min(100, quality));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, clampedQuality, output);
        return output.toByteArray();
    }

    @Nullable
    public static File saveBitmapToCache(
            @NonNull Context context,
            @NonNull Bitmap bitmap,
            @NonNull String fileName,
            int quality) {
        String safeName = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (!safeName.endsWith(".jpg") && !safeName.endsWith(".jpeg")) {
            safeName = safeName + ".jpg";
        }
        File target = new File(context.getCacheDir(), safeName);
        byte[] bytes = compressToJpegBytes(bitmap, quality);
        try (FileOutputStream fos = new FileOutputStream(target)) {
            fos.write(bytes);
            fos.flush();
            return target;
        } catch (IOException e) {
            return null;
        }
    }

    public static boolean isImageSizeAllowed(
            @NonNull Context context,
            @NonNull Uri uri,
            long maxBytes) {
        try (Cursor cursor = context.getContentResolver()
                .query(uri, new String[]{OpenableColumns.SIZE}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.SIZE);
                if (idx >= 0 && !cursor.isNull(idx)) {
                    long size = cursor.getLong(idx);
                    return size > 0 && size <= maxBytes;
                }
            }
        } catch (SecurityException ignored) {
            return false;
        }
        return true;
    }

    @NonNull
    public static String getFileName(@NonNull Context context, @NonNull Uri uri) {
        try (Cursor cursor = context.getContentResolver()
                .query(uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0 && !cursor.isNull(idx)) {
                    return cursor.getString(idx);
                }
            }
        } catch (SecurityException ignored) {
            return "image.jpg";
        }
        return "image.jpg";
    }
}
