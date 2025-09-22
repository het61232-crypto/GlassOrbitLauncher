package com.glassorbit.launcher.utils;

import android.graphics.drawable.Drawable;

public class AppInfo {
    public String packageName;
    public String activityName;
    public String label;
    public Drawable icon;
    public boolean isSystemApp;
    public boolean isBuiltIn;
    public boolean isHidden;
    public int notificationCount;
    public long lastUsed;
    public long installTime;
    public String version;
    
    public AppInfo() {
        this.isSystemApp = false;
        this.isBuiltIn = false;
        this.isHidden = false;
        this.notificationCount = 0;
        this.lastUsed = 0;
        this.installTime = System.currentTimeMillis();
        this.version = "";
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        AppInfo appInfo = (AppInfo) obj;
        return packageName != null ? packageName.equals(appInfo.packageName) : appInfo.packageName == null;
    }
    
    @Override
    public int hashCode() {
        return packageName != null ? packageName.hashCode() : 0;
    }
    
    @Override
    public String toString() {
        return "AppInfo{" +
                "packageName='" + packageName + '\'' +
                ", label='" + label + '\'' +
                ", isSystemApp=" + isSystemApp +
                ", isBuiltIn=" + isBuiltIn +
                ", isHidden=" + isHidden +
                '}';
    }
}