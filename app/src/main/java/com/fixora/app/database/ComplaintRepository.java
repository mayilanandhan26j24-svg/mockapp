package com.fixora.app.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.models.Category;
import com.fixora.app.models.Complaint;
import com.fixora.app.models.User;
import com.fixora.app.utils.ErrorMessageHelper;
import com.fixora.app.utils.InputValidator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * High-level CRUD repository for apartment complaints with validation and
 * ownership/admin access enforcement.
 */
public class ComplaintRepository {

    private final FixoraDatabaseHelper dbHelper;

    public ComplaintRepository(@NonNull Context context) {
        this.dbHelper = FixoraDatabaseHelper.getInstance(context);
    }

    public ComplaintRepository(@NonNull FixoraDatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    @NonNull
    public ComplaintOperationResult<Complaint> addComplaint(
            @Nullable User actor,
            @Nullable String categoryId,
            @Nullable String title,
            @Nullable String description,
            @Nullable String location,
            @Nullable String priority,
            @Nullable String imageUrl) {
        return addComplaint(actor, categoryId, title, description, location, priority,
                imageUrl, System.currentTimeMillis());
    }

    @NonNull
    public ComplaintOperationResult<Complaint> addComplaint(
            @Nullable User actor,
            @Nullable String categoryId,
            @Nullable String title,
            @Nullable String description,
            @Nullable String location,
            @Nullable String priority,
            @Nullable String imageUrl,
            long submittedAtMillis) {
        if (actor == null || !InputValidator.isNotEmpty(actor.getId())) {
            return ComplaintOperationResult.failure("Please sign in to submit a complaint.");
        }
        String cleanTitle = InputValidator.sanitize(title);
        String cleanDesc = InputValidator.sanitize(description);
        String cleanLocation = InputValidator.sanitize(location);

        if (!InputValidator.isValidComplaintTitle(cleanTitle)) {
            return ComplaintOperationResult.failure("Title must be between 4 and 120 characters.");
        }
        if (!InputValidator.isValidComplaintDescription(cleanDesc)) {
            return ComplaintOperationResult.failure("Description must be between 10 and 1500 characters.");
        }
        if (!InputValidator.isNotEmpty(categoryId)) {
            return ComplaintOperationResult.failure("Please select a complaint category.");
        }

        Category category = dbHelper.getCategoryById(categoryId);
        if (category == null) {
            return ComplaintOperationResult.failure("Selected category was not found.");
        }

        String id = "cmp_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        Complaint complaint = new Complaint(
                id,
                actor.getId(),
                category.getId(),
                category.getName(),
                cleanTitle,
                cleanDesc,
                cleanLocation.isEmpty() ? actor.getAddress() : cleanLocation,
                priorityOrDefault(priority));
        complaint.setUserName(actor.getFullName());
        complaint.setImageUrl(imageUrl != null ? imageUrl.trim() : "");
        if (submittedAtMillis > 0L) {
            complaint.setCreatedAt(submittedAtMillis);
            complaint.setUpdatedAt(submittedAtMillis);
        }

        try {
            boolean inserted = dbHelper.insertComplaint(complaint);
            if (!inserted) {
                return ComplaintOperationResult.failure("Could not save complaint. Please try again.");
            }
            return ComplaintOperationResult.success(complaint);
        } catch (Exception e) {
            return ComplaintOperationResult.failure(ErrorMessageHelper.fromThrowable(e));
        }
    }

    @NonNull
    public List<Complaint> getComplaintsForUser(@Nullable User actor) {
        if (actor == null || !InputValidator.isNotEmpty(actor.getId())) {
            return Collections.emptyList();
        }
        if (actor.isAdmin()) {
            return dbHelper.getAllComplaints();
        }
        return dbHelper.getComplaintsByUser(actor.getId());
    }

    @NonNull
    public List<Complaint> getComplaintsByStatus(@Nullable User actor, @NonNull String status) {
        List<Complaint> scoped = getComplaintsForUser(actor);
        List<Complaint> filtered = new ArrayList<>();
        for (Complaint c : scoped) {
            if (status.equalsIgnoreCase(c.getStatus())) {
                filtered.add(c);
            }
        }
        return filtered;
    }

    @NonNull
    public ComplaintOperationResult<Complaint> getComplaintById(
            @Nullable User actor,
            @Nullable String complaintId) {
        if (actor == null || !InputValidator.isNotEmpty(complaintId)) {
            return ComplaintOperationResult.failure("Complaint not found.");
        }
        Complaint complaint = dbHelper.getComplaintById(complaintId);
        if (complaint == null) {
            return ComplaintOperationResult.failure("Complaint not found.");
        }
        try {
            ComplaintAccessPolicy.requireCanView(actor, complaint);
            return ComplaintOperationResult.success(complaint);
        } catch (ComplaintAccessException e) {
            return ComplaintOperationResult.failure(e.getMessage());
        }
    }

