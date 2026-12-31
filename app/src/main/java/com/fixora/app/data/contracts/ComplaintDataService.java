package com.fixora.app.data.contracts;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.models.Complaint;
import com.fixora.app.models.User;

import java.util.List;

public interface ComplaintDataService {
    void addComplaint(
            @NonNull User actor,
            @NonNull String categoryId,
            @NonNull String title,
            @NonNull String description,
            @NonNull String location,
            @NonNull String priority,
            @Nullable String imageUrl,
            @NonNull DataCallback<Complaint> callback);

    void getComplaints(@NonNull User actor, @NonNull DataCallback<List<Complaint>> callback);

    void getComplaintById(@NonNull User actor, @NonNull String complaintId, @NonNull DataCallback<Complaint> callback);

    void updateComplaint(
            @NonNull User actor,
            @NonNull String complaintId,
            @NonNull String categoryId,
            @NonNull String title,
            @NonNull String description,
            @NonNull String location,
            @NonNull String priority,
            @Nullable String imageUrl,
            @NonNull DataCallback<Complaint> callback);

    void updateStatus(
            @NonNull User actor,
            @NonNull String complaintId,
            @NonNull String newStatus,
            @Nullable String resolutionNote,
            @NonNull DataCallback<Complaint> callback);

    void deleteComplaint(@NonNull User actor, @NonNull String complaintId, @NonNull DataCallback<Boolean> callback);
}
