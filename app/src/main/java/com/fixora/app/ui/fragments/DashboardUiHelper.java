package com.fixora.app.ui.fragments;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.fixora.app.R;
import com.fixora.app.database.ComplaintAccessPolicy;
import com.fixora.app.database.ComplaintOperationResult;
import com.fixora.app.database.ComplaintRepository;
import com.fixora.app.database.FixoraDatabaseHelper;
import com.fixora.app.models.Category;
import com.fixora.app.models.Complaint;
import com.fixora.app.models.LearningMaterial;
import com.fixora.app.models.SavedMaterial;
import com.fixora.app.models.User;
import com.fixora.app.ui.components.FixoraDialog;
import com.fixora.app.ui.components.TextFieldHelper;
import com.fixora.app.utils.DateFormatter;
import com.fixora.app.utils.InputValidator;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

final class DashboardUiHelper {

    private DashboardUiHelper() {
    }

    static int resolveCategoryIcon(@NonNull String categoryId) {
        String id = categoryId.toLowerCase(Locale.ROOT);
        if (id.contains("electrical")) return R.drawable.ic_bolt;
        if (id.contains("plumbing")) return R.drawable.ic_water_drop;
        if (id.contains("ac")) return R.drawable.ic_ac_unit;
        if (id.contains("cleaning")) return R.drawable.ic_cleaning;
        if (id.contains("painting")) return R.drawable.ic_paint;
        if (id.contains("security")) return R.drawable.ic_shield;
        if (id.contains("common")) return R.drawable.ic_location;
        return R.drawable.ic_wrench;
    }

    static View createComplaintCard(
            @NonNull LayoutInflater inflater,
            @NonNull ViewGroup parent,
            @NonNull Complaint complaint,
            @NonNull View.OnClickListener onClick) {
        View card = inflater.inflate(R.layout.item_complaint_card, parent, false);
        ImageView ivIcon = card.findViewById(R.id.ivComplaintIcon);
        TextView tvTitle = card.findViewById(R.id.tvComplaintTitle);
        TextView tvMeta = card.findViewById(R.id.tvComplaintMeta);
        TextView tvTime = card.findViewById(R.id.tvComplaintTime);
        TextView tvStatus = card.findViewById(R.id.tvComplaintStatus);
        TextView tvPriority = card.findViewById(R.id.tvComplaintPriority);

        ivIcon.setImageResource(resolveCategoryIcon(complaint.getCategoryId()));
        tvTitle.setText(complaint.getTitle());
        tvMeta.setText(complaint.getCategoryName() + " · " + complaint.getLocation());
        tvTime.setText(DateFormatter.formatRelative(complaint.getCreatedAt()));
        tvStatus.setText(complaint.getStatus().replace('_', ' '));
        tvPriority.setText(complaint.getPriority());
        card.setOnClickListener(onClick);
        return card;
    }

    static View createMaterialCard(
            @NonNull Activity activity,
            @NonNull LayoutInflater inflater,
            @NonNull ViewGroup parent,
            @NonNull FixoraDatabaseHelper dbHelper,
            @Nullable User currentUser,
            @NonNull LearningMaterial material,
            @NonNull View snackAnchor,
            @NonNull Runnable onBookmarkChanged) {
        View card = inflater.inflate(R.layout.item_material_card, parent, false);
        TextView tvType = card.findViewById(R.id.tvMaterialType);
        TextView tvTitle = card.findViewById(R.id.tvMaterialTitle);
        TextView tvSummary = card.findViewById(R.id.tvMaterialSummary);
        TextView tvMeta = card.findViewById(R.id.tvMaterialMeta);
        ImageView ivBookmark = card.findViewById(R.id.ivBookmarkIcon);
        View btnBookmark = card.findViewById(R.id.btnBookmarkMaterial);

        tvType.setText(material.getMaterialType());
        tvTitle.setText(material.getTitle());
        tvSummary.setText(material.getSummary());
        tvMeta.setText(material.getCategoryName() + " · " + material.getFormattedReadTime());

        String userId = currentUser != null ? currentUser.getId() : "";
        boolean saved = !userId.isEmpty() && dbHelper.isMaterialSaved(userId, material.getId());
        ivBookmark.setImageTintList(ContextCompat.getColorStateList(
                activity, saved ? R.color.brand_primary : R.color.text_hint));

        btnBookmark.setOnClickListener(v -> {
            if (currentUser == null) {
                Snackbar.make(snackAnchor, activity.getString(R.string.login_subtitle), Snackbar.LENGTH_SHORT).show();
                return;
            }
            if (dbHelper.isMaterialSaved(userId, material.getId())) {
                dbHelper.removeSavedMaterial(userId, material.getId());
                Snackbar.make(snackAnchor, R.string.bookmark_removed, Snackbar.LENGTH_SHORT).show();
            } else {
                String id = "sav_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
                dbHelper.saveMaterial(new SavedMaterial(id, userId, material, ""));
                Snackbar.make(snackAnchor, R.string.bookmark_saved, Snackbar.LENGTH_SHORT).show();
            }
            onBookmarkChanged.run();
        });

        card.setOnClickListener(v -> {
            dbHelper.incrementMaterialViewCount(material.getId());
            FixoraDialog.showInfo(
                    activity,
                    material.getTitle(),
                    material.getContent(),
                    activity.getString(R.string.action_ok),
                    null);
        });
        return card;
    }

