package com.glassorbit.launcher.launcher;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.glassorbit.launcher.R;
import com.glassorbit.launcher.browser.BrowserActivity;
import com.glassorbit.launcher.ocr.OCRActivity;
import com.glassorbit.launcher.settings.SettingsActivity;
import com.glassorbit.launcher.utils.AppInfo;
import com.glassorbit.launcher.utils.PrivacyManager;
import com.glassorbit.launcher.utils.SystemUtils;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LauncherActivity extends AppCompatActivity {
    
    private TextView timeText, dateText, brightnessText;
    private SeekBar brightnessSlider;
    private RecyclerView appsRecyclerView;
    private TextInputEditText searchEditText;
    private BottomSheetBehavior<View> bottomSheetBehavior;
    private View appDrawerBottomSheet;
    private GestureDetector gestureDetector;
    private Handler timeHandler;
    private Runnable timeRunnable;
    
    private AppsAdapter appsAdapter;
    private List<AppInfo> allApps;
    private List<AppInfo> filteredApps;
    private PrivacyManager privacyManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_launcher);
        
        setupSystemUI();
        initializeViews();
        setupBottomSheet();
        setupGestureDetector();
        setupQuickSettings();
        setupTimeUpdater();
        loadApps();
        
        privacyManager = new PrivacyManager(this);
    }
    
    private void setupSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat windowInsetsController = 
            WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        windowInsetsController.setSystemBarsBehavior(
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars());
    }
    
    private void initializeViews() {
        timeText = findViewById(R.id.timeText);
        dateText = findViewById(R.id.dateText);
        brightnessText = findViewById(R.id.brightnessText);
        brightnessSlider = findViewById(R.id.brightnessSlider);
        appsRecyclerView = findViewById(R.id.appsRecyclerView);
        searchEditText = findViewById(R.id.searchEditText);
        appDrawerBottomSheet = findViewById(R.id.appDrawerBottomSheet);
        
        // Quick access buttons
        findViewById(R.id.browserQuickAccess).setOnClickListener(v -> 
            startActivity(new Intent(this, BrowserActivity.class)));
        findViewById(R.id.ocrQuickAccess).setOnClickListener(v -> 
            startActivity(new Intent(this, OCRActivity.class)));
        findViewById(R.id.settingsQuickAccess).setOnClickListener(v -> 
            startActivity(new Intent(this, SettingsActivity.class)));
        
        // Search functionality
        findViewById(R.id.searchButton).setOnClickListener(v -> toggleSearch());
        findViewById(R.id.backButton).setOnClickListener(v -> hideAppDrawer());
        
        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            filterApps(searchEditText.getText().toString());
            return true;
        });
    }
    
    private void setupBottomSheet() {
        bottomSheetBehavior = BottomSheetBehavior.from(appDrawerBottomSheet);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
        bottomSheetBehavior.setPeekHeight(0);
        bottomSheetBehavior.setHideable(true);
        
        bottomSheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
            @Override
            public void onStateChanged(View bottomSheet, int newState) {
                if (newState == BottomSheetBehavior.STATE_HIDDEN) {
                    hideSearch();
                }
            }
            
            @Override
            public void onSlide(View bottomSheet, float slideOffset) {
                // Add blur effect to background based on slide offset
                float alpha = Math.max(0, slideOffset);
                findViewById(R.id.homeScreenContent).setAlpha(1 - (alpha * 0.3f));
            }
        });
    }
    
    private void setupGestureDetector() {
        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                if (e1.getY() - e2.getY() > 100 && Math.abs(velocityY) > 100) {
                    showAppDrawer();
                    return true;
                }
                return false;
            }
        });
        
        findViewById(R.id.homeScreenContent).setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            return false;
        });
    }
    
    private void setupQuickSettings() {
        // Brightness slider
        brightnessSlider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    brightnessText.setText(progress + "%");
                    SystemUtils.setBrightness(LauncherActivity.this, progress);
                }
            }
            
            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}
            
            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        
        // Initialize brightness
        int currentBrightness = SystemUtils.getBrightness(this);
        brightnessSlider.setProgress(currentBrightness);
        brightnessText.setText(currentBrightness + "%");
        
        // Quick settings toggles
        setupToggleButton(R.id.wifiToggle, () -> SystemUtils.toggleWifi(this));
        setupToggleButton(R.id.bluetoothToggle, () -> SystemUtils.toggleBluetooth(this));
        setupToggleButton(R.id.flashlightToggle, () -> SystemUtils.toggleFlashlight(this));
        setupToggleButton(R.id.autoRotateToggle, () -> SystemUtils.toggleAutoRotate(this));
        setupToggleButton(R.id.silentToggle, () -> SystemUtils.toggleSilentMode(this));
        setupToggleButton(R.id.airplaneToggle, () -> SystemUtils.toggleAirplaneMode(this));
        setupToggleButton(R.id.darkThemeToggle, () -> {
            // Dark theme is always on in this launcher
        });
    }
    
    private void setupToggleButton(int buttonId, Runnable action) {
        findViewById(buttonId).setOnClickListener(v -> {
            action.run();
            animateButtonPress(v);
        });
    }
    
    private void animateButtonPress(View view) {
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 0.95f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 0.95f, 1f);
        scaleX.setDuration(150);
        scaleY.setDuration(150);
        scaleX.setInterpolator(new DecelerateInterpolator());
        scaleY.setInterpolator(new DecelerateInterpolator());
        scaleX.start();
        scaleY.start();
    }
    
    private void setupTimeUpdater() {
        timeHandler = new Handler(Looper.getMainLooper());
        timeRunnable = new Runnable() {
            @Override
            public void run() {
                updateTimeAndDate();
                timeHandler.postDelayed(this, 1000);
            }
        };
        timeHandler.post(timeRunnable);
    }
    
    private void updateTimeAndDate() {
        Date now = new Date();
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault());
        
        timeText.setText(timeFormat.format(now));
        dateText.setText(dateFormat.format(now));
    }
    
    private void loadApps() {
        allApps = new ArrayList<>();
        filteredApps = new ArrayList<>();
        
        // Add built-in apps first
        addBuiltInApps();
        
        // Load installed apps
        PackageManager pm = getPackageManager();
        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = pm.queryIntentActivities(mainIntent, 0);
        
        for (ResolveInfo app : apps) {
            String packageName = app.activityInfo.packageName;
            
            // Skip our own launcher
            if (packageName.equals(getPackageName())) {
                continue;
            }
            
            AppInfo appInfo = new AppInfo();
            appInfo.packageName = packageName;
            appInfo.activityName = app.activityInfo.name;
            appInfo.label = app.loadLabel(pm).toString();
            appInfo.icon = app.loadIcon(pm);
            appInfo.isSystemApp = (app.activityInfo.applicationInfo.flags & 
                android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0;
            
            allApps.add(appInfo);
        }
        
        filteredApps.addAll(allApps);
        setupRecyclerView();
    }
    
    private void addBuiltInApps() {
        // Add built-in apps to the list
        String[] builtInApps = {
            "Private Browser", "OCR Scanner", "Settings", "Camera", 
            "Calculator", "Music", "Video", "Messages", "Phone", "Mail"
        };
        
        String[] builtInPackages = {
            "browser", "ocr", "settings", "camera",
            "calculator", "music", "video", "messages", "dialer", "mail"
        };
        
        for (int i = 0; i < builtInApps.length; i++) {
            AppInfo appInfo = new AppInfo();
            appInfo.packageName = getPackageName() + "." + builtInPackages[i];
            appInfo.label = builtInApps[i];
            appInfo.isBuiltIn = true;
            appInfo.isSystemApp = false;
            
            // Set appropriate icons (will be created later)
            int iconRes = getResources().getIdentifier("ic_" + builtInPackages[i], 
                "drawable", getPackageName());
            if (iconRes != 0) {
                appInfo.icon = getDrawable(iconRes);
            }
            
            allApps.add(appInfo);
        }
    }
    
    private void setupRecyclerView() {
        GridLayoutManager layoutManager = new GridLayoutManager(this, 4);
        appsRecyclerView.setLayoutManager(layoutManager);
        
        appsAdapter = new AppsAdapter(filteredApps, this::onAppClick, this::onAppLongClick);
        appsRecyclerView.setAdapter(appsAdapter);
    }
    
    private void onAppClick(AppInfo appInfo) {
        if (appInfo.isBuiltIn) {
            launchBuiltInApp(appInfo);
        } else {
            launchExternalApp(appInfo);
        }
        hideAppDrawer();
    }
    
    private void onAppLongClick(AppInfo appInfo) {
        // Show app info dialog with privacy controls
        AppInfoDialog dialog = new AppInfoDialog(this, appInfo, privacyManager);
        dialog.show();
    }
    
    private void launchBuiltInApp(AppInfo appInfo) {
        Intent intent = null;
        String packageSuffix = appInfo.packageName.substring(appInfo.packageName.lastIndexOf('.') + 1);
        
        switch (packageSuffix) {
            case "browser":
                intent = new Intent(this, BrowserActivity.class);
                break;
            case "ocr":
                intent = new Intent(this, OCRActivity.class);
                break;
            case "settings":
                intent = new Intent(this, SettingsActivity.class);
                break;
            // Add other built-in apps as they are implemented
        }
        
        if (intent != null) {
            startActivity(intent);
        }
    }
    
    private void launchExternalApp(AppInfo appInfo) {
        Intent intent = new Intent();
        intent.setClassName(appInfo.packageName, appInfo.activityName);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        
        try {
            startActivity(intent);
        } catch (Exception e) {
            // Handle app launch failure
        }
    }
    
    private void showAppDrawer() {
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
    }
    
    private void hideAppDrawer() {
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
    }
    
    private void toggleSearch() {
        View searchLayout = findViewById(R.id.searchInputLayout);
        if (searchLayout.getVisibility() == View.GONE) {
            searchLayout.setVisibility(View.VISIBLE);
            searchEditText.requestFocus();
        } else {
            hideSearch();
        }
    }
    
    private void hideSearch() {
        findViewById(R.id.searchInputLayout).setVisibility(View.GONE);
        searchEditText.setText("");
        filterApps("");
    }
    
    private void filterApps(String query) {
        filteredApps.clear();
        
        if (query.isEmpty()) {
            filteredApps.addAll(allApps);
        } else {
            String lowerQuery = query.toLowerCase();
            for (AppInfo app : allApps) {
                if (app.label.toLowerCase().contains(lowerQuery)) {
                    filteredApps.add(app);
                }
            }
        }
        
        appsAdapter.notifyDataSetChanged();
    }
    
    @Override
    public void onBackPressed() {
        if (bottomSheetBehavior.getState() != BottomSheetBehavior.STATE_HIDDEN) {
            hideAppDrawer();
        } else {
            // Don't call super.onBackPressed() to prevent going to previous launcher
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (timeHandler != null && timeRunnable != null) {
            timeHandler.post(timeRunnable);
        }
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        if (timeHandler != null && timeRunnable != null) {
            timeHandler.removeCallbacks(timeRunnable);
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timeHandler != null) {
            timeHandler.removeCallbacksAndMessages(null);
        }
    }
}