package com.fixora.app.data;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BackendIntegrationUnitTest {

    @Test
    public void firebaseConfigHelper_validatesGoogleAppId() {
        assertFalse(FirebaseConfigHelper.isValidGoogleAppId(null));
        assertFalse(FirebaseConfigHelper.isValidGoogleAppId(""));
        assertFalse(FirebaseConfigHelper.isValidGoogleAppId("1:YOUR_PROJECT_NUMBER:android:YOUR_APP_ID"));
        assertFalse(FirebaseConfigHelper.isValidGoogleAppId("invalid-id"));
        assertTrue(FirebaseConfigHelper.isValidGoogleAppId("1:123456789012:android:abcdef1234567890"));
    }
}
