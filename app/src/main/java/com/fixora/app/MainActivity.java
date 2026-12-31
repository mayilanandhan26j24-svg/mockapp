package com.fixora.app;

import android.app.Dialog;
import android.content.Intent;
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
import android.widget.ScrollView;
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
import com.fixora.app.data.contracts.AuthService;
import com.fixora.app.database.ComplaintAccessPolicy;
import com.fixora.app.database.ComplaintOperationResult;
import com.fixora.app.database.ComplaintRepository;
import com.fixora.app.database.FixoraDatabaseHelper;
import com.fixora.app.database.SampleDataSeeder;
import com.fixora.app.models.Category;
import com.fixora.app.models.Complaint;
import com.fixora.app.models.LearningMaterial;
import com.fixora.app.models.SavedMaterial;
import com.fixora.app.models.User;
import com.fixora.app.ui.components.EmptyStateHelper;
import com.fixora.app.ui.components.FixoraDialog;
import com.fixora.app.ui.components.TextFieldHelper;
import com.fixora.app.utils.DateFormatter;
import com.fixora.app.utils.InputValidator;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    private static final int MAX_RECENT_COMPLAINTS = 3;
    private static final int MAX_FEATURED_MATERIALS = 3;

    private AuthService authService;
    private FixoraDatabaseHelper dbHelper;
    private ComplaintRepository complaintRepository;
    private User currentUser;

    private View root;
    private ScrollView scrollView;
    private TextView tvStatTotal;
    private TextView tvStatOpen;
    private TextView tvStatResolved;
    private LinearLayout containerRecentComplaints;
    private LinearLayout containerLearningMaterials;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SampleDataSeeder.seedIfNeeded(this);
        authService = BackendServiceFactory.getAuthService(this);
        dbHelper = FixoraDatabaseHelper.getInstance(this);
        complaintRepository = new ComplaintRepository(dbHelper);
        currentUser = authService.getCurrentUser();

        scrollView = findViewById(R.id.dashboardScroll);
        tvStatTotal = findViewById(R.id.tvStatTotal);
        tvStatOpen = findViewById(R.id.tvStatOpen);
        tvStatResolved = findViewById(R.id.tvStatResolved);
        containerRecentComplaints = findViewById(R.id.containerRecentComplaints);
        containerLearningMaterials = findViewById(R.id.containerLearningMaterials);

        bindHeader();
        bindActions();
        refreshDashboard();
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentUser = authService.getCurrentUser();
        bindHeader();
        refreshDashboard();
    }

    private void bindHeader() {
        TextView tvWelcome = findViewById(R.id.tvWelcomeMessage);
        TextView tvLocation = findViewById(R.id.tvUserLocation);

        if (currentUser != null) {
            String firstName = currentUser.getFullName().trim().split("\\s+")[0];
            tvWelcome.setText(getString(R.string.dashboard_welcome_user,
                    firstName.isEmpty() ? getString(R.string.app_name) : firstName));
            if (currentUser.isAdmin()) {
                tvLocation.setText(R.string.dashboard_admin_badge);
            } else if (!currentUser.getAddress().isEmpty()) {
                tvLocation.setText(currentUser.getAddress());
            } else {
                tvLocation.setText(R.string.location_label);
            }
        } else {
            tvWelcome.setText(R.string.dashboard_welcome_guest);
            tvLocation.setText(R.string.location_label);
        }
    }

    private void bindActions() {
        findViewById(R.id.btnQuickComplaint).setOnClickListener(v -> showQuickComplaintDialog());
        findViewById(R.id.tvAddComplaintLink).setOnClickListener(v -> showQuickComplaintDialog());
        findViewById(R.id.btnScrollGuides).setOnClickListener(v -> {
            View guidesHeader = findViewById(R.id.tvLearningSection);
            scrollView.smoothScrollTo(0, guidesHeader.getTop());
        });
        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                scrollView.smoothScrollTo(0, 0);
            } else if (id == R.id.nav_services) {
                View guidesHeader = findViewById(R.id.tvLearningSection);
                scrollView.smoothScrollTo(0, guidesHeader.getTop());
            } else if (id == R.id.nav_bookings) {
                showQuickComplaintDialog();
            } else if (id == R.id.nav_profile) {
                confirmLogout();
            }
            return true;
        });
    }

    private void refreshDashboard() {
        List<Complaint> complaints = currentUser != null
                ? complaintRepository.getComplaintsForUser(currentUser)
                : dbHelper.getAllComplaints();

        int total = complaints.size();
        int open = 0;
        int resolved = 0;
        for (Complaint c : complaints) {
            if (c.isOpen()) open++;
            if (c.isResolved()) resolved++;
        }
        tvStatTotal.setText(String.valueOf(total));
        tvStatOpen.setText(String.valueOf(open));
        tvStatResolved.setText(String.valueOf(resolved));

        renderRecentComplaints(complaints);
        renderLearningMaterials();
    }

    private void renderRecentComplaints(@NonNull List<Complaint> complaints) {
        containerRecentComplaints.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        if (complaints.isEmpty()) {
            View empty = inflater.inflate(R.layout.view_empty_state, containerRecentComplaints, false);
            EmptyStateHelper.bind(
                    empty,
                    R.drawable.ic_wrench,
                    getString(R.string.empty_complaints_title),
                    getString(R.string.empty_complaints_body),
                    getString(R.string.hero_cta),
                    this::showQuickComplaintDialog);
            containerRecentComplaints.addView(empty);
            return;
        }

        int count = Math.min(MAX_RECENT_COMPLAINTS, complaints.size());
        for (int i = 0; i < count; i++) {
            Complaint c = complaints.get(i);
            View card = inflater.inflate(R.layout.item_complaint_card, containerRecentComplaints, false);

            ImageView ivIcon = card.findViewById(R.id.ivComplaintIcon);
            TextView tvTitle = card.findViewById(R.id.tvComplaintTitle);
            TextView tvMeta = card.findViewById(R.id.tvComplaintMeta);
            TextView tvTime = card.findViewById(R.id.tvComplaintTime);
            TextView tvStatus = card.findViewById(R.id.tvComplaintStatus);
            TextView tvPriority = card.findViewById(R.id.tvComplaintPriority);

            ivIcon.setImageResource(resolveCategoryIcon(c.getCategoryId()));
            tvTitle.setText(c.getTitle());
            tvMeta.setText(c.getCategoryName() + " · " + c.getLocation());
            tvTime.setText(DateFormatter.formatRelative(c.getCreatedAt()));
            tvStatus.setText(c.getStatus().replace('_', ' '));
            tvPriority.setText(c.getPriority());

            card.setOnClickListener(v -> showComplaintDetail(c));
            containerRecentComplaints.addView(card);
        }
    }

    private void renderLearningMaterials() {
        containerLearningMaterials.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        List<LearningMaterial> materials = dbHelper.getFeaturedLearningMaterials();
        if (materials.isEmpty()) {
            materials = dbHelper.getAllLearningMaterials();
        }
        int count = Math.min(MAX_FEATURED_MATERIALS, materials.size());
        String userId = currentUser != null ? currentUser.getId() : "";

        for (int i = 0; i < count; i++) {
            LearningMaterial m = materials.get(i);
            View card = inflater.inflate(R.layout.item_material_card, containerLearningMaterials, false);

            TextView tvType = card.findViewById(R.id.tvMaterialType);
            TextView tvTitle = card.findViewById(R.id.tvMaterialTitle);
            TextView tvSummary = card.findViewById(R.id.tvMaterialSummary);
            TextView tvMeta = card.findViewById(R.id.tvMaterialMeta);
            ImageView ivBookmark = card.findViewById(R.id.ivBookmarkIcon);
            View btnBookmark = card.findViewById(R.id.btnBookmarkMaterial);

            tvType.setText(m.getMaterialType());
            tvTitle.setText(m.getTitle());
            tvSummary.setText(m.getSummary());
            tvMeta.setText(m.getCategoryName() + " · " + m.getFormattedReadTime());

            boolean saved = !userId.isEmpty() && dbHelper.isMaterialSaved(userId, m.getId());
            ivBookmark.setImageTintList(ContextCompat.getColorStateList(
                    this, saved ? R.color.brand_primary : R.color.text_hint));

            btnBookmark.setOnClickListener(v -> toggleBookmark(m));
            card.setOnClickListener(v -> {
                dbHelper.incrementMaterialViewCount(m.getId());
                FixoraDialog.showInfo(
                        this,
                        m.getTitle(),
                        m.getContent(),
                        getString(R.string.action_ok),
                        null);
            });
            containerLearningMaterials.addView(card);
        }
    }

    private void toggleBookmark(@NonNull LearningMaterial material) {
        if (currentUser == null) {
            Snackbar.make(root, getString(R.string.login_subtitle), Snackbar.LENGTH_SHORT).show();
            return;
        }
        String userId = currentUser.getId();
        if (dbHelper.isMaterialSaved(userId, material.getId())) {
            dbHelper.removeSavedMaterial(userId, material.getId());
            Snackbar.make(root, R.string.bookmark_removed, Snackbar.LENGTH_SHORT).show();
        } else {
            String id = "sav_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
            dbHelper.saveMaterial(new SavedMaterial(id, userId, material, ""));
            Snackbar.make(root, R.string.bookmark_saved, Snackbar.LENGTH_SHORT).show();
        }
        renderLearningMaterials();
    }

    private void showComplaintDetail(@NonNull Complaint complaint) {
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
                    this,
                    complaint.getTitle(),
                    details.toString(),
                    getString(R.string.action_mark_resolved),
                    getString(R.string.action_ok),
                    false,
                    () -> {
                        ComplaintOperationResult<Complaint> res = complaintRepository.updateComplaintStatus(
                                currentUser, complaint.getId(), Complaint.STATUS_RESOLVED, "Resolved by admin.");
                        Snackbar.make(root, res.isSuccess()
                                ? getString(R.string.complaint_resolved)
                                : res.getErrorMessage(), Snackbar.LENGTH_SHORT).show();
                        refreshDashboard();
                    });
        } else if (ComplaintAccessPolicy.canDelete(currentUser, complaint)) {
            FixoraDialog.showConfirm(
                    this,
                    complaint.getTitle(),
                    details.toString(),
                    getString(R.string.action_delete),
                    getString(R.string.action_ok),
                    true,
                    () -> {
                        ComplaintOperationResult<Boolean> res =
                                complaintRepository.deleteComplaint(currentUser, complaint.getId());
                        Snackbar.make(root, res.isSuccess()
                                ? getString(R.string.complaint_deleted)
                                : res.getErrorMessage(), Snackbar.LENGTH_SHORT).show();
                        refreshDashboard();
                    });
        } else {
            FixoraDialog.showInfo(this, complaint.getTitle(), details.toString(),
                    getString(R.string.action_ok), null);
        }
    }

    private void showQuickComplaintDialog() {
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            return;
        }
        List<Category> categories = dbHelper.getAllCategories();
        if (categories.isEmpty()) {
            return;
        }

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View content = LayoutInflater.from(this).inflate(R.layout.dialog_quick_complaint, null);

        Spinner spCategory = content.findViewById(R.id.spQcCategory);
        Spinner spPriority = content.findViewById(R.id.spQcPriority);
        TextInputLayout tilTitle = content.findViewById(R.id.tilQcTitle);
        TextInputLayout tilLocation = content.findViewById(R.id.tilQcLocation);
        TextInputLayout tilDesc = content.findViewById(R.id.tilQcDesc);

        List<String> categoryNames = new ArrayList<>();
        for (Category c : categories) {
            categoryNames.add(c.getName());
        }
        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categoryNames));

        String[] priorities = {
                Complaint.PRIORITY_LOW,
                Complaint.PRIORITY_MEDIUM,
                Complaint.PRIORITY_HIGH,
                Complaint.PRIORITY_URGENT
        };
        spPriority.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, priorities));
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

            ComplaintOperationResult<Complaint> result = complaintRepository.addComplaint(
                    currentUser, selectedCat.getId(), title, desc, location, selectedPriority, null);

            if (result.isSuccess()) {
                dialog.dismiss();
                refreshDashboard();
                FixoraDialog.showSuccess(
                        this,
                        getString(R.string.qc_success_title),
                        getString(R.string.qc_success_body, title),
                        getString(R.string.action_ok),
                        null);
            } else {
                Snackbar.make(root, result.getErrorMessage() != null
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

    private void confirmLogout() {
        String label = currentUser != null ? currentUser.getEmail() : "guest";
        FixoraDialog.showConfirm(
                this,
                getString(R.string.logout_title),
                getString(R.string.logout_body, label),
                getString(R.string.action_sign_out),
                getString(R.string.action_cancel),
                true,
                () -> {
                    authService.signOut();
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                });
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
