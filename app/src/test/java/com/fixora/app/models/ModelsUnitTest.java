package com.fixora.app.models;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ModelsUnitTest {

    @Test
    public void user_roundTripAndInitials() {
        User user = new User("u1", "Mayil Anandhan", "mayil@example.com", "9876543210", "Green Valley, Flat A-204", User.ROLE_USER);
        user.setApartmentName("Green Valley");
        user.setFlatNumber("A-204");
        assertEquals("MA", user.getInitials());
        assertFalse(user.isAdmin());

        Map<String, Object> map = user.toMap();
        User restored = User.fromMap(map);
        assertEquals(user, restored);
        assertEquals("Mayil Anandhan", restored.getFullName());
        assertEquals("9876543210", restored.getPhone());
        assertEquals("Green Valley", restored.getApartmentName());
        assertEquals("A-204", restored.getFlatNumber());
    }

    @Test
    public void category_incrementAndRoundTrip() {
        Category category = new Category("c1", "Electrical", "Wiring & switches", "ic_bolt", 1);
        category.incrementComplaintCount();
        assertEquals(1, category.getComplaintCount());

        Category restored = Category.fromMap(category.toMap());
        assertEquals(category, restored);
        assertEquals("Electrical", restored.getName());
        assertEquals(1, restored.getComplaintCount());
    }

    @Test
    public void complaint_statusLifecycleAndRoundTrip() {
        Complaint complaint = new Complaint(
                "cmp1", "u1", "c1", "Plumbing",
                "Leaking tap", "Kitchen faucet drips continuously", "Block A, 204",
                Complaint.PRIORITY_HIGH);
        assertTrue(complaint.isOpen());
        assertTrue(complaint.canCancel());

        complaint.updateStatus(Complaint.STATUS_RESOLVED, "Replaced washer");
        assertTrue(complaint.isResolved());
        assertFalse(complaint.isOpen());
        assertFalse(complaint.canCancel());
        assertTrue(complaint.getResolvedAt() > 0L);

        Complaint restored = Complaint.fromMap(complaint.toMap());
        assertEquals(complaint, restored);
        assertEquals("Replaced washer", restored.getResolutionNote());
    }

    @Test
    public void learningAndSavedMaterial_roundTrip() {
        LearningMaterial material = new LearningMaterial(
                "m1", "Resetting a Tripped Breaker",
                "Safe steps to restore power.", "Full guide content...",
                "c1", "Electrical", LearningMaterial.TYPE_GUIDE, 4);
        material.incrementViewCount();
        assertEquals("4 min read", material.getFormattedReadTime());
        assertEquals(1, material.getViewCount());

        LearningMaterial restoredMaterial = LearningMaterial.fromMap(material.toMap());
        assertEquals(material, restoredMaterial);

        SavedMaterial saved = new SavedMaterial("s1", "u1", material, "Helpful checklist");
        assertTrue(saved.hasNote());
        SavedMaterial restoredSaved = SavedMaterial.fromMap(saved.toMap());
        assertEquals(saved, restoredSaved);
        assertEquals("Resetting a Tripped Breaker", restoredSaved.getMaterialTitle());
    }
}
