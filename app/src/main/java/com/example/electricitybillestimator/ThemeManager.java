package com.example.electricitybillestimator;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * ThemeManager.java
 * Saves and loads the selected theme across all activities
 * using SharedPreferences.
 */
public class ThemeManager {

    private static final String PREF_NAME  = "theme_prefs";
    private static final String KEY_THEME  = "is_dark_red";

    // Save theme choice
    public static void saveTheme(Context context, boolean isDarkRed) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_THEME, isDarkRed).apply();
    }

    // Load theme choice (default = dark red)
    public static boolean isDarkRed(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_THEME, true);
    }
}