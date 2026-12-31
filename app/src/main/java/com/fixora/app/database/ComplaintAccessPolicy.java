package com.fixora.app.database;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.models.Complaint;
import com.fixora.app.models.User;

/**
 * Enforces role- and ownership-based access rules for complaints:
 * regular users can only manage their own complaints, while admins can manage all.
 */
public final class ComplaintAccessPolicy {

    private ComplaintAccessPolicy() {
    }

    public static boolean isOwner(@Nullable User actor, @Nullable Complaint complaint) {
        if (actor == null || complaint == null) {
            return false;
        }
        return !actor.getId().isEmpty() && actor.getId().equals(complaint.getUserId());
    }

    public static boolean canView(@Nullable User actor, @Nullable Complaint complaint) {
        if (actor == null || complaint == null) {
            return false;
        }
        return actor.isAdmin() || isOwner(actor, complaint);
    }

    public static boolean canUpdate(@Nullable User actor, @Nullable Complaint complaint) {
        if (actor == null || complaint == null) {
            return false;
        }
        if (actor.isAdmin()) {
            return true;
        }
        return isOwner(actor, complaint) && complaint.isOpen();
    }

    public static boolean canDelete(@Nullable User actor, @Nullable Complaint complaint) {
        if (actor == null || complaint == null) {
            return false;
        }
        if (actor.isAdmin()) {
            return true;
        }
        return isOwner(actor, complaint) && complaint.canCancel();
    }

    public static boolean canCancel(@Nullable User actor, @Nullable Complaint complaint) {
        return canDelete(actor, complaint);
    }

    public static boolean canChangeStatus(@Nullable User actor) {
        return actor != null && actor.isAdmin();
    }

    public static void requireCanView(@Nullable User actor, @NonNull Complaint complaint) {
        if (!canView(actor, complaint)) {
            throw new ComplaintAccessException("You can only view your own complaints.");
        }
    }

    public static void requireCanUpdate(@Nullable User actor, @NonNull Complaint complaint) {
        if (!canUpdate(actor, complaint)) {
            if (isOwner(actor, complaint) && !complaint.isOpen()) {
                throw new ComplaintAccessException("Closed or resolved complaints can only be updated by an admin.");
            }
            throw new ComplaintAccessException("You can only update your own complaints.");
        }
    }

    public static void requireCanDelete(@Nullable User actor, @NonNull Complaint complaint) {
        if (!canDelete(actor, complaint)) {
            if (isOwner(actor, complaint) && !complaint.canCancel()) {
                throw new ComplaintAccessException("Only pending complaints can be deleted by residents.");
            }
            throw new ComplaintAccessException("You can only delete your own complaints.");
        }
    }

    public static void requireCanCancel(@Nullable User actor, @NonNull Complaint complaint) {
        if (!canCancel(actor, complaint)) {
            if (isOwner(actor, complaint) && !complaint.canCancel()) {
                throw new ComplaintAccessException("Only pending complaints can be cancelled by residents.");
            }
            throw new ComplaintAccessException("You can only cancel your own complaints.");
        }
    }

    public static void requireCanChangeStatus(@Nullable User actor) {
        if (!canChangeStatus(actor)) {
            throw new ComplaintAccessException("Only admins can change complaint status.");
        }
    }
}
