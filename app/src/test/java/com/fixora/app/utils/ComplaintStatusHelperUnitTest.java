package com.fixora.app.utils;

import com.fixora.app.models.Complaint;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ComplaintStatusHelperUnitTest {

    @Test
    public void statusHelper_mapsAllFourStatuses() {
        assertEquals("Pending", ComplaintStatusHelper.getDisplayLabel(Complaint.STATUS_PENDING));
        assertEquals("In Progress", ComplaintStatusHelper.getDisplayLabel(Complaint.STATUS_IN_PROGRESS));
        assertEquals("Resolved", ComplaintStatusHelper.getDisplayLabel(Complaint.STATUS_RESOLVED));
        assertEquals("Rejected", ComplaintStatusHelper.getDisplayLabel(Complaint.STATUS_REJECTED));

        assertEquals(0, ComplaintStatusHelper.getStepIndex(Complaint.STATUS_PENDING));
        assertEquals(1, ComplaintStatusHelper.getStepIndex(Complaint.STATUS_IN_PROGRESS));
        assertEquals(2, ComplaintStatusHelper.getStepIndex(Complaint.STATUS_RESOLVED));
        assertEquals(-1, ComplaintStatusHelper.getStepIndex(Complaint.STATUS_REJECTED));

        assertTrue(ComplaintStatusHelper.getStatusDescription(Complaint.STATUS_REJECTED).contains("rejected"));
    }
}
