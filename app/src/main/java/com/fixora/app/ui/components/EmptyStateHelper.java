package com.fixora.app.ui.components;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.R;
import com.google.android.material.button.MaterialButton;

public final class EmptyStateHelper {

    private EmptyStateHelper() {
    }

    public static void bind(
            @NonNull View emptyView,
            @DrawableRes int iconRes,
            @NonNull String title,
            @NonNull String message,
            @Nullable String actionText,
            @Nullable Runnable onAction) {
        ImageView icon = emptyView.findViewById(R.id.ivEmptyIcon);
        TextView tvTitle = emptyView.findViewById(R.id.tvEmptyTitle);
        TextView tvMessage = emptyView.findViewById(R.id.tvEmptyMessage);
        MaterialButton btnAction = emptyView.findViewById(R.id.btnEmptyAction);

        if (icon != null) {
            icon.setImageResource(iconRes);
        }
        if (tvTitle != null) {
            tvTitle.setText(title);
        }
        if (tvMessage != null) {
            tvMessage.setText(message);
        }
        if (btnAction != null) {
            if (actionText != null && !actionText.isEmpty()) {
                btnAction.setVisibility(View.VISIBLE);
                btnAction.setText(actionText);
                btnAction.setOnClickListener(v -> {
                    if (onAction != null) {
                        onAction.run();
                    }
                });
            } else {
                btnAction.setVisibility(View.GONE);
                btnAction.setOnClickListener(null);
            }
        }
    }
}
