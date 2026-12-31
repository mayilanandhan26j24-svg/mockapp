package com.fixora.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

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
import com.fixora.app.ui.components.LoadingDialog;
import com.fixora.app.ui.components.TextFieldHelper;
import com.fixora.app.utils.InputValidator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private AuthService authService;
    private LoadingDialog loadingDialog;
    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        View root = findViewById(R.id.loginRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        authService = BackendServiceFactory.getAuthService(this);
        loadingDialog = new LoadingDialog(this);
        tilEmail = findViewById(R.id.tilLoginEmail);
        tilPassword = findViewById(R.id.includePassword);

        findViewById(R.id.btnFillDemo).setOnClickListener(v -> {
            if (tilEmail.getEditText() != null) {
                tilEmail.getEditText().setText("arjun@fixora.app");
            }
            if (tilPassword.getEditText() != null) {
                tilPassword.getEditText().setText("Fixora123");
            }
            tilEmail.setError(null);
            tilPassword.setError(null);
        });

        findViewById(R.id.btnForgotPassword).setOnClickListener(
                v -> RegisterActivity.showForgotPasswordDialog(this, authService, loadingDialog, root));

        findViewById(R.id.btnGoToRegister).setOnClickListener(
                v -> startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        findViewById(R.id.btnSignIn).setOnClickListener(v -> attemptSignIn(root));
    }

    private void attemptSignIn(View root) {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = TextFieldHelper.getText(tilEmail);
        String password = TextFieldHelper.getText(tilPassword);

        boolean valid = true;
        if (!InputValidator.isValidEmail(email)) {
            TextFieldHelper.setError(tilEmail, getString(R.string.err_email_invalid));
            valid = false;
        }
        if (!InputValidator.isValidPassword(password)) {
            TextFieldHelper.setError(tilPassword, getString(R.string.err_password_invalid));
            valid = false;
        }
        if (!valid) {
            return;
        }

        loadingDialog.show(getString(R.string.loading_default));
        authService.signIn(email, password, new DataCallback<User>() {
            @Override
            public void onSuccess(@NonNull User user) {
                loadingDialog.dismiss();
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(@NonNull String message) {
                loadingDialog.dismiss();
                Snackbar.make(root, message, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        loadingDialog.dismiss();
        super.onDestroy();
    }
}
