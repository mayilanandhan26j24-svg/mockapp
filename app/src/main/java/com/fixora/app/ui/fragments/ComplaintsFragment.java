package com.fixora.app.ui.fragments;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fixora.app.R;
import com.fixora.app.SubmitComplaintActivity;
import com.fixora.app.data.BackendServiceFactory;
import com.fixora.app.database.ComplaintRepository;
import com.fixora.app.database.FixoraDatabaseHelper;
import com.fixora.app.models.Category;
import com.fixora.app.models.Complaint;
import com.fixora.app.models.User;
import com.fixora.app.ui.components.EmptyStateHelper;
import com.fixora.app.utils.ComplaintFilterHelper;
import com.fixora.app.utils.DateFormatter;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ComplaintsFragment extends Fragment {

    private static final int DATE_POS_ANY = 0;
    private static final int DATE_POS_TODAY = 1;
    private static final int DATE_POS_7_DAYS = 2;
    private static final int DATE_POS_30_DAYS = 3;
    private static final int DATE_POS_PICK = 4;

    private FixoraDatabaseHelper dbHelper;
    private ComplaintRepository complaintRepository;
    private LinearLayout containerComplaints;
    private TextView tvCount;
    private TextView tvDateBadge;
    private TextView tvClear;
    private Spinner spCategory;
    private Spinner spDate;
    private ChipGroup chipGroupStatus;

    private final List<Category> categories = new ArrayList<>();
    private String selectedStatus = "";
    private String selectedCategoryId = "";
    private String selectedDateFilter = ComplaintFilterHelper.DATE_ANY;
    private long specificDateMillis = 0L;
    private boolean suppressSpinnerCallbacks = false;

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
        tvCount = view.findViewById(R.id.tvComplaintsCount);
        tvDateBadge = view.findViewById(R.id.tvSelectedDateBadge);
        tvClear = view.findViewById(R.id.tvClearFilters);
        spCategory = view.findViewById(R.id.spFilterCategory);
        spDate = view.findViewById(R.id.spFilterDate);
        chipGroupStatus = view.findViewById(R.id.chipGroupComplaintFilter);

        view.findViewById(R.id.btnNewComplaint).setOnClickListener(
                v -> startActivity(new Intent(requireContext(), SubmitComplaintActivity.class)));
        tvClear.setOnClickListener(v -> resetFilters(view));

        setupCategoryFilter(view);
        setupDateFilter(view);
        setupStatusFilter(view);
        refresh(view);
    }

    private void setupCategoryFilter(@NonNull View root) {
        categories.clear();
        categories.addAll(dbHelper.getAllCategories());
        List<String> labels = new ArrayList<>();
        labels.add(getString(R.string.filter_all_categories));
        for (Category c : categories) {
            labels.add(c.getName());
        }
        spCategory.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_dropdown_item, labels));
        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                if (suppressSpinnerCallbacks) return;
                selectedCategoryId = position == 0 ? "" : categories.get(position - 1).getId();
                refresh(root);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupDateFilter(@NonNull View root) {
        String[] labels = {
                getString(R.string.filter_any_date),
                getString(R.string.filter_today),
                getString(R.string.filter_last_7_days),
                getString(R.string.filter_last_30_days),
                getString(R.string.filter_pick_date)
        };
        spDate.setAdapter(new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_dropdown_item, labels));
        spDate.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                if (suppressSpinnerCallbacks) return;
                if (position == DATE_POS_TODAY) {
                    selectedDateFilter = ComplaintFilterHelper.DATE_TODAY;
                    specificDateMillis = 0L;
                    refresh(root);
                } else if (position == DATE_POS_7_DAYS) {
                    selectedDateFilter = ComplaintFilterHelper.DATE_LAST_7_DAYS;
                    specificDateMillis = 0L;
                    refresh(root);
                } else if (position == DATE_POS_30_DAYS) {
                    selectedDateFilter = ComplaintFilterHelper.DATE_LAST_30_DAYS;
                    specificDateMillis = 0L;
                    refresh(root);
                } else if (position == DATE_POS_PICK) {
                    showDatePicker(root);
                } else {
                    selectedDateFilter = ComplaintFilterHelper.DATE_ANY;
                    specificDateMillis = 0L;
                    refresh(root);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupStatusFilter(@NonNull View root) {
        chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = checkedIds.isEmpty() ? R.id.chipAll : checkedIds.get(0);
            if (checkedId == R.id.chipPending) {
                selectedStatus = Complaint.STATUS_PENDING;
            } else if (checkedId == R.id.chipInProgress) {
                selectedStatus = Complaint.STATUS_IN_PROGRESS;
            } else if (checkedId == R.id.chipResolved) {
                selectedStatus = Complaint.STATUS_RESOLVED;
            } else if (checkedId == R.id.chipRejected) {
                selectedStatus = Complaint.STATUS_REJECTED;
            } else {
                selectedStatus = "";
            }
            refresh(root);
        });
    }

    private void showDatePicker(@NonNull View root) {
        Calendar cal = Calendar.getInstance();
        if (specificDateMillis > 0L) {
            cal.setTimeInMillis(specificDateMillis);
        }
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(year, month, dayOfMonth, 12, 0, 0);
                    specificDateMillis = chosen.getTimeInMillis();
                    selectedDateFilter = ComplaintFilterHelper.DATE_SPECIFIC;
                    refresh(root);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));
        dialog.setOnCancelListener(d -> {
            if (specificDateMillis == 0L) {
                suppressSpinnerCallbacks = true;
                spDate.setSelection(DATE_POS_ANY);
                suppressSpinnerCallbacks = false;
                selectedDateFilter = ComplaintFilterHelper.DATE_ANY;
                refresh(root);
            }
        });
        dialog.show();
    }

    private void resetFilters(@NonNull View root) {
        selectedStatus = "";
        selectedCategoryId = "";
        selectedDateFilter = ComplaintFilterHelper.DATE_ANY;
        specificDateMillis = 0L;

        suppressSpinnerCallbacks = true;
        spCategory.setSelection(0);
        spDate.setSelection(DATE_POS_ANY);
        suppressSpinnerCallbacks = false;
        chipGroupStatus.check(R.id.chipAll);
        refresh(root);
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
        List<Complaint> all = currentUser != null
                ? complaintRepository.getComplaintsForUser(currentUser)
                : dbHelper.getAllComplaints();

        List<Complaint> filtered = ComplaintFilterHelper.filter(
                all, selectedStatus, selectedCategoryId, selectedDateFilter,
                specificDateMillis, System.currentTimeMillis());

        tvCount.setText(filtered.size() == 1
                ? getString(R.string.complaints_count_one)
                : getString(R.string.complaints_count_format, filtered.size()));

        boolean hasActiveFilter = !selectedStatus.isEmpty()
                || !selectedCategoryId.isEmpty()
                || !ComplaintFilterHelper.DATE_ANY.equals(selectedDateFilter);
        tvClear.setVisibility(hasActiveFilter ? View.VISIBLE : View.GONE);

        if (ComplaintFilterHelper.DATE_SPECIFIC.equals(selectedDateFilter) && specificDateMillis > 0L) {
            tvDateBadge.setVisibility(View.VISIBLE);
            tvDateBadge.setText(DateFormatter.formatDate(specificDateMillis));
        } else {
            tvDateBadge.setVisibility(View.GONE);
        }

        containerComplaints.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        if (filtered.isEmpty()) {
            View empty = inflater.inflate(R.layout.view_empty_state, containerComplaints, false);
            EmptyStateHelper.bind(
                    empty,
                    hasActiveFilter ? R.drawable.ic_filter : R.drawable.ic_wrench,
                    getString(hasActiveFilter ? R.string.empty_filtered_title : R.string.empty_complaints_title),
                    getString(hasActiveFilter ? R.string.empty_filtered_body : R.string.empty_complaints_body),
                    getString(hasActiveFilter ? R.string.filter_clear : R.string.hero_cta),
                    () -> {
                        if (hasActiveFilter) {
                            resetFilters(root);
                        } else {
                            startActivity(new Intent(requireContext(), SubmitComplaintActivity.class));
                        }
                    });
            containerComplaints.addView(empty);
            return;
        }

        for (Complaint c : filtered) {
            containerComplaints.addView(DashboardUiHelper.createComplaintCard(
                    inflater, containerComplaints, c,
                    v -> DashboardUiHelper.showComplaintDetail(
                            requireActivity(), complaintRepository, currentUser, c, root, () -> refresh(root))));
        }
    }
}
