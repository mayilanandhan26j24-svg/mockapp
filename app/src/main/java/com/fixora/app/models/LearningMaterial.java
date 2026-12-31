package com.fixora.app.models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class LearningMaterial implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String TYPE_ARTICLE = "ARTICLE";
    public static final String TYPE_VIDEO = "VIDEO";
    public static final String TYPE_GUIDE = "GUIDE";
    public static final String TYPE_CHECKLIST = "CHECKLIST";
    public static final String TYPE_FAQ = "FAQ";

    private String id;
    private String title;
    private String summary;
    private String content;
    private String categoryId;
    private String categoryName;
    private String materialType;
    private String thumbnailUrl;
    private String resourceUrl;
    private String authorName;
    private int readTimeMinutes;
    private boolean featured;
    private boolean published;
    private int viewCount;
    private long createdAt;
    private long updatedAt;

    public LearningMaterial() {
        this.id = "";
        this.title = "";
        this.summary = "";
        this.content = "";
        this.categoryId = "";
        this.categoryName = "";
        this.materialType = TYPE_GUIDE;
        this.thumbnailUrl = "";
        this.resourceUrl = "";
        this.authorName = "Fixora Team";
        this.readTimeMinutes = 3;
        this.featured = false;
        this.published = true;
        this.viewCount = 0;
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public LearningMaterial(
            @NonNull String id,
            @NonNull String title,
            @NonNull String summary,
            @NonNull String content,
            @NonNull String categoryId,
            @NonNull String categoryName,
            @NonNull String materialType,
            int readTimeMinutes) {
        this();
        this.id = id;
        this.title = title;
        this.summary = summary;
        this.content = content;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        setMaterialType(materialType);
        setReadTimeMinutes(readTimeMinutes);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id != null ? id : "";
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title != null ? title : "";
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary != null ? summary : "";
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content != null ? content : "";
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId != null ? categoryId : "";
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
        this.materialType = materialType != null && !materialType.isEmpty() ? materialType : TYPE_GUIDE;
    }

    public String getThumbnailUrl() {
        return thumbnailUrl;
    }

    public void setThumbnailUrl(String thumbnailUrl) {
        this.thumbnailUrl = thumbnailUrl != null ? thumbnailUrl : "";
    }

    public String getResourceUrl() {
        return resourceUrl;
    }

    public void setResourceUrl(String resourceUrl) {
        this.resourceUrl = resourceUrl != null ? resourceUrl : "";
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName != null ? authorName : "";
    }

    public int getReadTimeMinutes() {
        return readTimeMinutes;
    }

    public void setReadTimeMinutes(int readTimeMinutes) {
        this.readTimeMinutes = Math.max(1, readTimeMinutes);
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public int getViewCount() {
        return viewCount;
    }

    public void setViewCount(int viewCount) {
        this.viewCount = Math.max(0, viewCount);
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void incrementViewCount() {
        this.viewCount++;
    }

    @NonNull
    public String getFormattedReadTime() {
        return readTimeMinutes + " min read";
    }

    @NonNull
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("title", title);
        map.put("summary", summary);
        map.put("content", content);
        map.put("categoryId", categoryId);
        map.put("categoryName", categoryName);
        map.put("materialType", materialType);
        map.put("thumbnailUrl", thumbnailUrl);
        map.put("resourceUrl", resourceUrl);
        map.put("authorName", authorName);
        map.put("readTimeMinutes", readTimeMinutes);
        map.put("featured", featured);
        map.put("published", published);
        map.put("viewCount", viewCount);
        map.put("createdAt", createdAt);
        map.put("updatedAt", updatedAt);
        return map;
    }

    @NonNull
    public static LearningMaterial fromMap(@NonNull Map<String, Object> map) {
        LearningMaterial m = new LearningMaterial();
        m.setId(ModelMapUtils.getString(map, "id", ""));
        m.setTitle(ModelMapUtils.getString(map, "title", ""));
        m.setSummary(ModelMapUtils.getString(map, "summary", ""));
        m.setContent(ModelMapUtils.getString(map, "content", ""));
        m.setCategoryId(ModelMapUtils.getString(map, "categoryId", ""));
        m.setCategoryName(ModelMapUtils.getString(map, "categoryName", ""));
        m.setMaterialType(ModelMapUtils.getString(map, "materialType", TYPE_GUIDE));
        m.setThumbnailUrl(ModelMapUtils.getString(map, "thumbnailUrl", ""));
        m.setResourceUrl(ModelMapUtils.getString(map, "resourceUrl", ""));
        m.setAuthorName(ModelMapUtils.getString(map, "authorName", "Fixora Team"));
        m.setReadTimeMinutes(ModelMapUtils.getInt(map, "readTimeMinutes", 3));
        m.setFeatured(ModelMapUtils.getBoolean(map, "featured", false));
        m.setPublished(ModelMapUtils.getBoolean(map, "published", true));
        m.setViewCount(ModelMapUtils.getInt(map, "viewCount", 0));
        m.setCreatedAt(ModelMapUtils.getLong(map, "createdAt", m.createdAt));
        m.setUpdatedAt(ModelMapUtils.getLong(map, "updatedAt", m.updatedAt));
        return m;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof LearningMaterial)) return false;
        LearningMaterial that = (LearningMaterial) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @NonNull
    @Override
    public String toString() {
        return "LearningMaterial{id='" + id + "', title='" + title + "', materialType='"
                + materialType + "', categoryName='" + categoryName + "'}";
    }
}
