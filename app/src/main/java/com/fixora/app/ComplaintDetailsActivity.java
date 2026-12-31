package com.fixora.app;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fixora.app.data.BackendServiceFactory;
import com.fixora.app.database.ComplaintAccessPolicy;
import com.fixora.app.database.ComplaintOperationResult;
import com.fixora.app.database.ComplaintRepository;
import com.fixora.app.models.Complaint;
import com.fixora.app.models.User;
import com.fixora.app.ui.components.FixoraDialog;
import com.fixora.app.utils.DateFormatter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.util.Locale;

public class ComplaintDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_COMPLAINT_ID = "extra_complaint_id";

    private ComplaintRepository repository;
    private User currentUser;
    private String complaintId;
    private Complaint complaint;
    private View root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_complaint_details);

        root = findViewById(R.id.complaintDetailsRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        findViewById(R.id.btnCdBack).setOnClickListener(v -> finish());

        repository = new ComplaintRepository(this);
        currentUser = BackendServiceFactory.getAuthService(this).getCurrentUser();
        complaintId = getIntent().getStringExtra(EXTRA_COMPLAINT_ID);

        loadAndRender();
    }

    private void loadAndRender() {
        ComplaintOperationResult<Complaint> result = repository.getComplaintById(currentUser, complaintId);
        if (!result.isSuccess() || result.getData() == null) {
            FixoraDialog.showError(
                    this,
                    getString(R.string.cd_title),
                    result.getErrorMessage() != null ? result.getErrorMessage() : getString(R.string.cd_not_found),
                    getString(R.string.action_ok),
                    this::finish);
            return;
        }
        complaint = result.getData();
        renderComplaint(complaint);
        bindActionButtons(complaint);
    }

    private void renderComplaint(@NonNull Complaint c) {
        ImageView ivCategoryIcon = findViewById(R.id.ivCdCategoryIcon);
        TextView tvStatusBadge = findViewById(R.id.tvCdStatusBadge);
        TextView tvPriorityBadge = findViewById(R.id.tvCdPriorityBadge);
        TextView tvTitle = findViewById(R.id.tvCdTitle);
        TextView tvCategoryTop = findViewById(R.id.tvCdCategoryTop);
        TextView tvDesc = findViewById(R.id.tvCdDescription);
        TextView tvCategory = findViewById(R.id.tvCdCategory);
        TextView tvLocation = findViewById(R.id.tvCdLocation);
        TextView tvDate = findViewById(R.id.tvCdDate);
        TextView tvStatus = findViewById(R.id.tvCdStatus);
        TextView tvAssigned = findViewById(R.id.tvCdAssigned);
        TextView tvNote = findViewById(R.id.tvCdResolutionNote);

        String formattedStatus = c.getStatus().replace('_', ' ');
        ivCategoryIcon.setImageResource(resolveCategoryIcon(c.getCategoryId()));
        tvStatusBadge.setText(formattedStatus);
        tvPriorityBadge.setText(c.getPriority());
        tvTitle.setText(c.getTitle());
        tvCategoryTop.setText(c.getCategoryName());
        tvDesc.setText(c.getDescription());

        tvCategory.setText(getString(R.string.cd_category_label) + ": " + c.getCategoryName());
        tvLocation.setText(getString(R.string.cd_location_label) + ": " + c.getLocation());
        tvDate.setText(getString(R.string.cd_date_label) + ": " + DateFormatter.formatDateTime(c.getCreatedAt()));
        tvStatus.setText(getString(R.string.cd_status_label) + ": " + formattedStatus);

        if (!c.getAssignedToName().isEmpty()) {
            tvAssigned.setVisibility(View.VISIBLE);
            tvAssigned.setText(getString(R.string.cd_assigned_label) + ": " + c.getAssignedToName());
        } else {
            tvAssigned.setVisibility(View.GONE);
        }

        if (!c.getResolutionNote().isEmpty()) {
            tvNote.setVisibility(View.VISIBLE);
            tvNote.setText(getString(R.string.cd_note_label) + ": " + c.getResolutionNote());
        } else {
            tvNote.setVisibility(View.GONE);
        }

        renderPhoto(c.getImageUrl());
    }

    private void renderPhoto(@NonNull String imageUrl) {
        MaterialCardView photoCard = findViewById(R.id.cardCdPhoto);
        ImageView ivImage = findViewById(R.id.ivCdImage);
        if (imageUrl.isEmpty()) {
            photoCard.setVisibility(View.GONE);
            return;
        }
        File file = new File(imageUrl);
        if (file.exists()) {
            Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
            if (bitmap != null) {
                ivImage.setImageBitmap(bitmap);
                photoCard.setVisibility(View.VISIBLE);
                return;
            }
        }
        try {
            Uri uri = Uri.parse(imageUrl);
            ivImage.setImageURI(uri);
            photoCard.setVisibility(View.VISIBLE);
        } catch (Exception e) {
            photoCard.setVisibility(View.GONE);
        }
    }

    private void bindActionButtons(@NonNull Complaint c) {
        MaterialButton btnInProgress = findViewById(R.id.btnCdMarkInProgress);
        MaterialButton btnResolved = findViewById(R.id.btnCdMarkResolved);
        MaterialButton btnDelete = findViewById(R.id.btnCdDelete);

        boolean isAdmin = currentUser != null && currentUser.isAdmin();

        if (isAdmin && Complaint.STATUS_PENDING.equalsIgnoreCase(c.getStatus())) {
            btnInProgress.setVisibility(View.VISIBLE);
            btnInProgress.setOnClickListener(v -> updateStatus(
                    Complaint.STATUS_IN_PROGRESS, "Work started by maintenance team.",
                    getString(R.string.complaint_in_progress)));
        } else {
            btnInProgress.setVisibility(View.GONE);
        }

        if (isAdmin && c.isOpen()) {
            btnResolved.setVisibility(View.VISIBLE);
            btnResolved.setOnClickListener(v -> updateStatus(
                    Complaint.STATUS_RESOLVED, "Resolved by admin.",
                    getString(R.string.complaint_resolved)));
        } else {
            btnResolved.setVisibility(View.GONE);
        }

        if (ComplaintAccessPolicy.canDelete(currentUser, c)) {
            btnDelete.setVisibility(View.VISIBLE);
            btnDelete.setOnClickListener(v -> FixoraDialog.showConfirm(
                    this,
                    getString(R.string.cd_delete_confirm_title),
                    getString(R.string.cd_delete_confirm_body, c.getTitle()),
                    getString(R.string.action_delete),
                    getString(R.string.action_cancel),
                    true,
                    () -> {
                        ComplaintOperationResult<Boolean> del =
                                repository.deleteComplaint(currentUser, c.getId());
                        if (del.isSuccess()) {
                            finish();
                        } else {
                            Snackbar.make(root, del.getErrorMessage() != null
                                    ? del.getErrorMessage() : "Delete failed", Snackbar.LENGTH_LONG).show();
                        }
                    }));
        } else {
            btnDelete.setVisibility(View.GONE);
        }
    }

    private void updateStatus(String newStatus, String note, String successMsg) {
        ComplaintOperationResult<Complaint> res =
                repository.updateComplaintStatus(currentUser, complaint.getId(), newStatus, note);
        if (res.isSuccess()) {
            Snackbar.make(root, successMsg, Snackbar.LENGTH_SHORT).show();
            loadAndRender();
        } else {
            Snackbar.make(root, res.getErrorMessage() != null
                    ? res.getErrorMessage() : "Update failed", Snackbar.LENGTH_LONG).show();
        }
    }

    private int resolveCategoryIcon(@NonNull String categoryId) {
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
}
