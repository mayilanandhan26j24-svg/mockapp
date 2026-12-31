package com.fixora.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.models.User;

public class SessionManager {

    private static final String PREF_NAME = "fixora_session";
    private static final String KEY_LOGGED_IN = "is_logged_in";
    private static final String KEY_ONBOARDING_DONE = "onboarding_done";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_ADDRESS = "address";
    private static final String KEY_APARTMENT_NAME = "apartment_name";
    private static final String KEY_FLAT_NUMBER = "flat_number";
    private static final String KEY_ROLE = "role";
    private static final String KEY_PROFILE_IMAGE = "profile_image_url";
    private static final String KEY_LOGIN_TIME = "login_time";

    private final SharedPreferences prefs;

    public SessionManager(@NonNull Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Persists non-sensitive user profile metadata for the active session.
     * Never store passwords or raw auth secrets in SharedPreferences.
     */
    public void saveSession(@NonNull User user) {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_USER_ID, user.getId())
                .putString(KEY_FULL_NAME, user.getFullName())
                .putString(KEY_EMAIL, user.getEmail())
                .putString(KEY_PHONE, user.getPhone())
                .putString(KEY_ADDRESS, user.getAddress())
                .putString(KEY_APARTMENT_NAME, user.getApartmentName())
                .putString(KEY_FLAT_NUMBER, user.getFlatNumber())
                .putString(KEY_ROLE, user.getRole())
                .putString(KEY_PROFILE_IMAGE, user.getProfileImageUrl())
                .putLong(KEY_LOGIN_TIME, System.currentTimeMillis())
                .apply();
    }

    @Nullable
    public User getCurrentUser() {
        if (!isLoggedIn()) {
            return null;
        }
        User user = new User(
                prefs.getString(KEY_USER_ID, ""),
                prefs.getString(KEY_FULL_NAME, ""),
                prefs.getString(KEY_EMAIL, ""),
                prefs.getString(KEY_PHONE, ""),
                prefs.getString(KEY_ADDRESS, ""),
                prefs.getString(KEY_ROLE, User.ROLE_USER));
        user.setApartmentName(prefs.getString(KEY_APARTMENT_NAME, ""));
        user.setFlatNumber(prefs.getString(KEY_FLAT_NUMBER, ""));
        user.setProfileImageUrl(prefs.getString(KEY_PROFILE_IMAGE, ""));
        return user;
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    @NonNull
    public String getUserId() {
        return prefs.getString(KEY_USER_ID, "");
    }

    @NonNull
    public String getUserRole() {
        return prefs.getString(KEY_ROLE, User.ROLE_USER);
    }

    public boolean isAdmin() {
        return User.ROLE_ADMIN.equalsIgnoreCase(getUserRole());
    }

    public long getLoginTime() {
        return prefs.getLong(KEY_LOGIN_TIME, 0L);
    }

    public void updateProfile(@NonNull String fullName, @NonNull String phone, @NonNull String address) {
        prefs.edit()
                .putString(KEY_FULL_NAME, fullName)
                .putString(KEY_PHONE, phone)
                .putString(KEY_ADDRESS, address)
                .apply();
    }

    public void setOnboardingDone(boolean done) {
        prefs.edit().putBoolean(KEY_ONBOARDING_DONE, done).apply();
    }

    public boolean isOnboardingDone() {
        return prefs.getBoolean(KEY_ONBOARDING_DONE, false);
    }

    public void clearSession() {
        boolean onboardingDone = isOnboardingDone();
        prefs.edit()
                .clear()
                .putBoolean(KEY_ONBOARDING_DONE, onboardingDone)
                .apply();
    }
}
