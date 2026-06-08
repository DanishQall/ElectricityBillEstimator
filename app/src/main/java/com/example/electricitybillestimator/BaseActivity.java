package com.example.electricitybillestimator;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

/**
 * BaseActivity.java
 * All activities extend this class.
 * Automatically applies the saved theme on every screen.
 */
public class BaseActivity extends AppCompatActivity {

    protected boolean isDarkRed;

    // Primary colors for each theme
    protected int primaryColor;
    protected int primaryDarkColor;
    protected int backgroundColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        isDarkRed = ThemeManager.isDarkRed(this);
        loadThemeColors();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload theme every time activity comes to foreground
        isDarkRed = ThemeManager.isDarkRed(this);
        loadThemeColors();
        applyBaseTheme();
    }

    // Load colors based on current theme
    protected void loadThemeColors() {
        if (isDarkRed) {
            primaryColor     = getResources().getColor(R.color.colorPrimary, null);
            primaryDarkColor = getResources().getColor(R.color.colorPrimaryDark, null);
            backgroundColor  = getResources().getColor(R.color.colorBackground, null);
        } else {
            primaryColor     = getResources().getColor(R.color.colorPrimaryYellow, null);
            primaryDarkColor = getResources().getColor(R.color.colorPrimaryDarkYellow, null);
            backgroundColor  = getResources().getColor(R.color.colorBackgroundYellow, null);
        }
    }

    // Apply base theme elements common to all activities
    protected void applyBaseTheme() {
        // Action bar color
        if (getSupportActionBar() != null) {
            getSupportActionBar().setBackgroundDrawable(
                    new android.graphics.drawable.ColorDrawable(primaryColor));
        }
        // Status bar color
        getWindow().setStatusBarColor(primaryDarkColor);
        // Screen background
        getWindow().getDecorView().setBackgroundColor(backgroundColor);
    }
}