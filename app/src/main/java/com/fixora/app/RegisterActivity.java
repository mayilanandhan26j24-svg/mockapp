package com.fixora.app;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fixora.app.data.BackendServiceFactory;
import com.fixora.app.data.contracts.AuthService;
import com.fixora.app.data.contracts.DataCallback;
import com.fixora.app.models.User;
import com.fixora.app.ui.components.FixoraDialog;
import com.fixora.app.ui.components.LoadingDialog;
import com.fixora.app.ui.components.TextFieldHelper;
import com.fixora.app.utils.InputValidator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private AuthService authService;
    private LoadingDialog loadingDialog;

    private TextInputLayout tilName;
    private TextInputLayout tilEmail;
    private TextInputLayout tilPhone;
    private TextInputLayout tilApartmentName;
    private TextInputLayout tilFlatNumber;
    private TextInputLayout tilPassword;
    private TextInputLayout tilConfirmPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        View root = findViewById(R.id.registerRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        authService = BackendServiceFactory.getAuthService(this);
        loadingDialog = new LoadingDialog(this);

        tilName = findViewById(R.id.tilRegName);
        tilEmail = findViewById(R.id.tilRegEmail);
        tilPhone = findViewById(R.id.tilRegPhone);
        tilApartmentName = findViewById(R.id.tilRegApartmentName);
        tilFlatNumber = findViewById(R.id.tilRegFlatNumber);
        tilPassword = findViewById(R.id.tilRegPassword);
        tilConfirmPassword = findViewById(R.id.tilRegConfirmPassword);

        findViewById(R.id.btnRegisterBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnGoToLogin).setOnClickListener(v -> finish());
        findViewById(R.id.btnForgotPasswordReg).setOnClickListener(
                v -> showForgotPasswordDialog(this, authService, loadingDialog, root));
        findViewById(R.id.btnRegister).setOnClickListener(v -> attemptRegister(root));
    }

    private void attemptRegister(View root) {
        clearAllErrors();

        String name = TextFieldHelper.getText(tilName);
        String email = TextFieldHelper.getText(tilEmail);
        String phone = TextFieldHelper.getText(tilPhone);
        String apartmentName = TextFieldHelper.getText(tilApartmentName);
        String flatNumber = TextFieldHelper.getText(tilFlatNumber);
        String password = TextFieldHelper.getText(tilPassword);
        String confirm = TextFieldHelper.getText(tilConfirmPassword);

        boolean valid = true;
        if (!InputValidator.isValidName(name)) {
            TextFieldHelper.setError(tilName, getString(R.string.err_name_invalid));
            valid = false;
        }
        if (!InputValidator.isValidEmail(email)) {
            TextFieldHelper.setError(tilEmail, getString(R.string.err_email_invalid));
            valid = false;
        }
        if (!InputValidator.isValidPhone(phone)) {
            TextFieldHelper.setError(tilPhone, getString(R.string.err_phone_invalid));
            valid = false;
        }
        if (!InputValidator.isNotEmpty(apartmentName)) {
            TextFieldHelper.setError(tilApartmentName, getString(R.string.err_apartment_invalid));
            valid = false;
        }
        if (!InputValidator.isNotEmpty(flatNumber)) {
            TextFieldHelper.setError(tilFlatNumber, getString(R.string.err_flat_invalid));
            valid = false;
        }
        if (!InputValidator.isValidPassword(password)) {
            TextFieldHelper.setError(tilPassword, getString(R.string.err_password_invalid));
            valid = false;
        }
        if (!InputValidator.doPasswordsMatch(password, confirm)) {
            TextFieldHelper.setError(tilConfirmPassword, getString(R.string.err_password_mismatch));
            valid = false;
        }
        if (!valid) {
            return;
        }

        loadingDialog.show(getString(R.string.loading_default));
        authService.signUp(name, email, phone, apartmentName, flatNumber, password, new DataCallback<User>() {
            @Override
            public void onSuccess(@NonNull User user) {
                loadingDialog.dismiss();
                FixoraDialog.showSuccess(
                        RegisterActivity.this,
                        getString(R.string.register_success_title),
                        getString(R.string.register_success_body, user.getFullName()),
                        getString(R.string.action_continue),
                        () -> {
                            Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        });
            }

            @Override
            public void onError(@NonNull String message) {
                loadingDialog.dismiss();
                Snackbar.make(root, message, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    private void clearAllErrors() {
        tilName.setError(null);
        tilEmail.setError(null);
        tilPhone.setError(null);
        tilApartmentName.setError(null);
        tilFlatNumber.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);
    }

    public static void showForgotPasswordDialog(
            @NonNull Activity activity,
            @NonNull AuthService authService,
            @NonNull LoadingDialog loadingDialog,
            @NonNull View snackAnchor) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View content = LayoutInflater.from(activity).inflate(R.layout.dialog_forgot_password, null);

        TextInputLayout tilResetEmail = content.findViewById(R.id.tilResetEmail);
        content.findViewById(R.id.btnCancelReset).setOnClickListener(v -> dialog.dismiss());
        content.findViewById(R.id.btnSendReset).setOnClickListener(v -> {
            String email = TextFieldHelper.getText(tilResetEmail);
            if (!InputValidator.isValidEmail(email)) {
                TextFieldHelper.setError(tilResetEmail, activity.getString(R.string.err_email_invalid));
                return;
            }
            tilResetEmail.setError(null);
            dialog.dismiss();
            loadingDialog.show(activity.getString(R.string.loading_default));
            authService.sendPasswordReset(email, new DataCallback<Boolean>() {
                @Override
                public void onSuccess(@NonNull Boolean result) {
                    loadingDialog.dismiss();
                    FixoraDialog.showSuccess(
                            activity,
                            activity.getString(R.string.forgot_success_title),
                            activity.getString(R.string.forgot_success_body, email),
                            activity.getString(R.string.action_ok),
                            null);
                }

                @Override
                public void onError(@NonNull String message) {
                    loadingDialog.dismiss();
                    Snackbar.make(snackAnchor, message, Snackbar.LENGTH_LONG).show();
                }
            });
        });

        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    @Override
    protected void onDestroy() {
        loadingDialog.dismiss();
        super.onDestroy();
    }
}
