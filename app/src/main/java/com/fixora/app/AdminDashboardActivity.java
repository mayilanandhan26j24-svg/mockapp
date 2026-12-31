package com.fixora.app;

import android.app.Dialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fixora.app.data.BackendServiceFactory;
import com.fixora.app.database.ComplaintAccessPolicy;
import com.fixora.app.database.ComplaintOperationResult;
import com.fixora.app.database.ComplaintRepository;
import com.fixora.app.database.FixoraDatabaseHelper;
import com.fixora.app.models.Complaint;
import com.fixora.app.models.User;
import com.fixora.app.ui.components.EmptyStateHelper;
import com.fixora.app.ui.components.FixoraDialog;
import com.fixora.app.ui.components.TextFieldHelper;
import com.fixora.app.utils.ComplaintStatusHelper;
import com.fixora.app.utils.DateFormatter;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminDashboardActivity extends AppCompatActivity {

    private static final String[] STATUSES = {
            Complaint.STATUS_PENDING,
            Complaint.STATUS_IN_PROGRESS,
            Complaint.STATUS_RESOLVED,
            Complaint.STATUS_REJECTED
    };

    private FixoraDatabaseHelper dbHelper;
    private ComplaintRepository repository;
    private User currentUser;

    private View root;
    private LinearLayout containerComplaints;
    private TextView tvStatAll;
    private TextView tvStatPending;
    private TextView tvStatProgress;
    private TextView tvStatResolved;
    private String selectedStatus = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_dashboard);

        root = findViewById(R.id.adminRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        currentUser = BackendServiceFactory.getAuthService(this).getCurrentUser();
        if (!ComplaintAccessPolicy.canChangeStatus(currentUser)) {
            FixoraDialog.showError(
                    this,
                    getString(R.string.admin_access_denied_title),
                    getString(R.string.admin_access_denied_body),
                    getString(R.string.action_ok),
                    this::finish);
            return;
        }

        dbHelper = FixoraDatabaseHelper.getInstance(this);
        repository = new ComplaintRepository(dbHelper);

        containerComplaints = findViewById(R.id.containerAdminComplaints);
        tvStatAll = findViewById(R.id.tvAdminStatAll);
        tvStatPending = findViewById(R.id.tvAdminStatPending);
        tvStatProgress = findViewById(R.id.tvAdminStatProgress);
        tvStatResolved = findViewById(R.id.tvAdminStatResolved);

        findViewById(R.id.btnAdminBack).setOnClickListener(v -> finish());

        ChipGroup chipGroup = findViewById(R.id.chipGroupAdminFilter);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = checkedIds.isEmpty() ? R.id.chipAdminAll : checkedIds.get(0);
            if (checkedId == R.id.chipAdminPending) selectedStatus = Complaint.STATUS_PENDING;
            else if (checkedId == R.id.chipAdminProgress) selectedStatus = Complaint.STATUS_IN_PROGRESS;
            else if (checkedId == R.id.chipAdminResolved) selectedStatus = Complaint.STATUS_RESOLVED;
            else if (checkedId == R.id.chipAdminRejected) selectedStatus = Complaint.STATUS_REJECTED;
            else selectedStatus = "";
            refresh();
        });

        refresh();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (ComplaintAccessPolicy.canChangeStatus(currentUser) && repository != null) {
            refresh();
        }
    }

    private void refresh() {
        List<Complaint> all = repository.getComplaintsForUser(currentUser);
        int pending = 0;
        int inProgress = 0;
        int resolved = 0;
        for (Complaint c : all) {
            if (Complaint.STATUS_PENDING.equalsIgnoreCase(c.getStatus())) pending++;
            else if (Complaint.STATUS_IN_PROGRESS.equalsIgnoreCase(c.getStatus())) inProgress++;
            else if (Complaint.STATUS_RESOLVED.equalsIgnoreCase(c.getStatus())) resolved++;
        }
        tvStatAll.setText(String.valueOf(all.size()));
        tvStatPending.setText(String.valueOf(pending));
        tvStatProgress.setText(String.valueOf(inProgress));
        tvStatResolved.setText(String.valueOf(resolved));

        List<Complaint> filtered = new ArrayList<>();
        for (Complaint c : all) {
            if (selectedStatus.isEmpty() || selectedStatus.equalsIgnoreCase(c.getStatus())) {
                filtered.add(c);
            }
        }

        containerComplaints.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        if (filtered.isEmpty()) {
            View empty = inflater.inflate(R.layout.view_empty_state, containerComplaints, false);
            EmptyStateHelper.bind(
                    empty,
                    R.drawable.ic_shield,
                    getString(R.string.empty_filtered_title),
                    getString(R.string.empty_filtered_body),
                    null,
                    null);
            containerComplaints.addView(empty);
            return;
        }

        for (Complaint c : filtered) {
            View card = inflater.inflate(R.layout.item_complaint_card, containerComplaints, false);
            ImageView ivIcon = card.findViewById(R.id.ivComplaintIcon);
            TextView tvTitle = card.findViewById(R.id.tvComplaintTitle);
            TextView tvMeta = card.findViewById(R.id.tvComplaintMeta);
            TextView tvTime = card.findViewById(R.id.tvComplaintTime);
            TextView tvStatus = card.findViewById(R.id.tvComplaintStatus);
            TextView tvPriority = card.findViewById(R.id.tvComplaintPriority);

            ivIcon.setImageResource(resolveCategoryIcon(c.getCategoryId()));
            tvTitle.setText(c.getTitle());

            String resident = c.getUserName().isEmpty() ? "Resident" : c.getUserName();
            String assigned = c.getAssignedToName().isEmpty()
                    ? getString(R.string.admin_unassigned)
                    : c.getAssignedToName();
            tvMeta.setText(getString(R.string.admin_resident_prefix, resident)
                    + " · " + c.getLocation());
            tvTime.setText(getString(R.string.admin_assigned_prefix, assigned)
                    + " · " + DateFormatter.formatRelative(c.getUpdatedAt()));

            tvStatus.setText(ComplaintStatusHelper.getDisplayLabel(c.getStatus()));
            tvStatus.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(this, ComplaintStatusHelper.getBadgeBackgroundRes(c.getStatus()))));
            tvStatus.setTextColor(ContextCompat.getColor(
                    this, ComplaintStatusHelper.getBadgeTextRes(c.getStatus())));
            tvPriority.setText(c.getPriority());

            card.setOnClickListener(v -> showManageDialog(c));
            containerComplaints.addView(card);
        }
    }

    private void showManageDialog(@NonNull Complaint complaint) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View content = LayoutInflater.from(this).inflate(R.layout.dialog_admin_manage_complaint, null);

        TextView tvTitle = content.findViewById(R.id.tvAdminDlgTitle);
        TextView tvSubtitle = content.findViewById(R.id.tvAdminDlgSubtitle);
        Spinner spAssign = content.findViewById(R.id.spAdminAssign);
        Spinner spStatus = content.findViewById(R.id.spAdminStatus);
        TextInputLayout tilResponse = content.findViewById(R.id.tilAdminResponse);

        tvTitle.setText(complaint.getTitle());
        tvSubtitle.setText(complaint.getCategoryName() + " · " + complaint.getLocation());

        // Populate assignees (prioritizing TECHNICIAN & ADMIN)
        List<User> allUsers = dbHelper.getAllUsers();
        List<User> staff = new ArrayList<>();
        for (User u : allUsers) {
            if (u.isTechnician() || u.isAdmin()) {
                staff.add(u);
            }
        }
        List<String> assigneeLabels = new ArrayList<>();
        assigneeLabels.add(getString(R.string.admin_unassigned));
        int selectedAssigneeIdx = 0;
        for (int i = 0; i < staff.size(); i++) {
            User u = staff.get(i);
            assigneeLabels.add(u.getFullName() + " (" + u.getRole() + ")");
            if (u.getId().equals(complaint.getAssignedToId())) {
                selectedAssigneeIdx = i + 1;
            }
        }
        spAssign.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, assigneeLabels));
        spAssign.setSelection(selectedAssigneeIdx);

        // Status dropdown
        String[] statusLabels = new String[STATUSES.length];
        int selectedStatusIdx = 0;
        for (int i = 0; i < STATUSES.length; i++) {
            statusLabels[i] = ComplaintStatusHelper.getDisplayLabel(STATUSES[i]);
            if (STATUSES[i].equalsIgnoreCase(complaint.getStatus())) {
                selectedStatusIdx = i;
            }
        }
        spStatus.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, statusLabels));
        spStatus.setSelection(selectedStatusIdx);

        if (tilResponse.getEditText() != null && !complaint.getResolutionNote().isEmpty()) {
            tilResponse.getEditText().setText(complaint.getResolutionNote());
        }

        content.findViewById(R.id.btnAdminCancel).setOnClickListener(v -> dialog.dismiss());
        content.findViewById(R.id.btnAdminViewDetails).setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(this, ComplaintDetailsActivity.class);
            intent.putExtra(ComplaintDetailsActivity.EXTRA_COMPLAINT_ID, complaint.getId());
            startActivity(intent);
        });
        content.findViewById(R.id.btnAdminSave).setOnClickListener(v -> {
            int assignPos = spAssign.getSelectedItemPosition();
            String assigneeId = assignPos == 0 ? "" : staff.get(assignPos - 1).getId();
            String assigneeName = assignPos == 0 ? "" : staff.get(assignPos - 1).getFullName();
            String newStatus = STATUSES[spStatus.getSelectedItemPosition()];
            String response = TextFieldHelper.getText(tilResponse);

            ComplaintOperationResult<Complaint> res = repository.assignAndRespond(
                    currentUser, complaint.getId(), assigneeId, assigneeName, newStatus, response);
            dialog.dismiss();
            if (res.isSuccess()) {
                Snackbar.make(root, R.string.admin_update_success, Snackbar.LENGTH_SHORT).show();
                refresh();
            } else {
                Snackbar.make(root, res.getErrorMessage() != null
                        ? res.getErrorMessage() : "Update failed", Snackbar.LENGTH_LONG).show();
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
