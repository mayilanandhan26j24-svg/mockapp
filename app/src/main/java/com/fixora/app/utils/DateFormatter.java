package com.fixora.app.utils;

import androidx.annotation.NonNull;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public final class DateFormatter {

    private static final String PATTERN_DATE = "dd MMM yyyy";
    private static final String PATTERN_TIME = "hh:mm a";
    private static final String PATTERN_DATE_TIME = "dd MMM yyyy, hh:mm a";
    private static final String PATTERN_SHORT_DAY = "EEE, dd MMM";

    private DateFormatter() {
    }

    @NonNull
    public static String formatDate(long epochMillis) {
        return format(epochMillis, PATTERN_DATE);
    }

    @NonNull
    public static String formatTime(long epochMillis) {
        return format(epochMillis, PATTERN_TIME);
    }

    @NonNull
    public static String formatDateTime(long epochMillis) {
        return format(epochMillis, PATTERN_DATE_TIME);
    }

    @NonNull
    public static String formatShortDay(long epochMillis) {
        return format(epochMillis, PATTERN_SHORT_DAY);
    }

    @NonNull
    public static String formatRelative(long epochMillis) {
        return formatRelative(epochMillis, System.currentTimeMillis());
    }

    @NonNull
    public static String formatRelative(long epochMillis, long nowMillis) {
        if (epochMillis <= 0L) {
            return "—";
        }
        long diff = Math.max(0L, nowMillis - epochMillis);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(diff);
        long hours = TimeUnit.MILLISECONDS.toHours(diff);
        long days = TimeUnit.MILLISECONDS.toDays(diff);

        if (minutes < 1) {
            return "Just now";
        } else if (minutes < 60) {
            return minutes + "m ago";
        } else if (hours < 24) {
            return hours + "h ago";
        } else if (days < 7) {
            return days + "d ago";
        }
        return formatDate(epochMillis);
    }

    public static boolean isToday(long epochMillis) {
        Calendar target = Calendar.getInstance();
        target.setTimeInMillis(epochMillis);
        Calendar today = Calendar.getInstance();
        return target.get(Calendar.YEAR) == today.get(Calendar.YEAR)
                && target.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR);
    }

    @NonNull
    private static String format(long epochMillis, @NonNull String pattern) {
        if (epochMillis <= 0L) {
            return "—";
        }
        SimpleDateFormat sdf = new SimpleDateFormat(pattern, Locale.getDefault());
        return sdf.format(new Date(epochMillis));
    }
}
