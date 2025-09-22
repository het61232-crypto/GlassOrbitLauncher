package com.glassorbit.launcher.messages;

import android.Manifest;
import android.content.ContentResolver;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Telephony;
import android.telephony.SmsManager;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.glassorbit.launcher.R;
import com.glassorbit.launcher.utils.PrivacyManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MessagesActivity extends AppCompatActivity {
    
    private static final int REQUEST_SMS_PERMISSION = 100;
    private static final String[] REQUIRED_PERMISSIONS = {
        Manifest.permission.SEND_SMS,
        Manifest.permission.RECEIVE_SMS,
        Manifest.permission.READ_SMS
    };
    
    private RecyclerView conversationsRecycler, messagesRecycler;
    private EditText messageInput;
    private ImageView sendButton, backButton, closeButton;
    private TextView headerTitle;
    
    private ConversationsAdapter conversationsAdapter;
    private MessagesAdapter messagesAdapter;
    private PrivacyManager privacyManager;
    
    private List<Conversation> conversations;
    private List<SmsMessage> currentMessages;
    private String currentThreadId;
    private String currentContactName;
    
    private boolean isInConversation = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);
        
        setupSystemUI();
        initializeViews();
        
        privacyManager = new PrivacyManager(this);
        conversations = new ArrayList<>();
        currentMessages = new ArrayList<>();
        
        if (hasRequiredPermissions()) {
            loadConversations();
        } else {
            requestPermissions();
        }
    }
    
    private void setupSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
    }
    
    private void initializeViews() {
        conversationsRecycler = findViewById(R.id.conversationsRecycler);
        messagesRecycler = findViewById(R.id.messagesRecycler);
        messageInput = findViewById(R.id.messageInput);
        sendButton = findViewById(R.id.sendButton);
        backButton = findViewById(R.id.backButton);
        closeButton = findViewById(R.id.closeButton);
        headerTitle = findViewById(R.id.headerTitle);
        
        // Setup RecyclerViews
        conversationsRecycler.setLayoutManager(new LinearLayoutManager(this));
        messagesRecycler.setLayoutManager(new LinearLayoutManager(this));
        
        // Setup adapters
        conversationsAdapter = new ConversationsAdapter(conversations, this::openConversation);
        messagesAdapter = new MessagesAdapter(currentMessages);
        
        conversationsRecycler.setAdapter(conversationsAdapter);
        messagesRecycler.setAdapter(messagesAdapter);
        
        // Setup listeners
        sendButton.setOnClickListener(v -> sendMessage());
        backButton.setOnClickListener(v -> goBackToConversations());
        closeButton.setOnClickListener(v -> finish());
        
        messageInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateSendButton();
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        showConversationsList();
    }
    
    private void showConversationsList() {
        isInConversation = false;
        conversationsRecycler.setVisibility(View.VISIBLE);
        messagesRecycler.setVisibility(View.GONE);
        findViewById(R.id.messageInputContainer).setVisibility(View.GONE);
        backButton.setVisibility(View.GONE);
        headerTitle.setText("Messages");
    }
    
    private void showConversation(String threadId, String contactName) {
        isInConversation = true;
        currentThreadId = threadId;
        currentContactName = contactName;
        
        conversationsRecycler.setVisibility(View.GONE);
        messagesRecycler.setVisibility(View.VISIBLE);
        findViewById(R.id.messageInputContainer).setVisibility(View.VISIBLE);
        backButton.setVisibility(View.VISIBLE);
        headerTitle.setText(contactName);
        
        loadMessages(threadId);
    }
    
    private void openConversation(Conversation conversation) {
        showConversation(conversation.threadId, conversation.contactName);
    }
    
    private void goBackToConversations() {
        showConversationsList();
        currentThreadId = null;
        currentContactName = null;
        messageInput.setText("");
    }
    
    private void loadConversations() {
        conversations.clear();
        Map<String, Conversation> conversationMap = new HashMap<>();
        
        try {
            ContentResolver resolver = getContentResolver();
            Cursor cursor = resolver.query(
                Uri.parse("content://sms/"),
                new String[]{"thread_id", "address", "body", "date", "type"},
                null, null,
                "date DESC"
            );
            
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String threadId = cursor.getString(0);
                    String address = cursor.getString(1);
                    String body = cursor.getString(2);
                    long date = cursor.getLong(3);
                    int type = cursor.getInt(4);
                    
                    if (!conversationMap.containsKey(threadId)) {
                        String contactName = getContactName(address);
                        if (contactName == null) contactName = address;
                        
                        Conversation conversation = new Conversation(
                            threadId, contactName, address, body, date, type
                        );
                        conversationMap.put(threadId, conversation);
                        conversations.add(conversation);
                    }
                }
                cursor.close();
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "Permission denied to read SMS", Toast.LENGTH_SHORT).show();
        }
        
        conversationsAdapter.notifyDataSetChanged();
    }
    
    private void loadMessages(String threadId) {
        currentMessages.clear();
        
        try {
            ContentResolver resolver = getContentResolver();
            Cursor cursor = resolver.query(
                Uri.parse("content://sms/"),
                new String[]{"address", "body", "date", "type"},
                "thread_id = ?",
                new String[]{threadId},
                "date ASC"
            );
            
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String address = cursor.getString(0);
                    String body = cursor.getString(1);
                    long date = cursor.getLong(2);
                    int type = cursor.getInt(3);
                    
                    boolean isOutgoing = (type == Telephony.Sms.MESSAGE_TYPE_SENT);
                    currentMessages.add(new SmsMessage(address, body, date, isOutgoing));
                }
                cursor.close();
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "Permission denied to read SMS", Toast.LENGTH_SHORT).show();
        }
        
        messagesAdapter.notifyDataSetChanged();
        if (!currentMessages.isEmpty()) {
            messagesRecycler.scrollToPosition(currentMessages.size() - 1);
        }
    }
    
    private void sendMessage() {
        String messageText = messageInput.getText().toString().trim();
        if (messageText.isEmpty() || currentThreadId == null) return;
        
        try {
            // Get the phone number for this thread
            String phoneNumber = getPhoneNumberForThread(currentThreadId);
            if (phoneNumber == null) return;
            
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(phoneNumber, null, messageText, null, null);
            
            // Add message to current conversation
            currentMessages.add(new SmsMessage(
                phoneNumber, messageText, System.currentTimeMillis(), true
            ));
            messagesAdapter.notifyItemInserted(currentMessages.size() - 1);
            messagesRecycler.scrollToPosition(currentMessages.size() - 1);
            
            messageInput.setText("");
            Toast.makeText(this, "Message sent", Toast.LENGTH_SHORT).show();
            
        } catch (SecurityException e) {
            Toast.makeText(this, "Permission denied to send SMS", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to send message", Toast.LENGTH_SHORT).show();
        }
    }
    
    private String getPhoneNumberForThread(String threadId) {
        try {
            ContentResolver resolver = getContentResolver();
            Cursor cursor = resolver.query(
                Uri.parse("content://sms/"),
                new String[]{"address"},
                "thread_id = ?",
                new String[]{threadId},
                "date DESC LIMIT 1"
            );
            
            if (cursor != null && cursor.moveToFirst()) {
                String address = cursor.getString(0);
                cursor.close();
                return address;
            }
        } catch (SecurityException e) {
            // Handle permission denied
        }
        return null;
    }
    
    private String getContactName(String phoneNumber) {
        // This would typically query the contacts provider
        // For simplicity, we'll just return the phone number
        return phoneNumber;
    }
    
    private void updateSendButton() {
        boolean hasText = !messageInput.getText().toString().trim().isEmpty();
        sendButton.setAlpha(hasText ? 1.0f : 0.5f);
        sendButton.setEnabled(hasText);
    }
    
    private boolean hasRequiredPermissions() {
        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }
    
    private void requestPermissions() {
        ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_SMS_PERMISSION);
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == REQUEST_SMS_PERMISSION) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            
            if (allGranted) {
                loadConversations();
            } else {
                Toast.makeText(this, "SMS permissions are required for messaging functionality", Toast.LENGTH_LONG).show();
            }
        }
    }
    
    @Override
    public void onBackPressed() {
        if (isInConversation) {
            goBackToConversations();
        } else {
            super.onBackPressed();
        }
    }
    
    // Data classes
    public static class Conversation {
        public String threadId;
        public String contactName;
        public String phoneNumber;
        public String lastMessage;
        public long lastMessageTime;
        public int messageType;
        
        public Conversation(String threadId, String contactName, String phoneNumber, 
                          String lastMessage, long lastMessageTime, int messageType) {
            this.threadId = threadId;
            this.contactName = contactName;
            this.phoneNumber = phoneNumber;
            this.lastMessage = lastMessage;
            this.lastMessageTime = lastMessageTime;
            this.messageType = messageType;
        }
        
        public String getFormattedTime() {
            return new SimpleDateFormat("MMM dd", Locale.getDefault()).format(new Date(lastMessageTime));
        }
    }
    
    public static class SmsMessage {
        public String address;
        public String body;
        public long timestamp;
        public boolean isOutgoing;
        
        public SmsMessage(String address, String body, long timestamp, boolean isOutgoing) {
            this.address = address;
            this.body = body;
            this.timestamp = timestamp;
            this.isOutgoing = isOutgoing;
        }
        
        public String getFormattedTime() {
            return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(timestamp));
        }
    }
}