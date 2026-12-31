package com.fixora.app.ui.fragments;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fixora.app.AdminDashboardActivity;
import com.fixora.app.MainActivity;
import com.fixora.app.R;
import com.fixora.app.data.BackendServiceFactory;
import com.fixora.app.data.FirebaseConfigHelper;
import com.fixora.app.database.ComplaintRepository;
import com.fixora.app.database.FixoraDatabaseHelper;
import com.fixora.app.models.User;
import com.fixora.app.ui.components.TextFieldHelper;
import com.fixora.app.utils.InputValidator;
import com.fixora.app.utils.SessionManager;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;

public class ProfileFragment extends Fragment {

    private FixoraDatabaseHelper dbHelper;
    private ComplaintRepository complaintRepository;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper = FixoraDatabaseHelper.getInstance(requireContext());
        complaintRepository = new ComplaintRepository(dbHelper);
        sessionManager = new SessionManager(requireContext());

        view.findViewById(R.id.btnOpenAdminDashboard).setOnClickListener(
                v -> startActivity(new Intent(requireContext(), AdminDashboardActivity.class)));
        view.findViewById(R.id.btnEditProfile).setOnClickListener(v -> showEditProfileDialog(view));
        view.findViewById(R.id.btnProfileSignOut).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).confirmLogout();
            }
        });

        bindUser(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null) {
            bindUser(getView());
        }
    }

    private void bindUser(@NonNull View root) {
        User user = BackendServiceFactory.getAuthService(requireContext()).getCurrentUser();
        TextView tvInitials = root.findViewById(R.id.tvProfileInitials);
        TextView tvName = root.findViewById(R.id.tvProfileName);
        TextView tvEmail = root.findViewById(R.id.tvProfileEmail);
        TextView tvRole = root.findViewById(R.id.tvProfileRole);
        TextView tvPhone = root.findViewById(R.id.tvProfilePhone);
        TextView tvAddress = root.findViewById(R.id.tvProfileAddress);
        TextView tvBackend = root.findViewById(R.id.tvProfileBackend);
        TextView tvComplaintsCount = root.findViewById(R.id.tvProfileComplaintsCount);
        TextView tvSavedCount = root.findViewById(R.id.tvProfileSavedCount);

        tvBackend.setText(getString(R.string.profile_backend_label) + ": "
                + FirebaseConfigHelper.getActiveBackendLabel(requireContext()));

        if (user == null) {
            tvInitials.setText("?");
            tvName.setText(R.string.dashboard_welcome_guest);
            tvEmail.setText("—");
            tvRole.setText(User.ROLE_USER);
            tvPhone.setText("—");
            tvAddress.setText("—");
            tvComplaintsCount.setText("0");
            tvSavedCount.setText("0");
            root.findViewById(R.id.btnOpenAdminDashboard).setVisibility(View.GONE);
            return;
        }

        tvInitials.setText(user.getInitials());
        tvName.setText(user.getFullName());
        tvEmail.setText(user.getEmail());
        tvRole.setText(user.getRole());
        tvPhone.setText(user.getPhone().isEmpty() ? "—" : user.getPhone());
        tvAddress.setText(user.getAddress().isEmpty() ? "—" : user.getAddress());

        int complaintsCount = complaintRepository.getComplaintsForUser(user).size();
        int savedCount = dbHelper.getSavedMaterialsByUser(user.getId()).size();
        tvComplaintsCount.setText(String.valueOf(complaintsCount));
        tvSavedCount.setText(String.valueOf(savedCount));

        root.findViewById(R.id.btnOpenAdminDashboard)
                .setVisibility(user.isAdmin() ? View.VISIBLE : View.GONE);
    }

    private void showEditProfileDialog(@NonNull View root) {
        User user = BackendServiceFactory.getAuthService(requireContext()).getCurrentUser();
        if (user == null) {
            return;
        }
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View content = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_profile, null);

        TextInputLayout tilName = content.findViewById(R.id.tilEditName);
        TextInputLayout tilPhone = content.findViewById(R.id.tilEditPhone);
        TextInputLayout tilAddress = content.findViewById(R.id.tilEditAddress);

        if (tilName.getEditText() != null) tilName.getEditText().setText(user.getFullName());
        if (tilPhone.getEditText() != null) tilPhone.getEditText().setText(user.getPhone());
        if (tilAddress.getEditText() != null) tilAddress.getEditText().setText(user.getAddress());

        content.findViewById(R.id.btnEditCancel).setOnClickListener(v -> dialog.dismiss());
        content.findViewById(R.id.btnEditSave).setOnClickListener(v -> {
            tilName.setError(null);
            tilPhone.setError(null);

            String newName = TextFieldHelper.getText(tilName);
            String newPhone = TextFieldHelper.getText(tilPhone);
            String newAddress = TextFieldHelper.getText(tilAddress);

            if (!InputValidator.isValidName(newName)) {
                TextFieldHelper.setError(tilName, getString(R.string.err_name_invalid));
                return;
            }
            if (!newPhone.isEmpty() && !InputValidator.isValidPhone(newPhone)) {
                TextFieldHelper.setError(tilPhone, getString(R.string.err_phone_invalid));
                return;
            }

            user.setFullName(newName);
            user.setPhone(newPhone);
            user.setAddress(newAddress);
            dbHelper.updateUser(user);
            sessionManager.updateProfile(newName, newPhone, newAddress);

            dialog.dismiss();
            bindUser(root);
            Snackbar.make(root, R.string.profile_updated, Snackbar.LENGTH_SHORT).show();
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
