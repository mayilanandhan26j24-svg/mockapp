package com.fixora.app.ui.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fixora.app.R;
import com.fixora.app.data.BackendServiceFactory;
import com.fixora.app.database.FixoraDatabaseHelper;
import com.fixora.app.models.LearningMaterial;
import com.fixora.app.models.SavedMaterial;
import com.fixora.app.models.User;
import com.fixora.app.ui.components.EmptyStateHelper;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class LearnFragment extends Fragment {

    private FixoraDatabaseHelper dbHelper;
    private LinearLayout containerMaterials;
    private TextInputEditText etSearch;
    private boolean showSavedOnly = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_learn, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper = FixoraDatabaseHelper.getInstance(requireContext());
        containerMaterials = view.findViewById(R.id.containerLearnMaterials);
        etSearch = view.findViewById(R.id.etLearnSearch);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                refresh(view);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        ChipGroup chipGroup = view.findViewById(R.id.chipGroupLearnFilter);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            showSavedOnly = !checkedIds.isEmpty() && checkedIds.get(0) == R.id.chipLearnSaved;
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
        String query = etSearch.getText() != null ? etSearch.getText().toString().trim() : "";

        List<LearningMaterial> materials = new ArrayList<>();
        if (showSavedOnly) {
            if (currentUser != null) {
                List<SavedMaterial> savedList = dbHelper.getSavedMaterialsByUser(currentUser.getId());
                for (SavedMaterial sm : savedList) {
                    LearningMaterial m = dbHelper.getLearningMaterialById(sm.getMaterialId());
                    if (m != null && matchesQuery(m, query)) {
                        materials.add(m);
                    }
                }
            }
        } else {
            materials = query.isEmpty()
                    ? dbHelper.getAllLearningMaterials()
                    : dbHelper.searchLearningMaterials(query);
        }

        containerMaterials.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        if (materials.isEmpty()) {
            View empty = inflater.inflate(R.layout.view_empty_state, containerMaterials, false);
            EmptyStateHelper.bind(
                    empty,
                    showSavedOnly ? R.drawable.ic_star : R.drawable.ic_learn,
                    showSavedOnly ? getString(R.string.empty_saved_title) : getString(R.string.empty_title_default),
                    showSavedOnly ? getString(R.string.empty_saved_body) : getString(R.string.empty_message_default),
                    null,
                    null);
            containerMaterials.addView(empty);
            return;
        }

        for (LearningMaterial m : materials) {
            containerMaterials.addView(DashboardUiHelper.createMaterialCard(
                    requireActivity(), inflater, containerMaterials, dbHelper, currentUser,
                    m, root, () -> refresh(root)));
        }
    }

    private boolean matchesQuery(@NonNull LearningMaterial material, @NonNull String query) {
        if (query.isEmpty()) {
            return true;
        }
        String lower = query.toLowerCase();
        return material.getTitle().toLowerCase().contains(lower)
                || material.getSummary().toLowerCase().contains(lower)
                || material.getCategoryName().toLowerCase().contains(lower);
    }
}
