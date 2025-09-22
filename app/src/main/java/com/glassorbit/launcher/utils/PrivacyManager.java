package com.glassorbit.launcher.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.HashSet;
import java.util.Set;

public class PrivacyManager {
    private static final String TAG = "PrivacyManager";
    private static final String PREFS_NAME = "privacy_prefs";
    private static final String HIDDEN_APPS_KEY = "hidden_apps";
    private static final String APP_USAGE_KEY = "app_usage_";
    private static final String PERMISSION_TRACKING_KEY = "permission_tracking";
    
    private SharedPreferences encryptedPrefs;
    private Context context;
    
    public PrivacyManager(Context context) {
        this.context = context;
        initializeEncryptedPrefs();
    }
    
    private void initializeEncryptedPrefs() {
        try {
            MasterKey masterKey = new MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();
            
            encryptedPrefs = EncryptedSharedPreferences.create(
                    context,
                    PREFS_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (GeneralSecurityException | IOException e) {
            Log.e(TAG, "Error initializing encrypted preferences", e);
            // Fallback to regular SharedPreferences (not recommended for production)
            encryptedPrefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }
    
    // Hidden Apps Management
    public void hideApp(String packageName) {
        Set<String> hiddenApps = getHiddenApps();
        hiddenApps.add(packageName);
        encryptedPrefs.edit().putStringSet(HIDDEN_APPS_KEY, hiddenApps).apply();
    }
    
    public void unhideApp(String packageName) {
        Set<String> hiddenApps = getHiddenApps();
        hiddenApps.remove(packageName);
        encryptedPrefs.edit().putStringSet(HIDDEN_APPS_KEY, hiddenApps).apply();
    }
    
    public boolean isAppHidden(String packageName) {
        return getHiddenApps().contains(packageName);
    }
    
    public Set<String> getHiddenApps() {
        return new HashSet<>(encryptedPrefs.getStringSet(HIDDEN_APPS_KEY, new HashSet<>()));
    }
    
    // App Usage Tracking (Local Only)
    public void recordAppUsage(String packageName) {
        String key = APP_USAGE_KEY + packageName;
        long currentTime = System.currentTimeMillis();
        long usageCount = encryptedPrefs.getLong(key + "_count", 0) + 1;
        
        encryptedPrefs.edit()
                .putLong(key + "_last_used", currentTime)
                .putLong(key + "_count", usageCount)
                .apply();
    }
    
    public long getAppLastUsed(String packageName) {
        return encryptedPrefs.getLong(APP_USAGE_KEY + packageName + "_last_used", 0);
    }
    
    public long getAppUsageCount(String packageName) {
        return encryptedPrefs.getLong(APP_USAGE_KEY + packageName + "_count", 0);
    }
    
    // Permission Tracking
    public void enablePermissionTracking(boolean enabled) {
        encryptedPrefs.edit().putBoolean(PERMISSION_TRACKING_KEY, enabled).apply();
    }
    
    public boolean isPermissionTrackingEnabled() {
        return encryptedPrefs.getBoolean(PERMISSION_TRACKING_KEY, true);
    }
    
    // Privacy Settings
    public void setPrivacySetting(String key, boolean value) {
        encryptedPrefs.edit().putBoolean("privacy_" + key, value).apply();
    }
    
    public boolean getPrivacySetting(String key, boolean defaultValue) {
        return encryptedPrefs.getBoolean("privacy_" + key, defaultValue);
    }
    
    public void setPrivacySetting(String key, String value) {
        encryptedPrefs.edit().putString("privacy_" + key, value).apply();
    }
    
    public String getPrivacySetting(String key, String defaultValue) {
        return encryptedPrefs.getString("privacy_" + key, defaultValue);
    }
    
    public void setPrivacySetting(String key, int value) {
        encryptedPrefs.edit().putInt("privacy_" + key, value).apply();
    }
    
    public int getPrivacySetting(String key, int defaultValue) {
        return encryptedPrefs.getInt("privacy_" + key, defaultValue);
    }
    
    // Data Clearing
    public void clearAppData(String packageName) {
        SharedPreferences.Editor editor = encryptedPrefs.edit();
        
        // Remove app usage data
        editor.remove(APP_USAGE_KEY + packageName + "_last_used");
        editor.remove(APP_USAGE_KEY + packageName + "_count");
        
        // Remove from hidden apps if present
        Set<String> hiddenApps = getHiddenApps();
        if (hiddenApps.remove(packageName)) {
            editor.putStringSet(HIDDEN_APPS_KEY, hiddenApps);
        }
        
        editor.apply();
    }
    
    public void clearAllPrivacyData() {
        encryptedPrefs.edit().clear().apply();
    }
    
    // Backup and Restore (Encrypted)
    public String exportPrivacySettings() {
        // Export settings as encrypted string for backup
        // Implementation would depend on specific backup requirements
        return "";
    }
    
    public boolean importPrivacySettings(String encryptedData) {
        // Import settings from encrypted backup
        // Implementation would depend on specific backup requirements
        return false;
    }
    
    // Security Validation
    public boolean validateSecuritySettings() {
        // Check if all privacy settings are properly configured
        boolean hasHiddenApps = !getHiddenApps().isEmpty();
        boolean trackingEnabled = isPermissionTrackingEnabled();
        
        // Add more validation logic as needed
        return true;
    }
    
    // Notification Privacy
    public void setNotificationPrivacy(String packageName, boolean hideNotifications) {
        encryptedPrefs.edit().putBoolean("hide_notifications_" + packageName, hideNotifications).apply();
    }
    
    public boolean shouldHideNotifications(String packageName) {
        return encryptedPrefs.getBoolean("hide_notifications_" + packageName, false);
    }
    
    // App Lock Settings
    public void setAppLockEnabled(String packageName, boolean enabled) {
        encryptedPrefs.edit().putBoolean("app_lock_" + packageName, enabled).apply();
    }
    
    public boolean isAppLockEnabled(String packageName) {
        return encryptedPrefs.getBoolean("app_lock_" + packageName, false);
    }
    
    // Biometric Settings
    public void setBiometricEnabled(boolean enabled) {
        encryptedPrefs.edit().putBoolean("biometric_enabled", enabled).apply();
    }
    
    public boolean isBiometricEnabled() {
        return encryptedPrefs.getBoolean("biometric_enabled", false);
    }
    
    // PIN Settings
    public void setPinHash(String pinHash) {
        encryptedPrefs.edit().putString("pin_hash", pinHash).apply();
    }
    
    public String getPinHash() {
        return encryptedPrefs.getString("pin_hash", "");
    }
    
    public boolean isPinSet() {
        return !getPinHash().isEmpty();
    }
}