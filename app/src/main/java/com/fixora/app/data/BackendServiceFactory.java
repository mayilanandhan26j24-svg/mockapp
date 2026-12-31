package com.fixora.app.data;

import android.content.Context;

import androidx.annotation.NonNull;

import com.fixora.app.data.contracts.AuthService;
import com.fixora.app.data.contracts.ComplaintDataService;
import com.fixora.app.data.contracts.MaterialDataService;
import com.fixora.app.data.contracts.StorageService;
import com.fixora.app.data.firebase.FirebaseAuthService;
import com.fixora.app.data.firebase.FirebaseComplaintDataService;
import com.fixora.app.data.firebase.FirebaseMaterialDataService;
import com.fixora.app.data.firebase.FirebaseStorageService;
import com.fixora.app.data.local.LocalAuthService;
import com.fixora.app.data.local.LocalComplaintDataService;
import com.fixora.app.data.local.LocalMaterialDataService;
import com.fixora.app.data.local.LocalStorageService;

/**
 * Provides Firebase services when configured and automatically falls back to
 * local SQLite demo mode when google-services.json or Firebase SDKs are absent.
 */
public final class BackendServiceFactory {

    private BackendServiceFactory() {
    }

    @NonNull
    public static AuthService getAuthService(@NonNull Context context) {
        Context app = context.getApplicationContext();
        return FirebaseConfigHelper.isFirebaseConfigured(app)
                ? new FirebaseAuthService()
                : new LocalAuthService(app);
    }

    @NonNull
    public static ComplaintDataService getComplaintService(@NonNull Context context) {
        Context app = context.getApplicationContext();
        return FirebaseConfigHelper.isFirebaseConfigured(app)
                ? new FirebaseComplaintDataService()
                : new LocalComplaintDataService(app);
    }

    @NonNull
    public static MaterialDataService getMaterialService(@NonNull Context context) {
        Context app = context.getApplicationContext();
        return FirebaseConfigHelper.isFirebaseConfigured(app)
                ? new FirebaseMaterialDataService()
                : new LocalMaterialDataService(app);
    }

    @NonNull
    public static StorageService getStorageService(@NonNull Context context) {
        Context app = context.getApplicationContext();
        return FirebaseConfigHelper.isFirebaseConfigured(app)
                ? new FirebaseStorageService()
                : new LocalStorageService(app);
    }
}
