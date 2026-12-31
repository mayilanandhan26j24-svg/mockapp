package com.fixora.app.database;

import com.fixora.app.models.Complaint;
import com.fixora.app.models.User;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ComplaintAccessPolicyUnitTest {

    private final User owner = new User("u1", "Arjun", "arjun@fixora.app", "9876543210", "A-204", User.ROLE_USER);
    private final User otherUser = new User("u2", "Priya", "priya@fixora.app", "9845011223", "B-502", User.ROLE_USER);
    private final User admin = new User("a1", "Admin", "admin@fixora.app", "9811000999", "Office", User.ROLE_ADMIN);

    @Test
    public void owner_canManageOwnPendingComplaint() {
        Complaint c = new Complaint("c1", "u1", "cat_plumbing", "Plumbing",
                "Sink leak", "Water dripping under kitchen sink", "A-204", Complaint.PRIORITY_HIGH);

        assertTrue(ComplaintAccessPolicy.canView(owner, c));
        assertTrue(ComplaintAccessPolicy.canUpdate(owner, c));
        assertTrue(ComplaintAccessPolicy.canDelete(owner, c));
        assertFalse(ComplaintAccessPolicy.canChangeStatus(owner));
    }

    @Test
    public void otherUser_cannotViewUpdateOrDelete() {
        Complaint c = new Complaint("c1", "u1", "cat_plumbing", "Plumbing",
                "Sink leak", "Water dripping under kitchen sink", "A-204", Complaint.PRIORITY_HIGH);

        assertFalse(ComplaintAccessPolicy.canView(otherUser, c));
        assertFalse(ComplaintAccessPolicy.canUpdate(otherUser, c));
        assertFalse(ComplaintAccessPolicy.canDelete(otherUser, c));
    }

    @Test
    public void owner_cannotUpdateOrDeleteResolvedComplaint() {
        Complaint c = new Complaint("c1", "u1", "cat_plumbing", "Plumbing",
                "Sink leak", "Water dripping under kitchen sink", "A-204", Complaint.PRIORITY_HIGH);
        c.updateStatus(Complaint.STATUS_RESOLVED, "Fixed");

        assertTrue(ComplaintAccessPolicy.canView(owner, c));
        assertFalse(ComplaintAccessPolicy.canUpdate(owner, c));
        assertFalse(ComplaintAccessPolicy.canDelete(owner, c));
    }

    @Test
    public void admin_canManageAnyComplaintIncludingResolved() {
        Complaint c = new Complaint("c1", "u1", "cat_plumbing", "Plumbing",
                "Sink leak", "Water dripping under kitchen sink", "A-204", Complaint.PRIORITY_HIGH);
        c.updateStatus(Complaint.STATUS_RESOLVED, "Fixed");

        assertTrue(ComplaintAccessPolicy.canView(admin, c));
        assertTrue(ComplaintAccessPolicy.canUpdate(admin, c));
        assertTrue(ComplaintAccessPolicy.canDelete(admin, c));
        assertTrue(ComplaintAccessPolicy.canChangeStatus(admin));
    }

    @Test(expected = ComplaintAccessException.class)
    public void requireCanUpdate_throwsForNonOwner() {
        Complaint c = new Complaint("c1", "u1", "cat_plumbing", "Plumbing",
                "Sink leak", "Water dripping under kitchen sink", "A-204", Complaint.PRIORITY_HIGH);
        ComplaintAccessPolicy.requireCanUpdate(otherUser, c);
    }

    @Test
    public void requireCanChangeStatus_allowsOnlyAdmin() {
        assertFalse(ComplaintAccessPolicy.canChangeStatus(owner));
        assertFalse(ComplaintAccessPolicy.canChangeStatus(otherUser));
        assertTrue(ComplaintAccessPolicy.canChangeStatus(admin));
        ComplaintAccessPolicy.requireCanChangeStatus(admin);
    }

    @Test
    public void operationResult_wrapsSuccessAndFailure() {
        ComplaintOperationResult<String> ok = ComplaintOperationResult.success("cmp_1");
        assertTrue(ok.isSuccess());
        assertEquals("cmp_1", ok.getData());

        ComplaintOperationResult<String> err = ComplaintOperationResult.failure("Denied");
        assertFalse(err.isSuccess());
        assertEquals("Denied", err.getErrorMessage());
    }
}
