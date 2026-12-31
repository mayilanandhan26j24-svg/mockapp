package com.fixora.app.models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class SavedMaterial implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String userId;
    private String materialId;
    private String materialTitle;
    private String materialSummary;
    private String categoryName;
    private String materialType;
    private String thumbnailUrl;
    private String personalNote;
    private long savedAt;

    public SavedMaterial() {
        this.id = "";
        this.userId = "";
        this.materialId = "";
        this.materialTitle = "";
        this.materialSummary = "";
        this.categoryName = "";
        this.materialType = LearningMaterial.TYPE_GUIDE;
        this.thumbnailUrl = "";
        this.personalNote = "";
        this.savedAt = System.currentTimeMillis();
    }

    public SavedMaterial(
            @NonNull String id,
            @NonNull String userId,
            @NonNull LearningMaterial material,
            @Nullable String personalNote) {
        this();
        this.id = id;
        this.userId = userId;
        this.materialId = material.getId();
        this.materialTitle = material.getTitle();
        this.materialSummary = material.getSummary();
        this.categoryName = material.getCategoryName();
        this.materialType = material.getMaterialType();
        this.thumbnailUrl = material.getThumbnailUrl();
        setPersonalNote(personalNote);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id != null ? id : "";
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId != null ? userId : "";
    }

    public String getMaterialId() {
        return materialId;
    }

    public void setMaterialId(String materialId) {
        this.materialId = materialId != null ? materialId : "";
    }

    public String getMaterialTitle() {
        return materialTitle;
    }

    public void setMaterialTitle(String materialTitle) {
        this.materialTitle = materialTitle != null ? materialTitle : "";
    }

    public String getMaterialSummary() {
        return materialSummary;
    }

    public void setMaterialSummary(String materialSummary) {
        this.materialSummary = materialSummary != null ? materialSummary : "";
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName != null ? categoryName : "";
    }

    public String getMaterialType() {
        return materialType;
    }

    public void setMaterialType(String materialType) {
        this.materialType = materialType != null && !materialType.isEmpty()
                ? materialType
                : LearningMaterial.TYPE_GUIDE;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl != null ? thumbnailUrl : "";
    }

    public String getPersonalNote() {
        return personalNote;
    }

    public void setPersonalNote(String personalNote) {
        this.personalNote = personalNote != null ? personalNote : "";
    }

    public long getSavedAt() {
        return savedAt;
    }

    public void setSavedAt(long savedAt) {
        this.savedAt = savedAt;
    }

    public boolean hasNote() {
        return personalNote != null && !personalNote.trim().isEmpty();
    }

    @NonNull
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("userId", userId);
        map.put("materialId", materialId);
        map.put("materialTitle", materialTitle);
        map.put("materialSummary", materialSummary);
        map.put("categoryName", categoryName);
        map.put("materialType", materialType);
        map.put("thumbnailUrl", thumbnailUrl);
        map.put("personalNote", personalNote);
        map.put("savedAt", savedAt);
        return map;
    }

    @NonNull
    public static SavedMaterial fromMap(@NonNull Map<String, Object> map) {
        SavedMaterial s = new SavedMaterial();
        s.setId(ModelMapUtils.getString(map, "id", ""));
        s.setUserId(ModelMapUtils.getString(map, "userId", ""));
        s.setMaterialId(ModelMapUtils.getString(map, "materialId", ""));
        s.setMaterialTitle(ModelMapUtils.getString(map, "materialTitle", ""));
        s.setMaterialSummary(ModelMapUtils.getString(map, "materialSummary", ""));
        s.setCategoryName(ModelMapUtils.getString(map, "categoryName", ""));
        s.setMaterialType(ModelMapUtils.getString(map, "materialType", LearningMaterial.TYPE_GUIDE));
        s.setThumbnailUrl(ModelMapUtils.getString(map, "thumbnailUrl", ""));
        s.setPersonalNote(ModelMapUtils.getString(map, "personalNote", ""));
        s.setSavedAt(ModelMapUtils.getLong(map, "savedAt", s.savedAt));
        return s;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof SavedMaterial)) return false;
        SavedMaterial that = (SavedMaterial) o;
        return Objects.equals(userId, that.userId) && Objects.equals(materialId, that.materialId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, materialId);
    }

    @NonNull
    @Override
    public String toString() {
        return "SavedMaterial{id='" + id + "', userId='" + userId + "', materialId='"
                + materialId + "', materialTitle='" + materialTitle + "'}";
    }
}
