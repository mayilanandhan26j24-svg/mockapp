package com.fixora.app;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fixora.app.data.BackendServiceFactory;
import com.fixora.app.data.contracts.DataCallback;
import com.fixora.app.data.contracts.StorageService;
import com.fixora.app.database.ComplaintOperationResult;
import com.fixora.app.database.ComplaintRepository;
import com.fixora.app.database.FixoraDatabaseHelper;
import com.fixora.app.models.Category;
import com.fixora.app.models.Complaint;
import com.fixora.app.models.User;
import com.fixora.app.ui.components.FixoraDialog;
import com.fixora.app.ui.components.LoadingDialog;
import com.fixora.app.ui.components.TextFieldHelper;
import com.fixora.app.utils.DateFormatter;
import com.fixora.app.utils.ImageHelper;
import com.fixora.app.utils.InputValidator;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;

public class SubmitComplaintActivity extends AppCompatActivity {

    private static final String[] BLOCKS = {
            "Block A", "Block B", "Block C", "Block D", "Parking / Basement", "Common Area"
    };
    private static final String[] PRIORITIES = {
            Complaint.PRIORITY_LOW, Complaint.PRIORITY_MEDIUM, Complaint.PRIORITY_HIGH, Complaint.PRIORITY_URGENT
    };

    private FixoraDatabaseHelper dbHelper;
    private ComplaintRepository complaintRepository;
    private StorageService storageService;
    private LoadingDialog loadingDialog;
    private User currentUser;
    private List<Category> categories = new ArrayList<>();

    private View root;
    private TextInputLayout tilTitle;
    private TextInputLayout tilFlat;
    private TextInputLayout tilDesc;
    private TextInputEditText etDate;
    private Spinner spCategory;
    private Spinner spPriority;
    private Spinner spBlock;
    private ImageView ivPhotoPreview;
    private TextView tvPhotoName;
    private MaterialButton btnRemovePhoto;

    private long selectedDateMillis;
    @Nullable
    private Uri selectedPhotoUri;

