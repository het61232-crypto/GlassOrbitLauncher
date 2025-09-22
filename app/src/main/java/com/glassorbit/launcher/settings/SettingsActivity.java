package com.glassorbit.launcher.settings;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.glassorbit.launcher.R;
import com.glassorbit.launcher.utils.PrivacyManager;

import java.util.ArrayList;
import java.util.List;

public class SettingsActivity extends AppCompatActivity {
    
    private PrivacyManager privacyManager;
    private RecyclerView settingsRecyclerView;
    private SettingsAdapter settingsAdapter;
    private List<SettingsItem> settingsItems;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        setupSystemUI();
        initializeViews();
        setupSettings();
        
        privacyManager = new PrivacyManager(this);
    }
    
    private void setupSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat windowInsetsController = 
            WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        windowInsetsController.setSystemBarsBehavior(
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    }
    
    private void initializeViews() {
        settingsRecyclerView = findViewById(R.id.settingsRecyclerView);
        
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        
        // Setup RecyclerView
        settingsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        settingsItems = new ArrayList<>();
        settingsAdapter = new SettingsAdapter(settingsItems, this::onSettingsItemClick);
        settingsRecyclerView.setAdapter(settingsAdapter);
    }
    
    private void setupSettings() {
        settingsItems.clear();
        
        // Privacy & Security Section
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_HEADER,
            "Privacy & Security",
            "",
            R.drawable.ic_security,
            false
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_SWITCH,
            "Permission Tracking",
            "Monitor app permissions usage",
            R.drawable.ic_shield,
            privacyManager.isPermissionTrackingEnabled()
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_SWITCH,
            "Biometric Authentication",
            "Use fingerprint for app access",
            R.drawable.ic_fingerprint,
            privacyManager.isBiometricEnabled()
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_NAVIGATION,
            "Hidden Apps",
            "Manage hidden applications",
            R.drawable.ic_visibility_off,
            false
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_NAVIGATION,
            "App Permissions",
            "Review and manage app permissions",
            R.drawable.ic_security,
            false
        ));
        
        // Appearance Section
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_HEADER,
            "Appearance",
            "",
            R.drawable.ic_palette,
            false
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_NAVIGATION,
            "Themes",
            "Customize launcher appearance",
            R.drawable.ic_palette,
            false
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_NAVIGATION,
            "Wallpapers",
            "Set background wallpaper",
            R.drawable.ic_wallpaper,
            false
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_NAVIGATION,
            "Grid Size",
            "Adjust app drawer grid layout",
            R.drawable.ic_grid,
            false
        ));
        
        // Launcher Settings Section
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_HEADER,
            "Launcher Settings",
            "",
            R.drawable.ic_settings,
            false
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_SWITCH,
            "Auto-hide System Apps",
            "Hide system apps from drawer",
            R.drawable.ic_android,
            privacyManager.getPrivacySetting("hide_system_apps", true)
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_SWITCH,
            "Show Notification Badges",
            "Display notification count on app icons",
            R.drawable.ic_notifications,
            privacyManager.getPrivacySetting("show_notification_badges", true)
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_NAVIGATION,
            "Default Apps",
            "Set default applications",
            R.drawable.ic_apps,
            false
        ));
        
        // Data & Storage Section
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_HEADER,
            "Data & Storage",
            "",
            R.drawable.ic_storage,
            false
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_SWITCH,
            "Auto-clear Browser Data",
            "Clear browser data on exit",
            R.drawable.ic_browser,
            privacyManager.getPrivacySetting("auto_clear_browser", true)
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_SWITCH,
            "Encrypt Local Storage",
            "Encrypt all locally stored data",
            R.drawable.ic_lock,
            privacyManager.getPrivacySetting("encrypt_storage", true)
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_ACTION,
            "Clear All Data",
            "Remove all launcher data and settings",
            R.drawable.ic_delete,
            false
        ));
        
        // About Section
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_HEADER,
            "About",
            "",
            R.drawable.ic_info,
            false
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_NAVIGATION,
            "Version",
            "GlassOrbit Launcher v1.0.0",
            R.drawable.ic_info,
            false
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_NAVIGATION,
            "Privacy Policy",
            "View privacy policy",
            R.drawable.ic_privacy,
            false
        ));
        
        settingsItems.add(new SettingsItem(
            SettingsItem.TYPE_NAVIGATION,
            "Open Source Licenses",
            "View third-party licenses",
            R.drawable.ic_code,
            false
        ));
        
        settingsAdapter.notifyDataSetChanged();
    }
    
    private void onSettingsItemClick(SettingsItem item) {
        switch (item.getType()) {
            case SettingsItem.TYPE_SWITCH:
                handleSwitchToggle(item);
                break;
            case SettingsItem.TYPE_NAVIGATION:
                handleNavigation(item);
                break;
            case SettingsItem.TYPE_ACTION:
                handleAction(item);
                break;
        }
    }
    
    private void handleSwitchToggle(SettingsItem item) {
        boolean newValue = !item.isEnabled();
        item.setEnabled(newValue);
        
        switch (item.getTitle()) {
            case "Permission Tracking":
                privacyManager.enablePermissionTracking(newValue);
                break;
            case "Biometric Authentication":
                privacyManager.setBiometricEnabled(newValue);
                break;
            case "Auto-hide System Apps":
                privacyManager.setPrivacySetting("hide_system_apps", newValue);
                break;
            case "Show Notification Badges":
                privacyManager.setPrivacySetting("show_notification_badges", newValue);
                break;
            case "Auto-clear Browser Data":
                privacyManager.setPrivacySetting("auto_clear_browser", newValue);
                break;
            case "Encrypt Local Storage":
                privacyManager.setPrivacySetting("encrypt_storage", newValue);
                break;
        }
        
        settingsAdapter.notifyDataSetChanged();
    }
    
    private void handleNavigation(SettingsItem item) {
        Intent intent = null;
        
        switch (item.getTitle()) {
            case "Hidden Apps":
                intent = new Intent(this, HiddenAppsActivity.class);
                break;
            case "App Permissions":
                intent = new Intent(this, PermissionsActivity.class);
                break;
            case "Themes":
                intent = new Intent(this, ThemesActivity.class);
                break;
            case "Wallpapers":
                intent = new Intent(this, WallpapersActivity.class);
                break;
            case "Grid Size":
                intent = new Intent(this, GridSizeActivity.class);
                break;
            case "Default Apps":
                intent = new Intent(this, DefaultAppsActivity.class);
                break;
            case "Privacy Policy":
                intent = new Intent(this, PrivacyPolicyActivity.class);
                break;
            case "Open Source Licenses":
                intent = new Intent(this, LicensesActivity.class);
                break;
        }
        
        if (intent != null) {
            startActivity(intent);
        }
    }
    
    private void handleAction(SettingsItem item) {
        switch (item.getTitle()) {
            case "Clear All Data":
                showClearDataDialog();
                break;
        }
    }
    
    private void showClearDataDialog() {
        // Show confirmation dialog for clearing all data
        androidx.appcompat.app.AlertDialog.Builder builder = 
            new androidx.appcompat.app.AlertDialog.Builder(this, R.style.GlassmorphicDialog);
        
        builder.setTitle("Clear All Data")
               .setMessage("This will remove all launcher settings, hidden apps, and privacy data. This action cannot be undone.")
               .setPositiveButton("Clear", (dialog, which) -> {
                   privacyManager.clearAllPrivacyData();
                   // Restart launcher
                   finishAffinity();
                   System.exit(0);
               })
               .setNegativeButton("Cancel", null)
               .show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh settings in case they were changed in sub-activities
        setupSettings();
    }
}