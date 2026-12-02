package com.example.unitrack;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DateUtil {
    private static final SimpleDateFormat F =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    public static String today() {
        return F.format(new Date());
    }

    public static String daysFromToday(int days) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, days);
        return F.format(c.getTime());
    }

    public static Calendar parse(String s) {
        Calendar c = Calendar.getInstance();
        try {
            c.setTime(F.parse(s));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return c;
    }

    public static String format(int year, int month, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
    }
}