package com.fixora.app.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.Locale;

public final class ErrorMessageHelper {

    private static final String GENERIC_ERROR = "Something went wrong. Please try again.";
    private static final String NO_INTERNET = "No internet connection. Check your network and retry.";

    private ErrorMessageHelper() {
    }

    @NonNull
    public static String fromThrowable(@Nullable Throwable throwable) {
        if (throwable == null) {
            return GENERIC_ERROR;
        }
        if (throwable instanceof UnknownHostException || throwable instanceof ConnectException) {
            return NO_INTERNET;
        }
        if (throwable instanceof SocketTimeoutException) {
            return "The request timed out. Please try again.";
        }
        if (throwable instanceof SecurityException) {
            return "Permission denied. Please grant the required access and try again.";
        }
        if (throwable instanceof IllegalArgumentException && InputValidator.isNotEmpty(throwable.getMessage())) {
            return throwable.getMessage();
        }
        return GENERIC_ERROR;
    }

    @NonNull
    public static String fromCode(@Nullable String errorCode) {
        if (!InputValidator.isNotEmpty(errorCode)) {
            return GENERIC_ERROR;
        }
        String code = errorCode.trim().toUpperCase(Locale.ROOT);
        switch (code) {
            case "ERROR_INVALID_EMAIL":
                return "Please enter a valid email address.";
            case "ERROR_WRONG_PASSWORD":
            case "ERROR_INVALID_CREDENTIAL":
                return "Incorrect email or password. Please try again.";
            case "ERROR_USER_NOT_FOUND":
                return "No account found with this email address.";
            case "ERROR_EMAIL_ALREADY_IN_USE":
                return "An account with this email already exists.";
            case "ERROR_WEAK_PASSWORD":
                return "Password is too weak. Use at least 6 characters.";
            case "ERROR_TOO_MANY_REQUESTS":
                return "Too many attempts. Please wait a moment and try again.";
            case "ERROR_NETWORK":
            case "UNAVAILABLE":
                return NO_INTERNET;
            case "PERMISSION_DENIED":
                return "You do not have permission to perform this action.";
            case "NOT_FOUND":
                return "The requested item could not be found.";
            case "TIMEOUT":
                return "The request timed out. Please try again.";
            default:
                return GENERIC_ERROR;
        }
    }

    @NonNull
    public static String forField(@NonNull String fieldName, @NonNull String reason) {
        return fieldName + " " + reason;
    }

    @NonNull
    public static String noInternet() {
        return NO_INTERNET;
    }

    @NonNull
    public static String generic() {
        return GENERIC_ERROR;
    }
}
