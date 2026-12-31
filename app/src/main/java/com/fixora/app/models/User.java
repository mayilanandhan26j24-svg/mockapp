package com.fixora.app.models;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_TECHNICIAN = "TECHNICIAN";

    private String id;
    private String fullName;
    private String email;
    private String phone;
    private String address;
    private String apartmentName;
    private String flatNumber;
    private String role;
    private String profileImageUrl;
    private boolean active;
    private long createdAt;
    private long updatedAt;

    public User() {
        this.id = "";
        this.fullName = "";
        this.email = "";
        this.phone = "";
        this.address = "";
        this.apartmentName = "";
        this.flatNumber = "";
        this.role = ROLE_USER;
        this.profileImageUrl = "";
        this.active = true;
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public User(
            @NonNull String id,
            @NonNull String fullName,
            @NonNull String email,
            @NonNull String phone,
            @NonNull String address,
            @NonNull String role) {
        this();
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.role = role;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id != null ? id : "";
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName != null ? fullName : "";
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email : "";
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone != null ? phone : "";
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address != null ? address : "";
    }

    public String getApartmentName() {
        return apartmentName;
    }

    public void setApartmentName(String apartmentName) {
        this.apartmentName = apartmentName != null ? apartmentName : "";
    }

    public String getFlatNumber() {
        return flatNumber;
    }

    public void setFlatNumber(String flatNumber) {
        this.flatNumber = flatNumber != null ? flatNumber : "";
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role != null && !role.isEmpty() ? role : ROLE_USER;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl != null ? profileImageUrl : "";
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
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

    public boolean isAdmin() {
        return ROLE_ADMIN.equalsIgnoreCase(role);
    }

    public boolean isTechnician() {
        return ROLE_TECHNICIAN.equalsIgnoreCase(role);
    }

    @NonNull
    public String getInitials() {
        String trimmed = fullName == null ? "" : fullName.trim();
        if (trimmed.isEmpty()) {
            return "U";
        }
        String[] parts = trimmed.split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase(Locale.ROOT);
        }
        String first = parts[0].substring(0, 1);
        String last = parts[parts.length - 1].substring(0, 1);
        return (first + last).toUpperCase(Locale.ROOT);
    }

    @NonNull
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("fullName", fullName);
        map.put("email", email);
        map.put("phone", phone);
        map.put("address", address);
        map.put("apartmentName", apartmentName);
        map.put("flatNumber", flatNumber);
        map.put("role", role);
        map.put("profileImageUrl", profileImageUrl);
        map.put("active", active);
        map.put("createdAt", createdAt);
        map.put("updatedAt", updatedAt);
        return map;
    }

    @NonNull
    public static User fromMap(@NonNull Map<String, Object> map) {
        User user = new User();
        user.setId(ModelMapUtils.getString(map, "id", ""));
        user.setFullName(ModelMapUtils.getString(map, "fullName", ""));
        user.setEmail(ModelMapUtils.getString(map, "email", ""));
        user.setPhone(ModelMapUtils.getString(map, "phone", ""));
        user.setAddress(ModelMapUtils.getString(map, "address", ""));
        user.setApartmentName(ModelMapUtils.getString(map, "apartmentName", ""));
        user.setFlatNumber(ModelMapUtils.getString(map, "flatNumber", ""));
        user.setRole(ModelMapUtils.getString(map, "role", ROLE_USER));
        user.setProfileImageUrl(ModelMapUtils.getString(map, "profileImageUrl", ""));
        user.setActive(ModelMapUtils.getBoolean(map, "active", true));
        user.setCreatedAt(ModelMapUtils.getLong(map, "createdAt", user.createdAt));
        user.setUpdatedAt(ModelMapUtils.getLong(map, "updatedAt", user.updatedAt));
        return user;
    }

    @Override
    public boolean equals(@Nullable Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User user = (User) o;
        return Objects.equals(id, user.id) && Objects.equals(email, user.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, email);
    }

    @NonNull
    @Override
    public String toString() {
        return "User{id='" + id + "', fullName='" + fullName + "', email='" + email
                + "', role='" + role + "', active=" + active + "}";
    }
}
