package com.glassorbit.launcher.dialer;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.glassorbit.launcher.R;

import java.util.List;

public class RecentCallsAdapter extends RecyclerView.Adapter<RecentCallsAdapter.CallViewHolder> {
    
    private List<DialerActivity.CallLogEntry> calls;
    private OnCallClickListener listener;
    
    public interface OnCallClickListener {
        void onCallClick(String number);
    }
    
    public RecentCallsAdapter(List<DialerActivity.CallLogEntry> calls, OnCallClickListener listener) {
        this.calls = calls;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public CallViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_recent_call, parent, false);
        return new CallViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull CallViewHolder holder, int position) {
        DialerActivity.CallLogEntry call = calls.get(position);
        
        holder.nameText.setText(call.name);
        holder.numberText.setText(call.number);
        holder.dateText.setText(call.getFormattedDate());
        holder.typeIcon.setText(call.getCallTypeIcon());
        
        // Set call type color
        int color;
        switch (call.type) {
            case android.provider.CallLog.Calls.INCOMING_TYPE:
                color = holder.itemView.getContext().getColor(R.color.neon_green);
                break;
            case android.provider.CallLog.Calls.OUTGOING_TYPE:
                color = holder.itemView.getContext().getColor(R.color.neon_blue);
                break;
            case android.provider.CallLog.Calls.MISSED_TYPE:
                color = holder.itemView.getContext().getColor(R.color.error);
                break;
            default:
                color = holder.itemView.getContext().getColor(R.color.text_secondary);
                break;
        }
        holder.typeIcon.setTextColor(color);
        
        holder.callButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCallClick(call.number);
            }
        });
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCallClick(call.number);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return calls.size();
    }
    
    public void updateCalls(List<DialerActivity.CallLogEntry> newCalls) {
        this.calls = newCalls;
        notifyDataSetChanged();
    }
    
    static class CallViewHolder extends RecyclerView.ViewHolder {
        TextView nameText, numberText, dateText, typeIcon;
        ImageView callButton;
        
        CallViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.nameText);
            numberText = itemView.findViewById(R.id.numberText);
            dateText = itemView.findViewById(R.id.dateText);
            typeIcon = itemView.findViewById(R.id.typeIcon);
            callButton = itemView.findViewById(R.id.callButton);
        }
    }
}