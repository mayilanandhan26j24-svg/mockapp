package com.fixora.app.ui.components;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.fixora.app.R;
import com.google.android.material.button.MaterialButton;

public final class FixoraDialog {

    private FixoraDialog() {
    }

    public static void showInfo(
            @NonNull Activity activity,
            @NonNull String title,
            @NonNull String message,
            @Nullable String buttonText,
            @Nullable Runnable onConfirm) {
        show(
                activity,
                R.drawable.ic_info,
                R.color.brand_primary,
                R.color.brand_primary_soft,
                title,
                message,
                buttonText != null ? buttonText : activity.getString(R.string.action_ok),
                null,
                false,
                onConfirm);
    }

    public static void showSuccess(
            @NonNull Activity activity,
            @NonNull String title,
            @NonNull String message,
            @Nullable String buttonText,
            @Nullable Runnable onConfirm) {
        show(
                activity,
                R.drawable.ic_check_circle,
                R.color.brand_primary,
                R.color.brand_primary_container,
                title,
                message,
                buttonText != null ? buttonText : activity.getString(R.string.action_ok),
                null,
                false,
                onConfirm);
    }

    public static void showError(
            @NonNull Activity activity,
            @NonNull String title,
            @NonNull String message,
            @Nullable String buttonText,
            @Nullable Runnable onConfirm) {
        show(
                activity,
                R.drawable.ic_cancel,
                R.color.status_error,
                R.color.status_error_bg,
                title,
                message,
                buttonText != null ? buttonText : activity.getString(R.string.action_ok),
                null,
                true,
                onConfirm);
    }

    public static void showConfirm(
            @NonNull Activity activity,
            @NonNull String title,
            @NonNull String message,
            @Nullable String positiveText,
            @Nullable String negativeText,
            boolean isDanger,
            @Nullable Runnable onConfirm) {
        show(
                activity,
                isDanger ? R.drawable.ic_cancel : R.drawable.ic_info,
                isDanger ? R.color.status_error : R.color.brand_primary,
                isDanger ? R.color.status_error_bg : R.color.brand_primary_soft,
                title,
                message,
                positiveText != null ? positiveText : activity.getString(R.string.action_confirm),
                negativeText != null ? negativeText : activity.getString(R.string.action_cancel),
                isDanger,
                onConfirm);
    }

    private static void show(
            @NonNull Activity activity,
            @DrawableRes int iconRes,
            @ColorRes int iconTintRes,
            @ColorRes int iconBgRes,
            @NonNull String title,
            @NonNull String message,
            @NonNull String positiveText,
            @Nullable String negativeText,
            boolean dangerButton,
            @Nullable Runnable onConfirm) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View view = LayoutInflater.from(activity).inflate(R.layout.dialog_fixora, null);

        FrameLayout iconBg = view.findViewById(R.id.dialogIconBg);
        ImageView icon = view.findViewById(R.id.ivDialogIcon);
        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);
        TextView tvMessage = view.findViewById(R.id.tvDialogMessage);
        MaterialButton btnPositive = view.findViewById(R.id.btnDialogPositive);
        MaterialButton btnNegative = view.findViewById(R.id.btnDialogNegative);

        icon.setImageResource(iconRes);
        icon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(activity, iconTintRes)));
        iconBg.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(activity, iconBgRes)));

        tvTitle.setText(title);
        tvMessage.setText(message);
        btnPositive.setText(positiveText);

        if (dangerButton) {
            btnPositive.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(activity, R.color.status_error)));
            btnPositive.setTextColor(ContextCompat.getColor(activity, R.color.white));
        }

        btnPositive.setOnClickListener(v -> {
            dialog.dismiss();
            if (onConfirm != null) {
                onConfirm.run();
            }
        });

        if (negativeText != null && !negativeText.isEmpty()) {
            btnNegative.setVisibility(View.VISIBLE);
            btnNegative.setText(negativeText);
            btnNegative.setOnClickListener(v -> dialog.dismiss());
        } else {
            btnNegative.setVisibility(View.GONE);
        }

        dialog.setContentView(view);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }
}
