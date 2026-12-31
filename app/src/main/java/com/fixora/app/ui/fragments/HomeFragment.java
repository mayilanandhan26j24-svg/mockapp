package com.fixora.app.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fixora.app.AdminDashboardActivity;
import com.fixora.app.MainActivity;
import com.fixora.app.R;
import com.fixora.app.data.BackendServiceFactory;
import com.fixora.app.database.ComplaintRepository;
import com.fixora.app.database.FixoraDatabaseHelper;
import com.fixora.app.models.Complaint;
import com.fixora.app.models.LearningMaterial;
import com.fixora.app.models.User;
import com.fixora.app.ui.components.EmptyStateHelper;

import java.util.List;

public class HomeFragment extends Fragment {

    private static final int MAX_RECENT_COMPLAINTS = 3;
    private static final int MAX_FEATURED_MATERIALS = 2;

    private FixoraDatabaseHelper dbHelper;
    private ComplaintRepository complaintRepository;
    private TextView tvStatTotal;
    private TextView tvStatOpen;
    private TextView tvStatResolved;
    private LinearLayout containerRecent;
    private LinearLayout containerMaterials;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper = FixoraDatabaseHelper.getInstance(requireContext());
        complaintRepository = new ComplaintRepository(dbHelper);

        tvStatTotal = view.findViewById(R.id.tvStatTotal);
        tvStatOpen = view.findViewById(R.id.tvStatOpen);
        tvStatResolved = view.findViewById(R.id.tvStatResolved);
        containerRecent = view.findViewById(R.id.containerRecentComplaints);
        containerMaterials = view.findViewById(R.id.containerLearningMaterials);

        view.findViewById(R.id.btnHomeLogout).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).confirmLogout();
            }
        });
        view.findViewById(R.id.btnQuickComplaint).setOnClickListener(v -> openQuickComplaint(view));
        view.findViewById(R.id.btnOpenLearn).setOnClickListener(v -> switchTab(R.id.nav_learn));
        view.findViewById(R.id.tvViewAllComplaints).setOnClickListener(v -> switchTab(R.id.nav_complaints));
        view.findViewById(R.id.cardHomeAdmin).setOnClickListener(
                v -> startActivity(new Intent(requireContext(), AdminDashboardActivity.class)));
        view.findViewById(R.id.tvViewAllGuides).setOnClickListener(v -> switchTab(R.id.nav_learn));

        refresh(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null) {
            refresh(getView());
        }
    }

    private void refresh(@NonNull View root) {
        User currentUser = BackendServiceFactory.getAuthService(requireContext()).getCurrentUser();
        bindHeader(root, currentUser);
        root.findViewById(R.id.cardHomeAdmin).setVisibility(
                currentUser != null && currentUser.isAdmin() ? View.VISIBLE : View.GONE);

        List<Complaint> complaints = currentUser != null
                ? complaintRepository.getComplaintsForUser(currentUser)
                : dbHelper.getAllComplaints();

        int open = 0;
        int resolved = 0;
        for (Complaint c : complaints) {
            if (c.isOpen()) open++;
            if (c.isResolved()) resolved++;
        }
        tvStatTotal.setText(String.valueOf(complaints.size()));
        tvStatOpen.setText(String.valueOf(open));
        tvStatResolved.setText(String.valueOf(resolved));

        containerRecent.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        if (complaints.isEmpty()) {
            View empty = inflater.inflate(R.layout.view_empty_state, containerRecent, false);
            EmptyStateHelper.bind(
                    empty,
                    R.drawable.ic_wrench,
                    getString(R.string.empty_complaints_title),
                    getString(R.string.empty_complaints_body),
                    getString(R.string.hero_cta),
                    () -> openQuickComplaint(root));
            containerRecent.addView(empty);
        } else {
            int count = Math.min(MAX_RECENT_COMPLAINTS, complaints.size());
            for (int i = 0; i < count; i++) {
                Complaint c = complaints.get(i);
                containerRecent.addView(DashboardUiHelper.createComplaintCard(
                        inflater, containerRecent, c,
                        v -> DashboardUiHelper.showComplaintDetail(
                                requireActivity(), complaintRepository, currentUser, c, root, () -> refresh(root))));
            }
        }

        containerMaterials.removeAllViews();
        List<LearningMaterial> materials = dbHelper.getFeaturedLearningMaterials();
        if (materials.isEmpty()) {
            materials = dbHelper.getAllLearningMaterials();
        }
        int mCount = Math.min(MAX_FEATURED_MATERIALS, materials.size());
        for (int i = 0; i < mCount; i++) {
            containerMaterials.addView(DashboardUiHelper.createMaterialCard(
                    requireActivity(), inflater, containerMaterials, dbHelper, currentUser,
                    materials.get(i), root, () -> refresh(root)));
        }
    }

    private void bindHeader(@NonNull View root, @Nullable User user) {
        TextView tvWelcome = root.findViewById(R.id.tvWelcomeMessage);
        TextView tvLocation = root.findViewById(R.id.tvUserLocation);
        if (user != null) {
            String firstName = user.getFullName().trim().split("\\s+")[0];
            tvWelcome.setText(getString(R.string.dashboard_welcome_user,
                    firstName.isEmpty() ? getString(R.string.app_name) : firstName));
            tvLocation.setText(user.isAdmin()
                    ? getString(R.string.dashboard_admin_badge)
                    : (user.getAddress().isEmpty() ? getString(R.string.location_label) : user.getAddress()));
        } else {
            tvWelcome.setText(R.string.dashboard_welcome_guest);
            tvLocation.setText(R.string.location_label);
        }
    }

    private void openQuickComplaint(@NonNull View root) {
        startActivity(new Intent(requireContext(), com.fixora.app.SubmitComplaintActivity.class));
    }

    private void switchTab(int tabId) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).switchToTab(tabId);
        }
    }
}
