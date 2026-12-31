package com.fixora.app.utils;

import androidx.annotation.ColorRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.R;
import com.fixora.app.models.Complaint;

import java.util.Locale;

public final class ComplaintStatusHelper {

    public static final int STEP_PENDING = 0;
    public static final int STEP_IN_PROGRESS = 1;
    public static final int STEP_RESOLVED = 2;
    public static final int STEP_REJECTED = -1;

    private ComplaintStatusHelper() {
    }

    @NonNull
    public static String getDisplayLabel(@Nullable String status) {
        if (status == null) {
            return "Pending";
        }
        switch (status.trim().toUpperCase(Locale.ROOT)) {
            case Complaint.STATUS_IN_PROGRESS:
                return "In Progress";
            case Complaint.STATUS_RESOLVED:
                return "Resolved";
            case Complaint.STATUS_REJECTED:
                return "Rejected";
            case Complaint.STATUS_CANCELLED:
                return "Cancelled";
            case Complaint.STATUS_PENDING:
            default:
                return "Pending";
        }
    }

    public static int getStepIndex(@Nullable String status) {
        if (status == null) {
            return STEP_PENDING;
        }
        switch (status.trim().toUpperCase(Locale.ROOT)) {
            case Complaint.STATUS_IN_PROGRESS:
                return STEP_IN_PROGRESS;
            case Complaint.STATUS_RESOLVED:
                return STEP_RESOLVED;
            case Complaint.STATUS_REJECTED:
            case Complaint.STATUS_CANCELLED:
                return STEP_REJECTED;
            case Complaint.STATUS_PENDING:
            default:
                return STEP_PENDING;
        }
    }

    @ColorRes
    public static int getBadgeBackgroundRes(@Nullable String status) {
        if (status == null) {
            return R.color.status_pending_bg;
        }
        switch (status.trim().toUpperCase(Locale.ROOT)) {
            case Complaint.STATUS_IN_PROGRESS:
                return R.color.status_progress_bg;
            case Complaint.STATUS_RESOLVED:
                return R.color.status_resolved_bg;
            case Complaint.STATUS_REJECTED:
            case Complaint.STATUS_CANCELLED:
                return R.color.status_rejected_bg;
            case Complaint.STATUS_PENDING:
            default:
                return R.color.status_pending_bg;
        }
    }

    @ColorRes
    public static int getBadgeTextRes(@Nullable String status) {
        if (status == null) {
            return R.color.status_pending_fg;
        }
        switch (status.trim().toUpperCase(Locale.ROOT)) {
            case Complaint.STATUS_IN_PROGRESS:
                return R.color.status_progress_fg;
            case Complaint.STATUS_RESOLVED:
                return R.color.status_resolved_fg;
            case Complaint.STATUS_REJECTED:
            case Complaint.STATUS_CANCELLED:
                return R.color.status_rejected_fg;
            case Complaint.STATUS_PENDING:
            default:
                return R.color.status_pending_fg;
        }
    }

    @NonNull
    public static String getStatusDescription(@Nullable String status) {
        if (status == null) {
            return "Submitted and waiting for review.";
        }
        switch (status.trim().toUpperCase(Locale.ROOT)) {
            case Complaint.STATUS_IN_PROGRESS:
                return "Assigned and actively being worked on by the maintenance team.";
            case Complaint.STATUS_RESOLVED:
                return "This issue has been fixed and marked complete.";
            case Complaint.STATUS_REJECTED:
                return "This complaint was reviewed and rejected. Check the note below.";
            case Complaint.STATUS_CANCELLED:
                return "This complaint was cancelled.";
            case Complaint.STATUS_PENDING:
            default:
                return "Submitted and waiting for society review.";
        }
    }
}
