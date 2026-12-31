package com.fixora.app.data.local;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.data.contracts.ComplaintDataService;
import com.fixora.app.data.contracts.DataCallback;
import com.fixora.app.database.ComplaintOperationResult;
import com.fixora.app.database.ComplaintRepository;
import com.fixora.app.models.Complaint;
import com.fixora.app.models.User;

import java.util.List;

public class LocalComplaintDataService implements ComplaintDataService {

    private final ComplaintRepository repository;

    public LocalComplaintDataService(@NonNull Context context) {
        this.repository = new ComplaintRepository(context);
    }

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
        deliver(repository.addComplaint(actor, categoryId, title, description, location, priority, imageUrl), callback);
    }

    @Override
    public void getComplaints(@NonNull User actor, @NonNull DataCallback<List<Complaint>> callback) {
        callback.onSuccess(repository.getComplaintsForUser(actor));
    }

    @Override
    public void getComplaintById(
            @NonNull User actor,
            @NonNull String complaintId,
            @NonNull DataCallback<Complaint> callback) {
        deliver(repository.getComplaintById(actor, complaintId), callback);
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
        deliver(repository.updateComplaint(
                actor, complaintId, categoryId, title, description, location, priority, imageUrl), callback);
    }

    @Override
    public void updateStatus(
            @NonNull User actor,
            @NonNull String complaintId,
            @NonNull String newStatus,
            @Nullable String resolutionNote,
            @NonNull DataCallback<Complaint> callback) {
        deliver(repository.updateComplaintStatus(actor, complaintId, newStatus, resolutionNote), callback);
    }

    @Override
    public void deleteComplaint(
            @NonNull User actor,
            @NonNull String complaintId,
            @NonNull DataCallback<Boolean> callback) {
        deliver(repository.deleteComplaint(actor, complaintId), callback);
    }

    private <T> void deliver(ComplaintOperationResult<T> result, DataCallback<T> callback) {
        if (result.isSuccess() && result.getData() != null) {
            callback.onSuccess(result.getData());
        } else {
            callback.onError(result.getErrorMessage() != null
                    ? result.getErrorMessage()
                    : "Operation failed.");
        }
    }
}
