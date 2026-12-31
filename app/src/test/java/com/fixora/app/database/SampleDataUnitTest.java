package com.fixora.app.database;

import com.fixora.app.models.Category;
import com.fixora.app.models.Complaint;
import com.fixora.app.models.LearningMaterial;
import com.fixora.app.models.User;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SampleDataUnitTest {

    @Test
    public void sampleData_hasExpectedCountsAndVariety() {
        long now = 1_767_160_000_000L;

        List<Category> categories = SampleDataSeeder.buildSampleCategories(now);
        List<User> users = SampleDataSeeder.buildSampleUserProfiles(now);
        List<Complaint> complaints = SampleDataSeeder.buildSampleComplaints(now);
        List<LearningMaterial> materials = SampleDataSeeder.buildSampleMaterials(now);

        assertEquals(8, categories.size());
        assertEquals(4, users.size());
        assertEquals(8, complaints.size());
        assertEquals(11, materials.size());

        boolean hasResolved = false;
        boolean hasInProgress = false;
        boolean hasPending = false;
        for (Complaint c : complaints) {
            if (Complaint.STATUS_RESOLVED.equals(c.getStatus())) hasResolved = true;
            if (Complaint.STATUS_IN_PROGRESS.equals(c.getStatus())) hasInProgress = true;
            if (Complaint.STATUS_PENDING.equals(c.getStatus())) hasPending = true;
        }
        assertTrue(hasResolved && hasInProgress && hasPending);
    }
}
