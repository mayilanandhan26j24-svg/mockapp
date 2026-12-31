package com.fixora.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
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
            TextFieldHelper.clearError(tilEmail);
            TextFieldHelper.clearError(tilPassword);
        });

        findViewById(R.id.btnSignIn).setOnClickListener(v -> attemptSignIn(root));
    }

    private void attemptSignIn(View root) {
        TextFieldHelper.clearError(tilEmail);
        TextFieldHelper.clearError(tilPassword);

        String email = TextFieldHelper.getText(tilEmail);
        String password = TextFieldHelper.getText(tilPassword);

        loadingDialog.show(getString(R.string.loading_default));
        authService.signIn(email, password, new DataCallback<User>() {
            @Override
            public void onSuccess(User user) {
                loadingDialog.dismiss();
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onError(String message) {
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
