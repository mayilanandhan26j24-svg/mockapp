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
import java.util.Locale;

public class LearnFragment extends Fragment {

    private static final String TOPIC_ALL = "ALL";
    private static final String TOPIC_COMPLAINTS = "COMPLAINTS";
    private static final String TOPIC_MAINTENANCE = "MAINTENANCE";
    private static final String TOPIC_SAFETY = "SAFETY";
    private static final String TOPIC_RIGHTS = "RIGHTS";
    private static final String TOPIC_SAVED = "SAVED";

    private FixoraDatabaseHelper dbHelper;
    private LinearLayout containerMaterials;
    private TextInputEditText etSearch;
    private String selectedTopic = TOPIC_ALL;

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
            int id = checkedIds.isEmpty() ? R.id.chipLearnAll : checkedIds.get(0);
            if (id == R.id.chipLearnComplaints) selectedTopic = TOPIC_COMPLAINTS;
            else if (id == R.id.chipLearnMaintenance) selectedTopic = TOPIC_MAINTENANCE;
            else if (id == R.id.chipLearnSafety) selectedTopic = TOPIC_SAFETY;
            else if (id == R.id.chipLearnRights) selectedTopic = TOPIC_RIGHTS;
            else if (id == R.id.chipLearnSaved) selectedTopic = TOPIC_SAVED;
            else selectedTopic = TOPIC_ALL;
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

        List<LearningMaterial> source;
        if (TOPIC_SAVED.equals(selectedTopic)) {
            source = new ArrayList<>();
            if (currentUser != null) {
                List<SavedMaterial> savedList = dbHelper.getSavedMaterialsByUser(currentUser.getId());
                for (SavedMaterial sm : savedList) {
                    LearningMaterial m = dbHelper.getLearningMaterialById(sm.getMaterialId());
                    if (m != null) {
                        source.add(m);
                    }
                }
            }
        } else {
            source = query.isEmpty()
                    ? dbHelper.getAllLearningMaterials()
                    : dbHelper.searchLearningMaterials(query);
        }

        List<LearningMaterial> filtered = new ArrayList<>();
        for (LearningMaterial m : source) {
            if (matchesQuery(m, query) && matchesTopic(m, selectedTopic)) {
                filtered.add(m);
            }
        }

        containerMaterials.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());
        if (filtered.isEmpty()) {
            boolean savedTab = TOPIC_SAVED.equals(selectedTopic);
            View empty = inflater.inflate(R.layout.view_empty_state, containerMaterials, false);
            EmptyStateHelper.bind(
                    empty,
                    savedTab ? R.drawable.ic_star : R.drawable.ic_learn,
                    savedTab ? getString(R.string.empty_saved_title) : getString(R.string.empty_title_default),
                    savedTab ? getString(R.string.empty_saved_body) : getString(R.string.empty_message_default),
                    null,
                    null);
            containerMaterials.addView(empty);
            return;
        }

        for (LearningMaterial m : filtered) {
            containerMaterials.addView(DashboardUiHelper.createMaterialCard(
                    requireActivity(), inflater, containerMaterials, dbHelper, currentUser,
                    m, root, () -> refresh(root)));
        }
    }

    private boolean matchesTopic(@NonNull LearningMaterial m, @NonNull String topic) {
        if (TOPIC_ALL.equals(topic) || TOPIC_SAVED.equals(topic)) {
            return true;
        }
        String text = (m.getTitle() + " " + m.getCategoryName() + " " + m.getSummary())
                .toLowerCase(Locale.ROOT);
        switch (topic) {
            case TOPIC_COMPLAINTS:
                return text.contains("complaint") || text.contains("ticket") || text.contains("report");
            case TOPIC_MAINTENANCE:
                return text.contains("leak") || text.contains("ac") || text.contains("drain")
                        || text.contains("seepage") || text.contains("maintenance") || text.contains("breaker");
            case TOPIC_SAFETY:
                return text.contains("safety") || text.contains("fire") || text.contains("emergency")
                        || text.contains("electrical") || text.contains("breaker");
            case TOPIC_RIGHTS:
                return text.contains("right") || text.contains("billing") || text.contains("responsibilit")
                        || text.contains("escalation");
            default:
                return true;
        }
    }

    private boolean matchesQuery(@NonNull LearningMaterial material, @NonNull String query) {
        if (query.isEmpty()) {
            return true;
        }
        String lower = query.toLowerCase(Locale.ROOT);
        return material.getTitle().toLowerCase(Locale.ROOT).contains(lower)
                || material.getSummary().toLowerCase(Locale.ROOT).contains(lower)
                || material.getCategoryName().toLowerCase(Locale.ROOT).contains(lower);
    }
}
