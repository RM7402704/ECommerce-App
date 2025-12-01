package com.example.ecommerceapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import android.widget.Switch;
import android.widget.CompoundButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SettingsActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "AppSettings";
    private static final String KEY_DARK_MODE = "dark_mode";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Apply saved theme
        applySavedTheme();

        // Find Views
        var layoutProfile = findViewById(R.id.layout_profile);
        var layoutOrders = findViewById(R.id.layout_orders);
        var layoutAddress = findViewById(R.id.layout_address);
        var layoutSupport = findViewById(R.id.layout_support);
        var layoutAbout = findViewById(R.id.layout_about);

        // YE LINE FIX KI GAYI HAI
        Switch switchDarkMode = findViewById(R.id.switch_dark_mode);

        var btnLogout = findViewById(R.id.btn_logout);

        // Toast Actions
        layoutProfile.setOnClickListener(v -> Toast.makeText(this, "Edit Profile Clicked", Toast.LENGTH_SHORT).show());
        layoutOrders.setOnClickListener(v -> Toast.makeText(this, "My Orders Clicked", Toast.LENGTH_SHORT).show());
        layoutAddress.setOnClickListener(v -> Toast.makeText(this, "Manage Address Clicked", Toast.LENGTH_SHORT).show());
        layoutSupport.setOnClickListener(v -> Toast.makeText(this, "Customer Support Clicked", Toast.LENGTH_SHORT).show());
        layoutAbout.setOnClickListener(v -> Toast.makeText(this, "About App: v1.0.0", Toast.LENGTH_SHORT).show());

        // Dark Mode Toggle
        switchDarkMode.setChecked(isDarkModeEnabled());
        switchDarkMode.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                saveDarkMode(isChecked);
                applyTheme(isChecked);
            }
        });

        // Logout
        btnLogout.setOnClickListener(v -> logout());

        // Edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.scroll_settings), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    private boolean isDarkModeEnabled() {
        return getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getBoolean(KEY_DARK_MODE, false);
    }

    private void saveDarkMode(boolean enabled) {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_DARK_MODE, enabled)
                .apply();
    }

    private void applyTheme(boolean darkMode) {
        AppCompatDelegate.setDefaultNightMode(
                darkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    private void applySavedTheme() {
        boolean darkMode = isDarkModeEnabled();
        AppCompatDelegate.setDefaultNightMode(
                darkMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    private void logout() {
        getSharedPreferences("UserPrefs", MODE_PRIVATE).edit().clear().apply();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, RegistrationActivity.class));
        finishAffinity();
    }
}