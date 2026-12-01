package com.example.studynest.data;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/** Small helpers for the yyyy-MM-dd dates stored in the database. */
public final class DateUtils {

    private static final String DB_PATTERN = "yyyy-MM-dd";
    private static final String DISPLAY_PATTERN = "EEE, d MMM yyyy";

    private DateUtils() { }

    public static String toDbDate(int year, int month, int day) {
        Calendar cal = Calendar.getInstance();
        cal.set(year, month, day, 0, 0, 0);
        return new SimpleDateFormat(DB_PATTERN, Locale.US).format(cal.getTime());
    }

    public static String toDisplay(String dbDate) {
        Date d = parse(dbDate);
        return d == null ? dbDate : new SimpleDateFormat(DISPLAY_PATTERN, Locale.US).format(d);
    }

    /** Whole days from today until the date (negative when overdue). */
    public static long daysUntil(String dbDate) {
        Date due = parse(dbDate);
        if (due == null) return 0;
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        long diff = due.getTime() - today.getTimeInMillis();
        return Math.round(diff / (double) TimeUnit.DAYS.toMillis(1));
    }

    /** "Due today", "Due in 3 days", "Overdue by 2 days". */
    public static String describe(String dbDate) {
        long days = daysUntil(dbDate);
        if (days == 0) return "Due today";
        if (days == 1) return "Due tomorrow";
        if (days > 1) return "Due in " + days + " days";
        if (days == -1) return "Overdue by 1 day";
        return "Overdue by " + (-days) + " days";
    }

    private static Date parse(String dbDate) {
        try {
            return new SimpleDateFormat(DB_PATTERN, Locale.US).parse(dbDate);
        } catch (ParseException | NullPointerException e) {
            return null;
        }
    }
}