    private final ActivityResultLauncher<String> pickPhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri == null) {
                    return;
                }
                if (!ImageHelper.isImageSizeAllowed(this, uri, ImageHelper.DEFAULT_MAX_SIZE_BYTES)) {
                    Snackbar.make(root, R.string.sc_err_photo_size, Snackbar.LENGTH_LONG).show();
                    return;
                }
                selectedPhotoUri = uri;
                ivPhotoPreview.setImageURI(uri);
                ivPhotoPreview.setVisibility(View.VISIBLE);
                tvPhotoName.setText(ImageHelper.getFileName(this, uri));
                tvPhotoName.setVisibility(View.VISIBLE);
                btnRemovePhoto.setVisibility(View.VISIBLE);
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_submit_complaint);

        root = findViewById(R.id.submitComplaintRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = FixoraDatabaseHelper.getInstance(this);
        complaintRepository = new ComplaintRepository(dbHelper);
        storageService = BackendServiceFactory.getStorageService(this);
        loadingDialog = new LoadingDialog(this);
        currentUser = BackendServiceFactory.getAuthService(this).getCurrentUser();

        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        bindViews();
        populateSpinners();
        prefillDefaults();
        bindActions();
    }

    private void bindViews() {
        tilTitle = findViewById(R.id.tilScTitle);
        tilFlat = findViewById(R.id.tilScFlat);
        tilDesc = findViewById(R.id.tilScDesc);
        etDate = findViewById(R.id.etScDate);
        spCategory = findViewById(R.id.spScCategory);
        spPriority = findViewById(R.id.spScPriority);
        spBlock = findViewById(R.id.spScBlock);
        ivPhotoPreview = findViewById(R.id.ivScPhotoPreview);
        tvPhotoName = findViewById(R.id.tvScPhotoName);
        btnRemovePhoto = findViewById(R.id.btnScRemovePhoto);
    }

    private void populateSpinners() {
        categories = dbHelper.getAllCategories();
        List<String> catNames = new ArrayList<>();
        for (Category c : categories) {
            catNames.add(c.getName());
        }
        spCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, catNames));
        spPriority.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, PRIORITIES));
        spPriority.setSelection(1);
        spBlock.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, BLOCKS));
    }

    private void prefillDefaults() {
        selectedDateMillis = System.currentTimeMillis();
        etDate.setText(DateFormatter.formatDate(selectedDateMillis));

        if (!currentUser.getFlatNumber().isEmpty() && tilFlat.getEditText() != null) {
            tilFlat.getEditText().setText(currentUser.getFlatNumber());
        }
        String address = currentUser.getAddress();
        for (int i = 0; i < BLOCKS.length; i++) {
            if (address.contains(BLOCKS[i])) {
                spBlock.setSelection(i);
                break;
            }
        }
    }

    private void bindActions() {
        findViewById(R.id.btnScBack).setOnClickListener(v -> finish());
        etDate.setOnClickListener(v -> showDatePicker());
        findViewById(R.id.btnScPickPhoto).setOnClickListener(v -> pickPhotoLauncher.launch("image/*"));
        btnRemovePhoto.setOnClickListener(v -> clearPhoto());
        findViewById(R.id.btnScSubmit).setOnClickListener(v -> validateAndSubmit());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(selectedDateMillis);
        new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar chosen = Calendar.getInstance();
                    chosen.set(year, month, dayOfMonth, 9, 0, 0);
                    selectedDateMillis = chosen.getTimeInMillis();
                    etDate.setText(DateFormatter.formatDate(selectedDateMillis));
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void clearPhoto() {
        selectedPhotoUri = null;
        ivPhotoPreview.setImageDrawable(null);
        ivPhotoPreview.setVisibility(View.GONE);
        tvPhotoName.setVisibility(View.GONE);
        btnRemovePhoto.setVisibility(View.GONE);
    }

    private void validateAndSubmit() {
        tilTitle.setError(null);
        tilFlat.setError(null);
        tilDesc.setError(null);

        String title = TextFieldHelper.getText(tilTitle);
        String flat = TextFieldHelper.getText(tilFlat);
        String desc = TextFieldHelper.getText(tilDesc);

        boolean valid = true;
        if (!InputValidator.isValidComplaintTitle(title)) {
            TextFieldHelper.setError(tilTitle, getString(R.string.sc_err_title));
            valid = false;
        }
        if (!InputValidator.isNotEmpty(flat)) {
            TextFieldHelper.setError(tilFlat, getString(R.string.sc_err_flat));
            valid = false;
        }
        if (!InputValidator.isValidComplaintDescription(desc)) {
            TextFieldHelper.setError(tilDesc, getString(R.string.sc_err_desc));
            valid = false;
        }
        if (!valid || categories.isEmpty()) {
            return;
        }

        Category category = categories.get(spCategory.getSelectedItemPosition());
        String priority = PRIORITIES[spPriority.getSelectedItemPosition()];
        String block = BLOCKS[spBlock.getSelectedItemPosition()];
        String location = block + ", Flat " + flat;

        loadingDialog.show(getString(R.string.loading_default));
        if (selectedPhotoUri != null) {
            String tempId = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
            storageService.uploadComplaintImage(currentUser.getId(), tempId, selectedPhotoUri,
                    new DataCallback<String>() {
                        @Override
                        public void onSuccess(@NonNull String storedPath) {
                            saveComplaintRecord(category, title, desc, location, priority, storedPath);
                        }

                        @Override
                        public void onError(@NonNull String message) {
                            loadingDialog.dismiss();
                            Snackbar.make(root, message, Snackbar.LENGTH_LONG).show();
                        }
                    });
        } else {
            saveComplaintRecord(category, title, desc, location, priority, "");
        }
    }

    private void saveComplaintRecord(
            @NonNull Category category,
            @NonNull String title,
            @NonNull String desc,
            @NonNull String location,
            @NonNull String priority,
            @NonNull String imageUrl) {
        ComplaintOperationResult<Complaint> result = complaintRepository.addComplaint(
                currentUser, category.getId(), title, desc, location, priority, imageUrl, selectedDateMillis);
        loadingDialog.dismiss();

        if (result.isSuccess()) {
            FixoraDialog.showSuccess(
                    this,
                    getString(R.string.qc_success_title),
                    getString(R.string.sc_success_body, title, location),
                    getString(R.string.action_ok),
                    this::finish);
        } else {
            Snackbar.make(root, result.getErrorMessage() != null
                    ? result.getErrorMessage() : "Could not save complaint.", Snackbar.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        loadingDialog.dismiss();
        super.onDestroy();
    }
}
