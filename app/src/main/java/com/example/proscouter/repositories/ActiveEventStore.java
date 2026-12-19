package com.example.proscouter.repositories;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Calendar;

public class ActiveEventStore {
    private static final String PREFS_NAME = "proscout_active_event";
    private static final String KEY_EVENT_KEY = "event_key";
    private static final String KEY_EVENT_NAME = "event_name";
    private static final String KEY_EVENT_LOCATION = "event_location";
    private static final String KEY_EVENT_YEAR = "event_year";

    private static final String DEFAULT_KEY = "2025casj";
    private static final String DEFAULT_NAME = "Silicon Valley Regional";
    private static final String DEFAULT_LOCATION = "San Jose, CA";

    private final SharedPreferences prefs;

    public ActiveEventStore(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void setActiveEvent(String eventKey, String eventName, String location, int year) {
        prefs.edit()
                .putString(KEY_EVENT_KEY, eventKey)
                .putString(KEY_EVENT_NAME, eventName)
                .putString(KEY_EVENT_LOCATION, location != null ? location : "")
                .putInt(KEY_EVENT_YEAR, year)
                .apply();
    }

    public String getEventKey() {
        return prefs.getString(KEY_EVENT_KEY, DEFAULT_KEY);
    }

    public String getEventName() {
        return prefs.getString(KEY_EVENT_NAME, DEFAULT_NAME);
    }

    public String getEventLocation() {
        return prefs.getString(KEY_EVENT_LOCATION, DEFAULT_LOCATION);
    }

    public int getEventYear() {
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        return prefs.getInt(KEY_EVENT_YEAR, currentYear);
    }
}
