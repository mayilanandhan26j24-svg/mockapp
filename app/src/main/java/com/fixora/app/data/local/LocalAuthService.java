package com.fixora.app.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.data.contracts.AuthService;
import com.fixora.app.data.contracts.DataCallback;
import com.fixora.app.database.FixoraDatabaseHelper;
import com.fixora.app.models.User;
import com.fixora.app.utils.ErrorMessageHelper;
import com.fixora.app.utils.InputValidator;
import com.fixora.app.utils.SessionManager;

import java.util.Locale;
import java.util.UUID;

public class LocalAuthService implements AuthService {

    private final FixoraDatabaseHelper dbHelper;
    private final SessionManager sessionManager;

    public LocalAuthService(@NonNull Context context) {
        this.dbHelper = FixoraDatabaseHelper.getInstance(context);
        this.sessionManager = new SessionManager(context);
    }

    @Override
    public void signIn(@NonNull String email, @NonNull String password, @NonNull DataCallback<User> callback) {
        if (!InputValidator.isValidEmail(email)) {
            callback.onError(ErrorMessageHelper.fromCode("ERROR_INVALID_EMAIL"));
            return;
        }
        if (!InputValidator.isValidPassword(password)) {
            callback.onError(ErrorMessageHelper.fromCode("ERROR_WEAK_PASSWORD"));
            return;
        }
        User user = dbHelper.authenticateUser(email, password);
        if (user == null) {
            callback.onError(ErrorMessageHelper.fromCode("ERROR_WRONG_PASSWORD"));
            return;
        }
        sessionManager.saveSession(user);
        callback.onSuccess(user);
    }

    @Override
    public void signUp(
            @NonNull String fullName,
            @NonNull String email,
            @NonNull String phone,
            @NonNull String apartmentName,
            @NonNull String flatNumber,
            @NonNull String password,
            @NonNull DataCallback<User> callback) {
        String cleanName = InputValidator.sanitize(fullName);
        String cleanEmail = email.trim().toLowerCase(Locale.ROOT);
        String cleanPhone = InputValidator.sanitize(phone);
        String cleanApartment = InputValidator.sanitize(apartmentName);
        String cleanFlat = InputValidator.sanitize(flatNumber);
        if (!InputValidator.isValidName(cleanName)) {
            callback.onError("Please enter your full name.");
            return;
        }
        if (!InputValidator.isValidEmail(cleanEmail)) {
            callback.onError(ErrorMessageHelper.fromCode("ERROR_INVALID_EMAIL"));
            return;
        }
        if (!InputValidator.isValidPhone(cleanPhone)) {
            callback.onError("Please enter a valid phone number.");
            return;
        }
        if (!InputValidator.isNotEmpty(cleanApartment)) {
            callback.onError("Please enter your apartment name.");
            return;
        }
        if (!InputValidator.isNotEmpty(cleanFlat)) {
            callback.onError("Please enter your flat number.");
            return;
        }
        if (!InputValidator.isValidPassword(password)) {
            callback.onError(ErrorMessageHelper.fromCode("ERROR_WEAK_PASSWORD"));
            return;
        }
        if (dbHelper.emailExists(cleanEmail)) {
            callback.onError(ErrorMessageHelper.fromCode("ERROR_EMAIL_ALREADY_IN_USE"));
            return;
        }
        String formattedAddress = cleanApartment + ", Flat " + cleanFlat;
        String userId = "usr_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        User user = new User(
                userId,
                cleanName,
                cleanEmail,
                cleanPhone,
                formattedAddress,
                User.ROLE_USER);
        user.setApartmentName(cleanApartment);
        user.setFlatNumber(cleanFlat);
        boolean inserted = dbHelper.insertUser(user, password);
        if (!inserted) {
            callback.onError(ErrorMessageHelper.generic());
            return;
        }
        sessionManager.saveSession(user);
        callback.onSuccess(user);
    }

    @Override
    public void sendPasswordReset(@NonNull String email, @NonNull DataCallback<Boolean> callback) {
        if (!InputValidator.isValidEmail(email)) {
            callback.onError(ErrorMessageHelper.fromCode("ERROR_INVALID_EMAIL"));
            return;
        }
        if (!dbHelper.emailExists(email)) {
            callback.onError(ErrorMessageHelper.fromCode("ERROR_USER_NOT_FOUND"));
            return;
        }
        callback.onSuccess(true);
    }

    @Override
    public void signOut() {
        sessionManager.clearSession();
    }

    @Nullable
    @Override
    public User getCurrentUser() {
        return sessionManager.getCurrentUser();
    }

    @Override
    public boolean isSignedIn() {
        return sessionManager.isLoggedIn();
    }
}