    static void showComplaintDetail(
            @NonNull Activity activity,
            @NonNull ComplaintRepository repository,
            @Nullable User currentUser,
            @NonNull Complaint complaint,
            @NonNull View snackAnchor,
            @NonNull Runnable onChanged) {
        StringBuilder details = new StringBuilder();
        details.append(complaint.getDescription())
                .append("\n\nCategory: ").append(complaint.getCategoryName())
                .append("\nLocation: ").append(complaint.getLocation())
                .append("\nPriority: ").append(complaint.getPriority())
                .append("\nStatus: ").append(complaint.getStatus().replace('_', ' '))
                .append("\nReported: ").append(DateFormatter.formatDateTime(complaint.getCreatedAt()));
        if (!complaint.getResolutionNote().isEmpty()) {
            details.append("\nNote: ").append(complaint.getResolutionNote());
        }

        if (currentUser != null && currentUser.isAdmin() && complaint.isOpen()) {
            FixoraDialog.showConfirm(
                    activity,
                    complaint.getTitle(),
                    details.toString(),
                    activity.getString(R.string.action_mark_resolved),
                    activity.getString(R.string.action_ok),
                    false,
                    () -> {
                        ComplaintOperationResult<Complaint> res = repository.updateComplaintStatus(
                                currentUser, complaint.getId(), Complaint.STATUS_RESOLVED, "Resolved by admin.");
                        Snackbar.make(snackAnchor, res.isSuccess()
                                ? activity.getString(R.string.complaint_resolved)
                                : res.getErrorMessage(), Snackbar.LENGTH_SHORT).show();
                        onChanged.run();
                    });
        } else if (ComplaintAccessPolicy.canDelete(currentUser, complaint)) {
            FixoraDialog.showConfirm(
                    activity,
                    complaint.getTitle(),
                    details.toString(),
                    activity.getString(R.string.action_delete),
                    activity.getString(R.string.action_ok),
                    true,
                    () -> {
                        ComplaintOperationResult<Boolean> res =
                                repository.deleteComplaint(currentUser, complaint.getId());
                        Snackbar.make(snackAnchor, res.isSuccess()
                                ? activity.getString(R.string.complaint_deleted)
                                : res.getErrorMessage(), Snackbar.LENGTH_SHORT).show();
                        onChanged.run();
                    });
        } else {
            FixoraDialog.showInfo(activity, complaint.getTitle(), details.toString(),
                    activity.getString(R.string.action_ok), null);
        }
    }

    static void showQuickComplaintDialog(
            @NonNull Activity activity,
            @NonNull FixoraDatabaseHelper dbHelper,
            @NonNull ComplaintRepository repository,
            @Nullable User currentUser,
            @NonNull View snackAnchor,
            @NonNull Runnable onCreated) {
        if (currentUser == null) {
            return;
        }
        List<Category> categories = dbHelper.getAllCategories();
        if (categories.isEmpty()) {
            return;
        }

        Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View content = LayoutInflater.from(activity).inflate(R.layout.dialog_quick_complaint, null);

        Spinner spCategory = content.findViewById(R.id.spQcCategory);
        Spinner spPriority = content.findViewById(R.id.spQcPriority);
        TextInputLayout tilTitle = content.findViewById(R.id.tilQcTitle);
        TextInputLayout tilLocation = content.findViewById(R.id.tilQcLocation);
        TextInputLayout tilDesc = content.findViewById(R.id.tilQcDesc);

        List<String> categoryNames = new ArrayList<>();
        for (Category c : categories) {
            categoryNames.add(c.getName());
        }
        spCategory.setAdapter(new ArrayAdapter<>(activity, android.R.layout.simple_spinner_dropdown_item, categoryNames));

        String[] priorities = {
                Complaint.PRIORITY_LOW,
                Complaint.PRIORITY_MEDIUM,
                Complaint.PRIORITY_HIGH,
                Complaint.PRIORITY_URGENT
        };
        spPriority.setAdapter(new ArrayAdapter<>(activity, android.R.layout.simple_spinner_dropdown_item, priorities));
        spPriority.setSelection(1);

        if (tilLocation.getEditText() != null && !currentUser.getAddress().isEmpty()) {
            tilLocation.getEditText().setText(currentUser.getAddress());
        }

        content.findViewById(R.id.btnQcCancel).setOnClickListener(v -> dialog.dismiss());
        content.findViewById(R.id.btnQcSubmit).setOnClickListener(v -> {
            tilTitle.setError(null);
            tilDesc.setError(null);

            String title = TextFieldHelper.getText(tilTitle);
            String location = TextFieldHelper.getText(tilLocation);
            String desc = TextFieldHelper.getText(tilDesc);

            boolean valid = true;
            if (!InputValidator.isValidComplaintTitle(title)) {
                TextFieldHelper.setError(tilTitle, "Enter 4–120 characters.");
                valid = false;
            }
            if (!InputValidator.isValidComplaintDescription(desc)) {
                TextFieldHelper.setError(tilDesc, "Enter at least 10 characters.");
                valid = false;
            }
            if (!valid) {
                return;
            }

            Category selectedCat = categories.get(spCategory.getSelectedItemPosition());
            String selectedPriority = priorities[spPriority.getSelectedItemPosition()];

            ComplaintOperationResult<Complaint> result = repository.addComplaint(
                    currentUser, selectedCat.getId(), title, desc, location, selectedPriority, null);

            if (result.isSuccess()) {
                dialog.dismiss();
                onCreated.run();
                FixoraDialog.showSuccess(
                        activity,
                        activity.getString(R.string.qc_success_title),
                        activity.getString(R.string.qc_success_body, title),
                        activity.getString(R.string.action_ok),
                        null);
            } else {
                Snackbar.make(snackAnchor, result.getErrorMessage() != null
                        ? result.getErrorMessage() : "Error", Snackbar.LENGTH_LONG).show();
            }
        });

        dialog.setContentView(content);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }
}
