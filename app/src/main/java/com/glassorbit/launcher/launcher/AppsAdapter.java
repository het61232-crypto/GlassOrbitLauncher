package com.glassorbit.launcher.launcher;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.glassorbit.launcher.R;
import com.glassorbit.launcher.utils.AppInfo;

import java.util.List;

public class AppsAdapter extends RecyclerView.Adapter<AppsAdapter.AppViewHolder> {
    
    private List<AppInfo> apps;
    private OnAppClickListener onAppClickListener;
    private OnAppLongClickListener onAppLongClickListener;
    
    public interface OnAppClickListener {
        void onAppClick(AppInfo appInfo);
    }
    
    public interface OnAppLongClickListener {
        void onAppLongClick(AppInfo appInfo);
    }
    
    public AppsAdapter(List<AppInfo> apps, OnAppClickListener clickListener, OnAppLongClickListener longClickListener) {
        this.apps = apps;
        this.onAppClickListener = clickListener;
        this.onAppLongClickListener = longClickListener;
    }
    
    @NonNull
    @Override
    public AppViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_app, parent, false);
        return new AppViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull AppViewHolder holder, int position) {
        AppInfo app = apps.get(position);
        holder.bind(app);
    }
    
    @Override
    public int getItemCount() {
        return apps.size();
    }
    
    class AppViewHolder extends RecyclerView.ViewHolder {
        private ImageView appIcon;
        private TextView appName;
        private ImageView hiddenIndicator;
        private TextView notificationBadge;
        
        public AppViewHolder(@NonNull View itemView) {
            super(itemView);
            appIcon = itemView.findViewById(R.id.appIcon);
            appName = itemView.findViewById(R.id.appName);
            hiddenIndicator = itemView.findViewById(R.id.hiddenIndicator);
            notificationBadge = itemView.findViewById(R.id.notificationBadge);
        }
        
        public void bind(AppInfo app) {
            appName.setText(app.label);
            
            if (app.icon != null) {
                appIcon.setImageDrawable(app.icon);
            } else {
                // Set default icon based on app type
                if (app.isBuiltIn) {
                    appIcon.setImageResource(getBuiltInAppIcon(app.packageName));
                } else {
                    appIcon.setImageResource(R.drawable.ic_default_app);
                }
            }
            
            // Show/hide hidden indicator
            hiddenIndicator.setVisibility(app.isHidden ? View.VISIBLE : View.GONE);
            
            // Show/hide notification badge
            if (app.notificationCount > 0) {
                notificationBadge.setVisibility(View.VISIBLE);
                notificationBadge.setText(app.notificationCount > 99 ? "99+" : String.valueOf(app.notificationCount));
            } else {
                notificationBadge.setVisibility(View.GONE);
            }
            
            // Set click listeners
            itemView.setOnClickListener(v -> {
                if (onAppClickListener != null) {
                    onAppClickListener.onAppClick(app);
                }
            });
            
            itemView.setOnLongClickListener(v -> {
                if (onAppLongClickListener != null) {
                    onAppLongClickListener.onAppLongClick(app);
                }
                return true;
            });
        }
        
        private int getBuiltInAppIcon(String packageName) {
            String suffix = packageName.substring(packageName.lastIndexOf('.') + 1);
            switch (suffix) {
                case "browser": return R.drawable.ic_browser;
                case "ocr": return R.drawable.ic_ocr;
                case "settings": return R.drawable.ic_settings;
                case "camera": return R.drawable.ic_camera;
                case "calculator": return R.drawable.ic_calculator;
                case "music": return R.drawable.ic_music;
                case "video": return R.drawable.ic_video;
                case "messages": return R.drawable.ic_messages;
                case "dialer": return R.drawable.ic_phone;
                case "mail": return R.drawable.ic_mail;
                default: return R.drawable.ic_default_app;
            }
        }
    }
}