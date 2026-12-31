package com.fixora.app.data.contracts;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.models.LearningMaterial;
import com.fixora.app.models.SavedMaterial;

import java.util.List;

public interface MaterialDataService {
    void getAllMaterials(@NonNull DataCallback<List<LearningMaterial>> callback);

    void searchMaterials(@NonNull String query, @NonNull DataCallback<List<LearningMaterial>> callback);

    void getSavedMaterials(@NonNull String userId, @NonNull DataCallback<List<SavedMaterial>> callback);

    void saveMaterial(
            @NonNull String userId,
            @NonNull LearningMaterial material,
            @Nullable String personalNote,
            @NonNull DataCallback<Boolean> callback);

    void removeSavedMaterial(
            @NonNull String userId,
            @NonNull String materialId,
            @NonNull DataCallback<Boolean> callback);
}
