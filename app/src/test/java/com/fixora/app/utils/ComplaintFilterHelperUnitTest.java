package com.fixora.app.utils;

import com.fixora.app.models.Complaint;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;

public class ComplaintFilterHelperUnitTest {

    @Test
    public void filter_appliesStatusCategoryAndDateFilters() {
        long now = 1_767_160_000_000L;

        Complaint c1 = new Complaint("c1", "u1", "cat_plumbing", "Plumbing",
                "Leak", "Kitchen pipe leak issue", "A-204", Complaint.PRIORITY_HIGH);
        c1.setCreatedAt(now - TimeUnit.HOURS.toMillis(2));
        c1.setStatus(Complaint.STATUS_PENDING);

        Complaint c2 = new Complaint("c2", "u1", "cat_electrical", "Electrical",
                "Light", "Corridor light flickering", "A-204", Complaint.PRIORITY_MEDIUM);
        c2.setCreatedAt(now - TimeUnit.DAYS.toMillis(10));
        c2.setStatus(Complaint.STATUS_RESOLVED);

        List<Complaint> all = Arrays.asList(c1, c2);

        assertEquals(2, ComplaintFilterHelper.filter(all, "", "", ComplaintFilterHelper.DATE_ANY, 0L, now).size());
        assertEquals(1, ComplaintFilterHelper.filter(all, Complaint.STATUS_RESOLVED, "", ComplaintFilterHelper.DATE_ANY, 0L, now).size());
        assertEquals(1, ComplaintFilterHelper.filter(all, "", "cat_plumbing", ComplaintFilterHelper.DATE_ANY, 0L, now).size());
        assertEquals(1, ComplaintFilterHelper.filter(all, "", "", ComplaintFilterHelper.DATE_LAST_7_DAYS, 0L, now).size());
        assertEquals(1, ComplaintFilterHelper.filter(all, "", "", ComplaintFilterHelper.DATE_SPECIFIC, c2.getCreatedAt(), now).size());
        assertEquals(0, ComplaintFilterHelper.filter(all, Complaint.STATUS_PENDING, "cat_electrical", ComplaintFilterHelper.DATE_ANY, 0L, now).size());
    }
}
