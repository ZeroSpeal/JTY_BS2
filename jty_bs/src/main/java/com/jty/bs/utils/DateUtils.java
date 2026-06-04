package com.jty.bs.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Date/time utility helpers.
 */
public final class DateUtils {

    private DateUtils() {}

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Format LocalDateTime to "yyyy-MM-dd HH:mm:ss" */
    public static String format(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DATETIME_FORMATTER) : "";
    }

    /** Format LocalDate to "yyyy-MM-dd" */
    public static String formatDate(LocalDate date) {
        return date != null ? date.format(DATE_FORMATTER) : "";
    }

    /** Generate a list of the past N days as "yyyy-MM-dd" strings */
    public static List<String> lastNDays(int n) {
        List<String> days = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = n - 1; i >= 0; i--) {
            days.add(today.minusDays(i).format(DATE_FORMATTER));
        }
        return days;
    }
}
