package com.fixora.app.models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Category implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String description;
    private String iconName;
    private int displayOrder;
    private boolean active;
    private int complaintCount;
    private long createdAt;

    public Category() {
        this.id = "";
        this.name = "";
        this.description = "";
        this.iconName = "ic_wrench";
        this.displayOrder = 0;
        this.active = true;
        this.complaintCount = 0;
        this.createdAt = System.currentTimeMillis();
    }

    public Category(
            @NonNull String id,
            @NonNull String name,
            @NonNull String description,
            @NonNull String iconName,
            int displayOrder) {
        this();
        this.id = id;
        this.name = name;
        this.description = description;
        this.iconName = iconName;
        this.displayOrder = displayOrder;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id != null ? id : "";
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name != null ? name : "";
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description : "";
    }

    public String getIconName() {
        return iconName;
    }

    public void setIconName(String iconName) {
        this.iconName = iconName != null && !iconName.isEmpty() ? iconName : "ic_wrench";
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = Math.max(0, displayOrder);
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getComplaintCount() {
        return complaintCount;
    }

    public void setComplaintCount(int complaintCount) {
        this.complaintCount = Math.max(0, complaintCount);
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public void incrementComplaintCount() {
        this.complaintCount++;
    }

    @NonNull
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("name", name);
        map.put("description", description);
        map.put("iconName", iconName);
        map.put("displayOrder", displayOrder);
        map.put("active", active);
        map.put("complaintCount", complaintCount);
        map.put("createdAt", createdAt);
        return map;
    }

    @NonNull
    public static Category fromMap(@NonNull Map<String, Object> map) {
        Category category = new Category();
        category.setId(ModelMapUtils.getString(map, "id", ""));
        category.setName(ModelMapUtils.getString(map, "name", ""));
        category.setDescription(ModelMapUtils.getString(map, "description", ""));
        category.setIconName(ModelMapUtils.getString(map, "iconName", "ic_wrench"));
        category.setDisplayOrder(ModelMapUtils.getInt(map, "displayOrder", 0));
        category.setActive(ModelMapUtils.getBoolean(map, "active", true));
        category.setComplaintCount(ModelMapUtils.getInt(map, "complaintCount", 0));
        category.setCreatedAt(ModelMapUtils.getLong(map, "createdAt", category.createdAt));
        return category;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof Category)) return false;
        Category category = (Category) o;
        return Objects.equals(id, category.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @NonNull
    @Override
    public String toString() {
        return "Category{id='" + id + "', name='" + name + "', active=" + active
                + ", complaintCount=" + complaintCount + "}";
    }
}
