package com.fixora.app.ui.components;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.R;

public class LoadingDialog {

    private final Activity activity;
    private Dialog dialog;
    private TextView messageView;

    public LoadingDialog(@NonNull Activity activity) {
        this.activity = activity;
    }

    public void show(@Nullable String message) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (dialog == null) {
            dialog = new Dialog(activity);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            View content = LayoutInflater.from(activity).inflate(R.layout.view_loading_dialog, null);
            messageView = content.findViewById(R.id.tvDialogLoadingMessage);
            dialog.setContentView(content);
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            Window window = dialog.getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
        }
        if (messageView != null) {
            messageView.setText(message != null && !message.isEmpty()
                    ? message
                    : activity.getString(R.string.loading_default));
        }
        if (!dialog.isShowing()) {
            dialog.show();
        }
    }

    public void show() {
        show(null);
    }

    public void dismiss() {
        if (dialog != null && dialog.isShowing() && !activity.isDestroyed()) {
            dialog.dismiss();
        }
    }

    public boolean isShowing() {
        return dialog != null && dialog.isShowing();
    }
}
