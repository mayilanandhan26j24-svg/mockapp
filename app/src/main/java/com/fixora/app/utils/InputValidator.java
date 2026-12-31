package com.fixora.app.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.regex.Pattern;

public final class InputValidator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_DIGITS_PATTERN = Pattern.compile("^\\+?\\d{7,15}$");
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int MIN_NAME_LENGTH = 2;
    private static final int MIN_TITLE_LENGTH = 4;
    private static final int MAX_TITLE_LENGTH = 120;
    private static final int MIN_DESCRIPTION_LENGTH = 10;
    private static final int MAX_DESCRIPTION_LENGTH = 1500;

    private InputValidator() {
    }

    public static boolean isNotEmpty(@Nullable String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidEmail(@Nullable String email) {
        return isNotEmpty(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(@Nullable String phone) {
        if (!isNotEmpty(phone)) {
            return false;
        }
        String normalized = phone.trim().replaceAll("[\\s()-]", "");
        return PHONE_DIGITS_PATTERN.matcher(normalized).matches();
    }

    public static boolean isValidPassword(@Nullable String password) {
        return password != null && password.trim().length() >= MIN_PASSWORD_LENGTH;
    }

    public static boolean isStrongPassword(@Nullable String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isUpperCase(ch)) hasUpper = true;
            else if (Character.isLowerCase(ch)) hasLower = true;
            else if (Character.isDigit(ch)) hasDigit = true;
        }
        return hasUpper && hasLower && hasDigit;
    }

    public static boolean doPasswordsMatch(@Nullable String password, @Nullable String confirmPassword) {
        return password != null && password.equals(confirmPassword);
    }

    public static boolean isValidName(@Nullable String name) {
        return isNotEmpty(name) && name.trim().length() >= MIN_NAME_LENGTH;
    }

    public static boolean isValidComplaintTitle(@Nullable String title) {
        if (!isNotEmpty(title)) {
            return false;
        }
        int len = title.trim().length();
        return len >= MIN_TITLE_LENGTH && len <= MAX_TITLE_LENGTH;
    }

    public static boolean isValidComplaintDescription(@Nullable String description) {
        if (!isNotEmpty(description)) {
            return false;
        }
        int len = description.trim().length();
        return len >= MIN_DESCRIPTION_LENGTH && len <= MAX_DESCRIPTION_LENGTH;
    }

    @NonNull
    public static String sanitize(@Nullable String input) {
        if (input == null) {
            return "";
        }
        return input.trim().replaceAll("\\s+", " ");
    }
}
