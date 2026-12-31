package com.fixora.app.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.data.contracts.DataCallback;
import com.fixora.app.data.contracts.MaterialDataService;
import com.fixora.app.database.FixoraDatabaseHelper;
import com.fixora.app.models.LearningMaterial;
import com.fixora.app.models.SavedMaterial;

import java.util.List;
import java.util.UUID;

public class LocalMaterialDataService implements MaterialDataService {

    private final FixoraDatabaseHelper dbHelper;

    public LocalMaterialDataService(@NonNull Context context) {
        this.dbHelper = FixoraDatabaseHelper.getInstance(context);
    }

    @Override
    public void getAllMaterials(@NonNull DataCallback<List<LearningMaterial>> callback) {
        callback.onSuccess(dbHelper.getAllLearningMaterials());
    }

    @Override
    public void searchMaterials(@NonNull String query, @NonNull DataCallback<List<LearningMaterial>> callback) {
        callback.onSuccess(dbHelper.searchLearningMaterials(query));
    }

    @Override
    public void getSavedMaterials(@NonNull String userId, @NonNull DataCallback<List<SavedMaterial>> callback) {
        callback.onSuccess(dbHelper.getSavedMaterialsByUser(userId));
    }

    @Override
    public void saveMaterial(
            @NonNull String userId,
            @NonNull LearningMaterial material,
            @Nullable String personalNote,
            @NonNull DataCallback<Boolean> callback) {
        String id = "sav_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        SavedMaterial saved = new SavedMaterial(id, userId, material, personalNote);
        boolean ok = dbHelper.saveMaterial(saved);
        if (ok) {
            callback.onSuccess(true);
        } else {
            callback.onError("Could not save material.");
        }
    }

    @Override
    public void removeSavedMaterial(
            @NonNull String userId,
            @NonNull String materialId,
            @NonNull DataCallback<Boolean> callback) {
        boolean ok = dbHelper.removeSavedMaterial(userId, materialId);
        if (ok) {
            callback.onSuccess(true);
        } else {
            callback.onError("Could not remove saved material.");
        }
    }
}