    @NonNull
    public ComplaintOperationResult<Complaint> updateComplaint(
            @Nullable User actor,
            @Nullable String complaintId,
            @Nullable String categoryId,
            @Nullable String title,
            @Nullable String description,
            @Nullable String location,
            @Nullable String priority,
            @Nullable String imageUrl) {
        if (actor == null || !InputValidator.isNotEmpty(complaintId)) {
            return ComplaintOperationResult.failure("Invalid complaint update request.");
        }
        Complaint existing = dbHelper.getComplaintById(complaintId);
        if (existing == null) {
            return ComplaintOperationResult.failure("Complaint not found.");
        }
        try {
            ComplaintAccessPolicy.requireCanUpdate(actor, existing);
        } catch (ComplaintAccessException e) {
            return ComplaintOperationResult.failure(e.getMessage());
        }

        String cleanTitle = InputValidator.sanitize(title);
        String cleanDesc = InputValidator.sanitize(description);
        if (!InputValidator.isValidComplaintTitle(cleanTitle)) {
            return ComplaintOperationResult.failure("Title must be between 4 and 120 characters.");
        }
        if (!InputValidator.isValidComplaintDescription(cleanDesc)) {
            return ComplaintOperationResult.failure("Description must be between 10 and 1500 characters.");
        }

        String previousCategoryId = existing.getCategoryId();
        if (InputValidator.isNotEmpty(categoryId) && !categoryId.equals(previousCategoryId)) {
            Category category = dbHelper.getCategoryById(categoryId);
            if (category == null) {
                return ComplaintOperationResult.failure("Selected category was not found.");
            }
            existing.setCategoryId(category.getId());
            existing.setCategoryName(category.getName());
        }

        existing.setTitle(cleanTitle);
        existing.setDescription(cleanDesc);
        existing.setLocation(InputValidator.sanitize(location));
        existing.setPriority(priorityOrDefault(priority));
        if (imageUrl != null) {
            existing.setImageUrl(imageUrl.trim());
        }

        boolean updated = dbHelper.updateComplaintWithCategorySync(existing, previousCategoryId);
        if (!updated) {
            return ComplaintOperationResult.failure("Could not update complaint.");
        }
        return ComplaintOperationResult.success(existing);
    }

    @NonNull
    public ComplaintOperationResult<Complaint> updateComplaintStatus(
            @Nullable User actor,
            @Nullable String complaintId,
            @NonNull String newStatus,
            @Nullable String resolutionNote) {
        try {
            ComplaintAccessPolicy.requireCanChangeStatus(actor);
        } catch (ComplaintAccessException e) {
            return ComplaintOperationResult.failure(e.getMessage());
        }
        Complaint existing = complaintId != null ? dbHelper.getComplaintById(complaintId) : null;
        if (existing == null) {
            return ComplaintOperationResult.failure("Complaint not found.");
        }
        boolean ok = dbHelper.updateComplaintStatus(existing.getId(), newStatus, resolutionNote);
        if (!ok) {
            return ComplaintOperationResult.failure("Could not update complaint status.");
        }
        existing.updateStatus(newStatus, resolutionNote);
        return ComplaintOperationResult.success(existing);
    }

    @NonNull
    public ComplaintOperationResult<Complaint> assignAndRespond(
            @Nullable User actor,
            @Nullable String complaintId,
            @Nullable String assignedToId,
            @Nullable String assignedToName,
            @NonNull String newStatus,
            @Nullable String responseNote) {
        try {
            ComplaintAccessPolicy.requireCanChangeStatus(actor);
        } catch (ComplaintAccessException e) {
            return ComplaintOperationResult.failure(e.getMessage());
        }
        Complaint existing = complaintId != null ? dbHelper.getComplaintById(complaintId) : null;
        if (existing == null) {
            return ComplaintOperationResult.failure("Complaint not found.");
        }
        existing.setAssignedToId(assignedToId != null ? assignedToId : "");
        existing.setAssignedToName(assignedToName != null ? assignedToName : "");
        existing.updateStatus(newStatus, responseNote);
        boolean ok = dbHelper.updateComplaint(existing);
        return ok
                ? ComplaintOperationResult.success(existing)
                : ComplaintOperationResult.failure("Could not update complaint.");
    }

    @NonNull
    public ComplaintOperationResult<Complaint> cancelComplaint(
            @Nullable User actor,
            @Nullable String complaintId) {
        Complaint existing = complaintId != null ? dbHelper.getComplaintById(complaintId) : null;
        if (existing == null) {
            return ComplaintOperationResult.failure("Complaint not found.");
        }
        try {
            ComplaintAccessPolicy.requireCanCancel(actor, existing);
        } catch (ComplaintAccessException e) {
            return ComplaintOperationResult.failure(e.getMessage());
        }
        boolean ok = dbHelper.updateComplaintStatus(
                existing.getId(), Complaint.STATUS_CANCELLED, "Cancelled by user.");
        if (!ok) {
            return ComplaintOperationResult.failure("Could not cancel complaint.");
        }
        existing.updateStatus(Complaint.STATUS_CANCELLED, "Cancelled by user.");
        return ComplaintOperationResult.success(existing);
    }

    @NonNull
    public ComplaintOperationResult<Boolean> deleteComplaint(
            @Nullable User actor,
            @Nullable String complaintId) {
        Complaint existing = complaintId != null ? dbHelper.getComplaintById(complaintId) : null;
        if (existing == null) {
            return ComplaintOperationResult.failure("Complaint not found.");
        }
        try {
            ComplaintAccessPolicy.requireCanDelete(actor, existing);
        } catch (ComplaintAccessException e) {
            return ComplaintOperationResult.failure(e.getMessage());
        }
        boolean deleted = dbHelper.deleteComplaint(existing.getId());
        return deleted
                ? ComplaintOperationResult.success(true)
                : ComplaintOperationResult.failure("Could not delete complaint.");
    }

    @NonNull
    private static String priorityOrDefault(@Nullable String priority) {
        if (priority == null || priority.trim().isEmpty()) {
            return Complaint.PRIORITY_MEDIUM;
        }
        return priority.trim().toUpperCase(java.util.Locale.ROOT);
    }
}
