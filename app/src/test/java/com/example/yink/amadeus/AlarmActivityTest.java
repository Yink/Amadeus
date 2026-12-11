package com.example.yink.amadeus;

import static org.junit.Assert.assertEquals;

import android.app.AlarmManager;
import android.content.SharedPreferences;
import android.os.Build;
import android.widget.TimePicker;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Calendar;
import java.util.GregorianCalendar;

public class AlarmActivityTest {

    private static final SharedPreferences.Editor EDITOR = new SharedPreferences.Editor() {
        @Override
        public SharedPreferences.Editor putBoolean(String k, boolean v) { return this; }
        @Override
        public SharedPreferences.Editor putLong(String k, long v) { return this; }
        @Override
        public void apply() { }
    };

    private static AlarmActivity activityWithPicker() throws Exception {
        AlarmActivity activity = new AlarmActivity();
        TimePicker picker = new TimePicker();
        picker.setIs24HourView(true);
        Field pf = AlarmActivity.class.getDeclaredField("alarmTimePicker");
        pf.setAccessible(true);
        pf.set(activity, picker);
        Field af = AlarmActivity.class.getDeclaredField("alarmManager");
        af.setAccessible(true);
        af.set(activity, new AlarmManager());
        return activity;
    }

    private static void invokeSetTime(AlarmActivity activity, Calendar calendar, String name) throws Exception {
        Method m = AlarmActivity.class.getDeclaredMethod(name, Calendar.class, SharedPreferences.Editor.class);
        m.setAccessible(true);
        m.invoke(activity, calendar, EDITOR);
    }

    private static Calendar calendarWithSeconds() {
        Calendar calendar = new GregorianCalendar(2030, Calendar.JANUARY, 1, 12, 34, 56);
        calendar.set(Calendar.MILLISECOND, 789);
        return calendar;
    }

    @Test
    public void setTimeSchedulesAtStartOfMinute() throws Exception {
        Calendar calendar = calendarWithSeconds();
        invokeSetTime(activityWithPicker(), calendar, "setTime");

        assertEquals("hour", TimePicker.HOUR, calendar.get(Calendar.HOUR_OF_DAY));
        assertEquals("minute", TimePicker.MINUTE, calendar.get(Calendar.MINUTE));
        assertEquals("second must be cleared so the alarm fires on the minute", 0, calendar.get(Calendar.SECOND));
        assertEquals("millisecond must be cleared so the alarm fires on the minute", 0, calendar.get(Calendar.MILLISECOND));
    }

    @Test
    public void setTimeLegacySchedulesAtStartOfMinute() throws Exception {
        int oldSdk = Build.VERSION.SDK_INT;
        Build.VERSION.SDK_INT = Build.VERSION_CODES.KITKAT;
        try {
            Calendar calendar = calendarWithSeconds();
            invokeSetTime(activityWithPicker(), calendar, "setTimeLegacy");

            assertEquals("hour", TimePicker.HOUR, calendar.get(Calendar.HOUR_OF_DAY));
            assertEquals("minute", TimePicker.MINUTE, calendar.get(Calendar.MINUTE));
            assertEquals("second must be cleared so the alarm fires on the minute", 0, calendar.get(Calendar.SECOND));
            assertEquals("millisecond must be cleared so the alarm fires on the minute", 0, calendar.get(Calendar.MILLISECOND));
        } finally {
            Build.VERSION.SDK_INT = oldSdk;
        }
    }
}
