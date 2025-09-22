package com.glassorbit.launcher.settings;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.glassorbit.launcher.R;

import java.util.List;

public class SettingsAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    
    private List<SettingsItem> items;
    private OnSettingsItemClickListener listener;
    
    public interface OnSettingsItemClickListener {
        void onSettingsItemClick(SettingsItem item);
    }
    
    public SettingsAdapter(List<SettingsItem> items, OnSettingsItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }
    
    @Override
    public int getItemViewType(int position) {
        return items.get(position).getType();
    }
    
    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        
        switch (viewType) {
            case SettingsItem.TYPE_HEADER:
                return new HeaderViewHolder(inflater.inflate(R.layout.item_settings_header, parent, false));
            case SettingsItem.TYPE_SWITCH:
                return new SwitchViewHolder(inflater.inflate(R.layout.item_settings_switch, parent, false));
            case SettingsItem.TYPE_NAVIGATION:
            case SettingsItem.TYPE_ACTION:
            default:
                return new NavigationViewHolder(inflater.inflate(R.layout.item_settings_navigation, parent, false));
        }
    }
    
    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        SettingsItem item = items.get(position);
        
        switch (holder.getItemViewType()) {
            case SettingsItem.TYPE_HEADER:
                ((HeaderViewHolder) holder).bind(item);
                break;
            case SettingsItem.TYPE_SWITCH:
                ((SwitchViewHolder) holder).bind(item, listener);
                break;
            case SettingsItem.TYPE_NAVIGATION:
            case SettingsItem.TYPE_ACTION:
                ((NavigationViewHolder) holder).bind(item, listener);
                break;
        }
    }
    
    @Override
    public int getItemCount() {
        return items.size();
    }
    
    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        private TextView titleText;
        
        public HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.headerTitle);
        }
        
        public void bind(SettingsItem item) {
            titleText.setText(item.getTitle());
        }
    }
    
    static class SwitchViewHolder extends RecyclerView.ViewHolder {
        private ImageView iconView;
        private TextView titleText;
        private TextView descriptionText;
        private Switch switchView;
        
        public SwitchViewHolder(@NonNull View itemView) {
            super(itemView);
            iconView = itemView.findViewById(R.id.settingsIcon);
            titleText = itemView.findViewById(R.id.settingsTitle);
            descriptionText = itemView.findViewById(R.id.settingsDescription);
            switchView = itemView.findViewById(R.id.settingsSwitch);
        }
        
        public void bind(SettingsItem item, OnSettingsItemClickListener listener) {
            iconView.setImageResource(item.getIconRes());
            titleText.setText(item.getTitle());
            descriptionText.setText(item.getDescription());
            switchView.setChecked(item.isEnabled());
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSettingsItemClick(item);
                }
            });
            
            switchView.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null && buttonView.isPressed()) {
                    listener.onSettingsItemClick(item);
                }
            });
        }
    }
    
    static class NavigationViewHolder extends RecyclerView.ViewHolder {
        private ImageView iconView;
        private TextView titleText;
        private TextView descriptionText;
        private ImageView arrowView;
        
        public NavigationViewHolder(@NonNull View itemView) {
            super(itemView);
            iconView = itemView.findViewById(R.id.settingsIcon);
            titleText = itemView.findViewById(R.id.settingsTitle);
            descriptionText = itemView.findViewById(R.id.settingsDescription);
            arrowView = itemView.findViewById(R.id.arrowIcon);
        }
        
        public void bind(SettingsItem item, OnSettingsItemClickListener listener) {
            iconView.setImageResource(item.getIconRes());
            titleText.setText(item.getTitle());
            descriptionText.setText(item.getDescription());
            
            // Hide arrow for action items
            if (item.getType() == SettingsItem.TYPE_ACTION) {
                arrowView.setVisibility(View.GONE);
                titleText.setTextColor(itemView.getContext().getColor(R.color.warning));
            } else {
                arrowView.setVisibility(View.VISIBLE);
                titleText.setTextColor(itemView.getContext().getColor(R.color.text_primary));
            }
            
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSettingsItemClick(item);
                }
            });
        }
    }
}