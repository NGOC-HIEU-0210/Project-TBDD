package com.project.utils;


import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;

public final class DateUtils {

    private DateUtils() {}

    public static long startOfMonth(int month, int year) {
        Calendar c = new GregorianCalendar();
        c.clear();
        c.set(year, month - 1, 1, 0, 0, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    public static long endOfMonth(int month, int year) {
        Calendar c = new GregorianCalendar();
        c.setTimeInMillis(startOfMonth(month, year));
        c.add(Calendar.MONTH, 1);
        return c.getTimeInMillis() - 1;
    }

    public static long startOfYear(int year) {
        return startOfMonth(1, year);
    }

    public static long endOfYear(int year) {
        return endOfMonth(12, year);
    }

    public static int getMonth(Date date) {
        Calendar c = new GregorianCalendar();
        c.setTime(date);
        return c.get(Calendar.MONTH) + 1;
    }

    public static int getYear(Date date) {
        Calendar c = new GregorianCalendar();
        c.setTime(date);
        return c.get(Calendar.YEAR);
    }
}
