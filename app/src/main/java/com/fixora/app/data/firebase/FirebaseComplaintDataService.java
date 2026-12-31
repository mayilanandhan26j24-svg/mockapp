package com.fixora.app.data.firebase;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.data.contracts.ComplaintDataService;
import com.fixora.app.data.contracts.DataCallback;
import com.fixora.app.models.Complaint;
import com.fixora.app.models.User;

import java.util.List;

/**
 * Cloud Firestore adapter placeholder for the "complaints" collection.
 * Mirrors ComplaintAccessPolicy on the server via firebase/firestore.rules.
 */
public class FirebaseComplaintDataService implements ComplaintDataService {

    public static final String COLLECTION_COMPLAINTS = "complaints";
    private static final String NOT_ENABLED = "Firestore is not enabled. Running in SQLite Demo Mode.";

    @Override
    public void addComplaint(
            @NonNull User actor,
            @NonNull String categoryId,
            @NonNull String title,
            @NonNull String description,
            @NonNull String location,
            @NonNull String priority,
            @Nullable String imageUrl,
            @NonNull DataCallback<Complaint> callback) {
        callback.onError(NOT_ENABLED);
    }

    @Override
    public void getComplaints(@NonNull User actor, @NonNull DataCallback<List<Complaint>> callback) {
        callback.onError(NOT_ENABLED);
    }

    @Override
    public void getComplaintById(@NonNull User actor, @NonNull String complaintId, @NonNull DataCallback<Complaint> callback) {
        callback.onError(NOT_ENABLED);
    }

    @Override
    public void updateComplaint(
            @NonNull User actor,
            @NonNull String complaintId,
            @NonNull String categoryId,
            @NonNull String title,
            @NonNull String description,
            @NonNull String location,
            @NonNull String priority,
            @Nullable String imageUrl,
            @NonNull DataCallback<Complaint> callback) {
        callback.onError(NOT_ENABLED);
    }

    @Override
    public void updateStatus(
            @NonNull User actor,
            @NonNull String complaintId,
            @NonNull String newStatus,
            @Nullable String resolutionNote,
            @NonNull DataCallback<Complaint> callback) {
        callback.onError(NOT_ENABLED);
    }

    @Override
    public void deleteComplaint(@NonNull User actor, @NonNull String complaintId, @NonNull DataCallback<Boolean> callback) {
        callback.onError(NOT_ENABLED);
    }
}
