package com.fixora.app.ui.components;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public final class TextFieldHelper {

    private TextFieldHelper() {
    }

    public static void configure(
            @NonNull TextInputLayout layout,
            @NonNull String hint,
            @DrawableRes int startIconRes,
            int inputType) {
        layout.setHint(hint);
        if (startIconRes != 0) {
            layout.setStartIconDrawable(startIconRes);
        }
        if (layout.getEditText() != null) {
            layout.getEditText().setInputType(inputType);
        }
    }

    @NonNull
    public static String getText(@NonNull TextInputLayout layout) {
        if (layout.getEditText() == null || layout.getEditText().getText() == null) {
            return "";
        }
        return layout.getEditText().getText().toString().trim();
    }

    @NonNull
    public static String getText(@NonNull TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    public static void setError(@NonNull TextInputLayout layout, @Nullable String error) {
        layout.setError(error);
    }

    public static void clearError(@NonNull TextInputLayout layout) {
        layout.setError(null);
        layout.setErrorEnabled(false);
    }
}
