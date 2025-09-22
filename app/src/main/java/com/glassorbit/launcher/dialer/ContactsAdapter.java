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

public class ContactsAdapter extends RecyclerView.Adapter<ContactsAdapter.ContactViewHolder> {
    
    private List<DialerActivity.Contact> contacts;
    private OnCallClickListener listener;
    
    public interface OnCallClickListener {
        void onCallClick(String number);
    }
    
    public ContactsAdapter(List<DialerActivity.Contact> contacts, OnCallClickListener listener) {
        this.contacts = contacts;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_contact, parent, false);
        return new ContactViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        DialerActivity.Contact contact = contacts.get(position);
        
        holder.nameText.setText(contact.name);
        holder.numberText.setText(contact.number);
        
        // Set avatar with first letter of name
        String firstLetter = contact.name.isEmpty() ? "?" : contact.name.substring(0, 1).toUpperCase();
        holder.avatarText.setText(firstLetter);
        
        holder.callButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCallClick(contact.number);
            }
        });
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCallClick(contact.number);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return contacts.size();
    }
    
    public void updateContacts(List<DialerActivity.Contact> newContacts) {
        this.contacts = newContacts;
        notifyDataSetChanged();
    }
    
    static class ContactViewHolder extends RecyclerView.ViewHolder {
        TextView nameText, numberText, avatarText;
        ImageView callButton;
        
        ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.nameText);
            numberText = itemView.findViewById(R.id.numberText);
            avatarText = itemView.findViewById(R.id.avatarText);
            callButton = itemView.findViewById(R.id.callButton);
        }
    }
}