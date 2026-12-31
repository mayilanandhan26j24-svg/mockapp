package com.fixora.app.models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Complaint implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_IN_PROGRESS = "IN_PROGRESS";
    public static final String STATUS_RESOLVED = "RESOLVED";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    public static final String PRIORITY_LOW = "LOW";
    public static final String PRIORITY_MEDIUM = "MEDIUM";
    public static final String PRIORITY_HIGH = "HIGH";
    public static final String PRIORITY_URGENT = "URGENT";

    private String id;
    private String userId;
    private String userName;
    private String categoryId;
    private String categoryName;
    private String title;
    private String description;
    private String location;
    private String imageUrl;
    private String priority;
    private String status;
    private String assignedToId;
    private String assignedToName;
    private String resolutionNote;
    private long createdAt;
    private long updatedAt;
    private long resolvedAt;

    public Complaint() {
        this.id = "";
        this.userId = "";
        this.userName = "";
        this.categoryId = "";
        this.categoryName = "";
        this.title = "";
        this.description = "";
        this.location = "";
        this.imageUrl = "";
        this.priority = PRIORITY_MEDIUM;
        this.status = STATUS_PENDING;
        this.assignedToId = "";
        this.assignedToName = "";
        this.resolutionNote = "";
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
        this.resolvedAt = 0L;
    }

    public Complaint(
            @NonNull String id,
            @NonNull String userId,
            @NonNull String categoryId,
            @NonNull String categoryName,
            @NonNull String title,
            @NonNull String description,
            @NonNull String location,
            @NonNull String priority) {
        this();
        this.id = id;
        this.userId = userId;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.title = title;
        this.description = description;
        this.location = location;
        setPriority(priority);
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

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName != null ? userName : "";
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title != null ? title : "";
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description : "";
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location != null ? location : "";
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl != null ? imageUrl : "";
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority != null && !priority.isEmpty() ? priority : PRIORITY_MEDIUM;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status != null && !status.isEmpty() ? status : STATUS_PENDING;
    }

    public String getAssignedToId() {
        return assignedToId;
    }

    public void setAssignedToId(String assignedToId) {
        this.assignedToId = assignedToId != null ? assignedToId : "";
    }

    public String getAssignedToName() {
        return assignedToName;
    }

    public void setAssignedToName(String assignedToName) {
        this.assignedToName = assignedToName != null ? assignedToName : "";
    }

    public String getResolutionNote() {
        return resolutionNote;
    }

    public void setResolutionNote(String resolutionNote) {
        this.resolutionNote = resolutionNote != null ? resolutionNote : "";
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

    public long getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(long resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public boolean isOpen() {
        return STATUS_PENDING.equalsIgnoreCase(status)
                || STATUS_IN_PROGRESS.equalsIgnoreCase(status);
    }

    public boolean isResolved() {
        return STATUS_RESOLVED.equalsIgnoreCase(status);
    }

    public boolean canCancel() {
        return STATUS_PENDING.equalsIgnoreCase(status);
    }

    public void updateStatus(@NonNull String newStatus, @Nullable String note) {
        setStatus(newStatus);
        if (note != null) {
            setResolutionNote(note);
        }
        long now = System.currentTimeMillis();
        this.updatedAt = now;
        if (STATUS_RESOLVED.equalsIgnoreCase(newStatus)) {
            this.resolvedAt = now;
        }
    }

    @NonNull
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("userId", userId);
        map.put("userName", userName);
        map.put("categoryId", categoryId);
        map.put("categoryName", categoryName);
        map.put("title", title);
        map.put("description", description);
        map.put("location", location);
        map.put("imageUrl", imageUrl);
        map.put("priority", priority);
        map.put("status", status);
        map.put("assignedToId", assignedToId);
        map.put("assignedToName", assignedToName);
        map.put("resolutionNote", resolutionNote);
        map.put("createdAt", createdAt);
        map.put("updatedAt", updatedAt);
        map.put("resolvedAt", resolvedAt);
        return map;
    }

    @NonNull
    public static Complaint fromMap(@NonNull Map<String, Object> map) {
        Complaint c = new Complaint();
        c.setId(ModelMapUtils.getString(map, "id", ""));
        c.setUserId(ModelMapUtils.getString(map, "userId", ""));
        c.setUserName(ModelMapUtils.getString(map, "userName", ""));
        c.setCategoryId(ModelMapUtils.getString(map, "categoryId", ""));
        c.setCategoryName(ModelMapUtils.getString(map, "categoryName", ""));
        c.setTitle(ModelMapUtils.getString(map, "title", ""));
        c.setDescription(ModelMapUtils.getString(map, "description", ""));
        c.setLocation(ModelMapUtils.getString(map, "location", ""));
        c.setImageUrl(ModelMapUtils.getString(map, "imageUrl", ""));
        c.setPriority(ModelMapUtils.getString(map, "priority", PRIORITY_MEDIUM));
        c.setStatus(ModelMapUtils.getString(map, "status", STATUS_PENDING));
        c.setAssignedToId(ModelMapUtils.getString(map, "assignedToId", ""));
        c.setAssignedToName(ModelMapUtils.getString(map, "assignedToName", ""));
        c.setResolutionNote(ModelMapUtils.getString(map, "resolutionNote", ""));
        c.setCreatedAt(ModelMapUtils.getLong(map, "createdAt", c.createdAt));
        c.setUpdatedAt(ModelMapUtils.getLong(map, "updatedAt", c.updatedAt));
        c.setResolvedAt(ModelMapUtils.getLong(map, "resolvedAt", 0L));
        return c;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof Complaint)) return false;
        Complaint that = (Complaint) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @NonNull
    @Override
    public String toString() {
        return "Complaint{id='" + id + "', title='" + title + "', categoryName='" + categoryName
                + "', priority='" + priority + "', status='" + status + "'}";
    }
}
