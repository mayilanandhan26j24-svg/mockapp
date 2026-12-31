package com.fixora.app.utils;

import org.junit.Test;

import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class UtilsUnitTest {

    @Test
    public void inputValidator_checksFieldsCorrectly() {
        assertTrue(InputValidator.isValidEmail("user@fixora.app"));
        assertFalse(InputValidator.isValidEmail("not-an-email"));
        assertTrue(InputValidator.isValidPhone("+91 98765-43210"));
        assertFalse(InputValidator.isValidPhone("123"));
        assertTrue(InputValidator.isValidPassword("secret1"));
        assertFalse(InputValidator.isValidPassword("12345"));
        assertTrue(InputValidator.isStrongPassword("Fixora99"));
        assertFalse(InputValidator.isStrongPassword("fixora99"));
        assertTrue(InputValidator.isValidComplaintTitle("Broken switch"));
        assertFalse(InputValidator.isValidComplaintTitle("Hi"));
        assertTrue(InputValidator.isValidComplaintDescription("The living room switch is sparking."));
        assertEquals("Clean text here", InputValidator.sanitize("  Clean   text\n here  "));
    }

    @Test
    public void dateFormatter_formatsRelativeTime() {
        long now = 1_767_160_000_000L;
        assertEquals("Just now", DateFormatter.formatRelative(now - 20_000L, now));
        assertEquals("15m ago", DateFormatter.formatRelative(now - TimeUnit.MINUTES.toMillis(15), now));
        assertEquals("3h ago", DateFormatter.formatRelative(now - TimeUnit.HOURS.toMillis(3), now));
        assertEquals("2d ago", DateFormatter.formatRelative(now - TimeUnit.DAYS.toMillis(2), now));
        assertEquals("—", DateFormatter.formatDate(0L));
    }

    @Test
    public void imageHelper_calculatesInSampleSize() {
        assertEquals(1, ImageHelper.calculateInSampleSize(800, 600, 1080, 1080));
        assertEquals(2, ImageHelper.calculateInSampleSize(4000, 3000, 1000, 1000));
    }

    @Test
    public void errorMessageHelper_mapsErrorsToFriendlyText() {
        assertEquals(ErrorMessageHelper.noInternet(),
                ErrorMessageHelper.fromThrowable(new UnknownHostException()));
        assertTrue(ErrorMessageHelper.fromThrowable(new SocketTimeoutException()).contains("timed out"));
        assertTrue(ErrorMessageHelper.fromCode("ERROR_EMAIL_ALREADY_IN_USE").contains("already exists"));
        assertEquals(ErrorMessageHelper.generic(), ErrorMessageHelper.fromCode("UNKNOWN_XYZ"));
    }
}
