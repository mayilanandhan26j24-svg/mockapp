package com.fixora.app.utils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.fixora.app.models.Complaint;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.TimeUnit;

public final class ComplaintFilterHelper {

    public static final String DATE_ANY = "ANY";
    public static final String DATE_TODAY = "TODAY";
    public static final String DATE_LAST_7_DAYS = "LAST_7_DAYS";
    public static final String DATE_LAST_30_DAYS = "LAST_30_DAYS";
    public static final String DATE_SPECIFIC = "SPECIFIC";

    private ComplaintFilterHelper() {
    }

    @NonNull
    public static List<Complaint> filter(
            @NonNull List<Complaint> source,
            @Nullable String status,
            @Nullable String categoryId,
            @NonNull String dateFilter,
            long specificDateMillis,
            long nowMillis) {
        List<Complaint> result = new ArrayList<>();
        for (Complaint c : source) {
            if (status != null && !status.isEmpty() && !status.equalsIgnoreCase(c.getStatus())) {
                continue;
            }
            if (categoryId != null && !categoryId.isEmpty() && !categoryId.equals(c.getCategoryId())) {
                continue;
            }
            if (!matchesDate(c.getCreatedAt(), dateFilter, specificDateMillis, nowMillis)) {
                continue;
            }
            result.add(c);
        }
        return result;
    }

    public static boolean matchesDate(
            long timestampMillis,
            @NonNull String dateFilter,
            long specificDateMillis,
            long nowMillis) {
        switch (dateFilter) {
            case DATE_TODAY:
                return isSameDay(timestampMillis, nowMillis);
            case DATE_LAST_7_DAYS:
                return timestampMillis >= (nowMillis - TimeUnit.DAYS.toMillis(7))
                        && timestampMillis <= (nowMillis + TimeUnit.DAYS.toMillis(1));
            case DATE_LAST_30_DAYS:
                return timestampMillis >= (nowMillis - TimeUnit.DAYS.toMillis(30))
                        && timestampMillis <= (nowMillis + TimeUnit.DAYS.toMillis(1));
            case DATE_SPECIFIC:
                return specificDateMillis > 0L && isSameDay(timestampMillis, specificDateMillis);
            case DATE_ANY:
            default:
                return true;
        }
    }

    public static boolean isSameDay(long firstMillis, long secondMillis) {
        Calendar a = Calendar.getInstance();
        a.setTimeInMillis(firstMillis);
        Calendar b = Calendar.getInstance();
        b.setTimeInMillis(secondMillis);
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }
}
