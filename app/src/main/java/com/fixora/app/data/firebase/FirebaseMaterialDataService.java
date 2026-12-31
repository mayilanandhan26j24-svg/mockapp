package com.fixora.app.data.firebase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.data.contracts.DataCallback;
import com.fixora.app.data.contracts.MaterialDataService;
import com.fixora.app.models.LearningMaterial;
import com.fixora.app.models.SavedMaterial;

import java.util.List;

/**
 * Cloud Firestore adapter placeholder for "learning_materials" and
 * "users/{uid}/saved_materials".
 */
public class FirebaseMaterialDataService implements MaterialDataService {

    public static final String COLLECTION_MATERIALS = "learning_materials";
    public static final String SUBCOLLECTION_SAVED = "saved_materials";
    private static final String NOT_ENABLED = "Firestore is not enabled. Running in SQLite Demo Mode.";

    @Override
    public void getAllMaterials(@NonNull DataCallback<List<LearningMaterial>> callback) {
        callback.onError(NOT_ENABLED);
    }

    @Override
    public void searchMaterials(@NonNull String query, @NonNull DataCallback<List<LearningMaterial>> callback) {
        callback.onError(NOT_ENABLED);
    }

    @Override
    public void getSavedMaterials(@NonNull String userId, @NonNull DataCallback<List<SavedMaterial>> callback) {
        callback.onError(NOT_ENABLED);
    }

    @Override
    public void saveMaterial(
            @NonNull String userId,
            @NonNull LearningMaterial material,
            @Nullable String personalNote,
            @NonNull DataCallback<Boolean> callback) {
        callback.onError(NOT_ENABLED);
    }

    @Override
    public void removeSavedMaterial(
            @NonNull String userId,
            @NonNull String materialId,
            @NonNull DataCallback<Boolean> callback) {
        callback.onError(NOT_ENABLED);
    }
}
