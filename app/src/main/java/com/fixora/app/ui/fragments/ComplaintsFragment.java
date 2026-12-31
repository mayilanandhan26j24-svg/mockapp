package com.fixora.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fixora.app.R;
import com.fixora.app.data.BackendServiceFactory;
import com.fixora.app.database.ComplaintRepository;
import com.fixora.app.database.FixoraDatabaseHelper;
import com.fixora.app.models.Complaint;
import com.fixora.app.models.User;
import com.fixora.app.ui.components.EmptyStateHelper;
import com.google.android.material.chip.ChipGroup;

import java.util.List;

public class ComplaintsFragment extends Fragment {

    private FixoraDatabaseHelper dbHelper;
    private ComplaintRepository complaintRepository;
    private LinearLayout containerComplaints;
    private String selectedStatus = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_complaints, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper = FixoraDatabaseHelper.getInstance(requireContext());
        complaintRepository = new ComplaintRepository(dbHelper);
        containerComplaints = view.findViewById(R.id.containerAllComplaints);

        view.findViewById(R.id.btnNewComplaint).setOnClickListener(v -> {
            User currentUser = BackendServiceFactory.getAuthService(requireContext()).getCurrentUser();
            DashboardUiHelper.showQuickComplaintDialog(
                    requireActivity(), dbHelper, complaintRepository, currentUser, view, () -> refresh(view));
        });

        ChipGroup chipGroup = view.findViewById(R.id.chipGroupComplaintFilter);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = checkedIds.isEmpty() ? R.id.chipAll : checkedIds.get(0);
            if (checkedId == R.id.chipPending) {
                selectedStatus = Complaint.STATUS_PENDING;
            } else if (checkedId == R.id.chipInProgress) {
                selectedStatus = Complaint.STATUS_IN_PROGRESS;
            } else if (checkedId == R.id.chipResolved) {
                selectedStatus = Complaint.STATUS_RESOLVED;
            } else {
                selectedStatus = "";
            }
            refresh(view);
        });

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
        List<Complaint> complaints;
        if (selectedStatus.isEmpty()) {
            complaints = currentUser != null
                    ? complaintRepository.getComplaintsForUser(currentUser)
                    : dbHelper.getAllComplaints();
        } else {
            complaints = currentUser != null
                    ? complaintRepository.getComplaintsByStatus(currentUser, selectedStatus)
                    : dbHelper.getComplaintsByStatus(selectedStatus);
        }

        containerComplaints.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        if (complaints.isEmpty()) {
            View empty = inflater.inflate(R.layout.view_empty_state, containerComplaints, false);
            EmptyStateHelper.bind(
                    empty,
                    R.drawable.ic_wrench,
                    getString(R.string.empty_complaints_title),
                    getString(R.string.empty_complaints_body),
                    getString(R.string.hero_cta),
                    () -> DashboardUiHelper.showQuickComplaintDialog(
                            requireActivity(), dbHelper, complaintRepository, currentUser, root, () -> refresh(root)));
            containerComplaints.addView(empty);
            return;
        }

        for (Complaint c : complaints) {
            containerComplaints.addView(DashboardUiHelper.createComplaintCard(
                    inflater, containerComplaints, c,
                    v -> DashboardUiHelper.showComplaintDetail(
                            requireActivity(), complaintRepository, currentUser, c, root, () -> refresh(root))));
        }
    }
}
