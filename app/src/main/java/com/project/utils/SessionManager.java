package com.project.utils;

import android.content.Context;
import android.content.SharedPreferences;


public class SessionManager {

    private static final String PREF = "session";
    private static final String KEY_USER_ID = "userId";
    public static final long NO_USER = -1;

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public void login(long userId) {
        prefs.edit().putLong(KEY_USER_ID, userId).apply();
    }

    public long getUserId() {
//        return prefs.getLong(KEY_USER_ID, NO_USER);
        return 1;
    }

    public boolean isLoggedIn() {
        return getUserId() != NO_USER;
    }

    public void logout() {
        prefs.edit().remove(KEY_USER_ID).apply();
    }
}
