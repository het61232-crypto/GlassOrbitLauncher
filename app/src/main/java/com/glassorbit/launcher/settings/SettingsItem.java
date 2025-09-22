package com.glassorbit.launcher.settings;

public class SettingsItem {
    public static final int TYPE_HEADER = 0;
    public static final int TYPE_SWITCH = 1;
    public static final int TYPE_NAVIGATION = 2;
    public static final int TYPE_ACTION = 3;
    
    private int type;
    private String title;
    private String description;
    private int iconRes;
    private boolean enabled;
    
    public SettingsItem(int type, String title, String description, int iconRes, boolean enabled) {
        this.type = type;
        this.title = title;
        this.description = description;
        this.iconRes = iconRes;
        this.enabled = enabled;
    }
    
    public int getType() {
        return type;
    }
    
    public void setType(int type) {
        this.type = type;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getIconRes() {
        return iconRes;
    }
    
    public void setIconRes(int iconRes) {
        this.iconRes = iconRes;
    }
    
    public boolean isEnabled() {
        return enabled;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}