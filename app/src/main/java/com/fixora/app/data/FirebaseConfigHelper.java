package com.fixora.app.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Detects whether valid Firebase configuration (google-services.json) is bundled.
 * When missing or still set to placeholders, Fixora automatically runs in SQLite demo mode.
 */
public final class FirebaseConfigHelper {

    public static final String MODE_FIREBASE = "Firebase Cloud";
    public static final String MODE_SQLITE_DEMO = "SQLite Demo Mode";

    private FirebaseConfigHelper() {
    }

    public static boolean isFirebaseConfigured(@NonNull Context context) {
        try {
            int resId = context.getResources().getIdentifier(
                    "google_app_id", "string", context.getPackageName());
            if (resId == 0) {
                return false;
            }
            String appId = context.getResources().getString(resId);
            return isValidGoogleAppId(appId) && isFirebaseSdkPresent();
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isDemoMode(@NonNull Context context) {
        return !isFirebaseConfigured(context);
    }

    @NonNull
    public static String getActiveBackendLabel(@NonNull Context context) {
        return isFirebaseConfigured(context) ? MODE_FIREBASE : MODE_SQLITE_DEMO;
    }

    public static boolean isValidGoogleAppId(@Nullable String appId) {
        if (appId == null) {
            return false;
        }
        String trimmed = appId.trim();
        if (trimmed.isEmpty() || trimmed.contains("YOUR_") || trimmed.contains("REPLACE_ME")) {
            return false;
        }
        return trimmed.startsWith("1:") && trimmed.contains(":android:");
    }

    private static boolean isFirebaseSdkPresent() {
        try {
            Class.forName("com.google.firebase.FirebaseApp");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
