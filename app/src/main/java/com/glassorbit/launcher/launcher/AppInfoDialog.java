package com.glassorbit.launcher.launcher;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PermissionInfo;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.LifecycleOwner;

import com.glassorbit.launcher.R;
import com.glassorbit.launcher.utils.AppInfo;
import com.glassorbit.launcher.utils.PrivacyManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.Executor;

public class AppInfoDialog extends Dialog {
    
    private AppInfo appInfo;
    private PrivacyManager privacyManager;
    private Context context;
    
    public AppInfoDialog(@NonNull Context context, AppInfo appInfo, PrivacyManager privacyManager) {
        super(context, R.style.GlassmorphicDialog);
        this.context = context;
        this.appInfo = appInfo;
        this.privacyManager = privacyManager;
    }
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_app_info);
        
        setupViews();
        loadAppInfo();
        setupPrivacyControls();
    }
    
    private void setupViews() {
        ImageView appIcon = findViewById(R.id.dialogAppIcon);
        TextView appName = findViewById(R.id.dialogAppName);
        TextView packageName = findViewById(R.id.dialogPackageName);
        
        if (appInfo.icon != null) {
            appIcon.setImageDrawable(appInfo.icon);
        }
        appName.setText(appInfo.label);
        packageName.setText(appInfo.packageName);
        
        // Close button
        findViewById(R.id.closeButton).setOnClickListener(v -> dismiss());
        
        // App settings button
        findViewById(R.id.appSettingsButton).setOnClickListener(v -> openAppSettings());
        
        // Uninstall button (only for non-system apps)
        Button uninstallButton = findViewById(R.id.uninstallButton);
        if (appInfo.isSystemApp || appInfo.isBuiltIn) {
            uninstallButton.setVisibility(View.GONE);
        } else {
            uninstallButton.setOnClickListener(v -> uninstallApp());
        }
    }
    
    private void loadAppInfo() {
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo packageInfo = pm.getPackageInfo(appInfo.packageName, PackageManager.GET_PERMISSIONS);
            
            // App version
            TextView versionText = findViewById(R.id.appVersion);
            versionText.setText("Version: " + packageInfo.versionName);
            
            // Install date
            TextView installDateText = findViewById(R.id.installDate);
            Date installDate = new Date(packageInfo.firstInstallTime);
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            installDateText.setText("Installed: " + dateFormat.format(installDate));
            
            // Last used
            TextView lastUsedText = findViewById(R.id.lastUsed);
            long lastUsed = privacyManager.getAppLastUsed(appInfo.packageName);
            if (lastUsed > 0) {
                Date lastUsedDate = new Date(lastUsed);
                lastUsedText.setText("Last used: " + dateFormat.format(lastUsedDate));
            } else {
                lastUsedText.setText("Last used: Never");
            }
            
            // Usage count
            TextView usageCountText = findViewById(R.id.usageCount);
            long usageCount = privacyManager.getAppUsageCount(appInfo.packageName);
            usageCountText.setText("Opened: " + usageCount + " times");
            
            // Load permissions
            loadPermissions(packageInfo);
            
        } catch (PackageManager.NameNotFoundException e) {
            // Handle built-in apps or apps that don't exist
            findViewById(R.id.appVersion).setVisibility(View.GONE);
            findViewById(R.id.installDate).setVisibility(View.GONE);
        }
    }
    
    private void loadPermissions(PackageInfo packageInfo) {
        LinearLayout permissionsLayout = findViewById(R.id.permissionsLayout);
        permissionsLayout.removeAllViews();
        
        if (packageInfo.requestedPermissions != null) {
            for (String permission : packageInfo.requestedPermissions) {
                addPermissionView(permissionsLayout, permission);
            }
        }
        
        if (permissionsLayout.getChildCount() == 0) {
            TextView noPermissions = new TextView(context);
            noPermissions.setText("No special permissions required");
            noPermissions.setTextColor(context.getColor(R.color.text_secondary));
            permissionsLayout.addView(noPermissions);
        }
    }
    
    private void addPermissionView(LinearLayout parent, String permission) {
        View permissionView = getLayoutInflater().inflate(R.layout.item_permission, parent, false);
        
        TextView permissionName = permissionView.findViewById(R.id.permissionName);
        TextView permissionDescription = permissionView.findViewById(R.id.permissionDescription);
        ImageView permissionIcon = permissionView.findViewById(R.id.permissionIcon);
        
        // Get human-readable permission name and description
        String[] permissionInfo = getPermissionInfo(permission);
        permissionName.setText(permissionInfo[0]);
        permissionDescription.setText(permissionInfo[1]);
        
        // Set appropriate icon
        permissionIcon.setImageResource(getPermissionIcon(permission));
        
        parent.addView(permissionView);
    }
    
    private String[] getPermissionInfo(String permission) {
        switch (permission) {
            case "android.permission.CAMERA":
                return new String[]{"Camera", "Take pictures and record videos"};
            case "android.permission.RECORD_AUDIO":
                return new String[]{"Microphone", "Record audio"};
            case "android.permission.READ_EXTERNAL_STORAGE":
                return new String[]{"Storage", "Read files from storage"};
            case "android.permission.WRITE_EXTERNAL_STORAGE":
                return new String[]{"Storage", "Write files to storage"};
            case "android.permission.ACCESS_FINE_LOCATION":
                return new String[]{"Location", "Access precise location"};
            case "android.permission.ACCESS_COARSE_LOCATION":
                return new String[]{"Location", "Access approximate location"};
            case "android.permission.READ_CONTACTS":
                return new String[]{"Contacts", "Read your contacts"};
            case "android.permission.WRITE_CONTACTS":
                return new String[]{"Contacts", "Modify your contacts"};
            case "android.permission.READ_SMS":
                return new String[]{"SMS", "Read text messages"};
            case "android.permission.SEND_SMS":
                return new String[]{"SMS", "Send text messages"};
            case "android.permission.CALL_PHONE":
                return new String[]{"Phone", "Make phone calls"};
            case "android.permission.READ_PHONE_STATE":
                return new String[]{"Phone", "Read phone status and identity"};
            case "android.permission.INTERNET":
                return new String[]{"Network", "Full network access"};
            default:
                String simpleName = permission.substring(permission.lastIndexOf('.') + 1);
                return new String[]{simpleName, "System permission"};
        }
    }
    
    private int getPermissionIcon(String permission) {
        if (permission.contains("CAMERA")) return R.drawable.ic_camera;
        if (permission.contains("AUDIO") || permission.contains("MICROPHONE")) return R.drawable.ic_mic;
        if (permission.contains("STORAGE")) return R.drawable.ic_storage;
        if (permission.contains("LOCATION")) return R.drawable.ic_location;
        if (permission.contains("CONTACT")) return R.drawable.ic_contacts;
        if (permission.contains("SMS")) return R.drawable.ic_messages;
        if (permission.contains("PHONE") || permission.contains("CALL")) return R.drawable.ic_phone;
        if (permission.contains("INTERNET") || permission.contains("NETWORK")) return R.drawable.ic_network;
        return R.drawable.ic_security;
    }
    
    private void setupPrivacyControls() {
        // Hide app toggle
        Switch hideAppSwitch = findViewById(R.id.hideAppSwitch);
        hideAppSwitch.setChecked(privacyManager.isAppHidden(appInfo.packageName));
        hideAppSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                showBiometricPrompt(() -> {
                    privacyManager.hideApp(appInfo.packageName);
                    appInfo.isHidden = true;
                });
            } else {
                privacyManager.unhideApp(appInfo.packageName);
                appInfo.isHidden = false;
            }
        });
        
        // App lock toggle
        Switch appLockSwitch = findViewById(R.id.appLockSwitch);
        appLockSwitch.setChecked(privacyManager.isAppLockEnabled(appInfo.packageName));
        appLockSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                showBiometricPrompt(() -> privacyManager.setAppLockEnabled(appInfo.packageName, true));
            } else {
                privacyManager.setAppLockEnabled(appInfo.packageName, false);
            }
        });
        
        // Hide notifications toggle
        Switch hideNotificationsSwitch = findViewById(R.id.hideNotificationsSwitch);
        hideNotificationsSwitch.setChecked(privacyManager.shouldHideNotifications(appInfo.packageName));
        hideNotificationsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> 
            privacyManager.setNotificationPrivacy(appInfo.packageName, isChecked));
        
        // Clear app data button
        findViewById(R.id.clearDataButton).setOnClickListener(v -> {
            showBiometricPrompt(() -> {
                privacyManager.clearAppData(appInfo.packageName);
                dismiss();
            });
        });
    }
    
    private void showBiometricPrompt(Runnable onSuccess) {
        if (!(context instanceof FragmentActivity)) {
            onSuccess.run();
            return;
        }
        
        FragmentActivity activity = (FragmentActivity) context;
        Executor executor = ContextCompat.getMainExecutor(context);
        
        BiometricPrompt biometricPrompt = new BiometricPrompt(activity, executor,
                new BiometricPrompt.AuthenticationCallback() {
                    @Override
                    public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                        super.onAuthenticationSucceeded(result);
                        onSuccess.run();
                    }
                    
                    @Override
                    public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                        super.onAuthenticationError(errorCode, errString);
                        // Handle authentication error
                    }
                });
        
        BiometricPrompt.PromptInfo promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Authenticate")
                .setSubtitle("Use your fingerprint to confirm this action")
                .setNegativeButtonText("Cancel")
                .build();
        
        biometricPrompt.authenticate(promptInfo);
    }
    
    private void openAppSettings() {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", appInfo.packageName, null);
        intent.setData(uri);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
        dismiss();
    }
    
    private void uninstallApp() {
        Intent intent = new Intent(Intent.ACTION_DELETE);
        intent.setData(Uri.parse("package:" + appInfo.packageName));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
        dismiss();
    }
}