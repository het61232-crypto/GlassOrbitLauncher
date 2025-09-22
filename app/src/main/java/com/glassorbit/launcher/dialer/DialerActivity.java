package com.glassorbit.launcher.dialer;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CallLog;
import android.provider.ContactsContract;
import android.telecom.TelecomManager;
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
import java.util.List;
import java.util.Locale;

public class DialerActivity extends AppCompatActivity implements View.OnClickListener {
    
    private static final int REQUEST_PHONE_PERMISSION = 100;
    private static final String[] REQUIRED_PERMISSIONS = {
        Manifest.permission.CALL_PHONE,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.READ_CALL_LOG,
        Manifest.permission.READ_CONTACTS
    };
    
    private EditText numberInput;
    private ImageView callButton, deleteButton, closeButton;
    private RecyclerView recentCallsRecycler, contactsRecycler;
    private TextView tabRecent, tabContacts, tabKeypad;
    
    private RecentCallsAdapter recentCallsAdapter;
    private ContactsAdapter contactsAdapter;
    private PrivacyManager privacyManager;
    
    private String currentNumber = "";
    private int currentTab = 0; // 0: Recent, 1: Contacts, 2: Keypad
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dialer);
        
        setupSystemUI();
        initializeViews();
        setupKeypad();
        
        privacyManager = new PrivacyManager(this);
        
        if (hasRequiredPermissions()) {
            loadData();
        } else {
            requestPermissions();
        }
    }
    
    private void setupSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
    }
    
    private void initializeViews() {
        numberInput = findViewById(R.id.numberInput);
        callButton = findViewById(R.id.callButton);
        deleteButton = findViewById(R.id.deleteButton);
        closeButton = findViewById(R.id.closeButton);
        
        recentCallsRecycler = findViewById(R.id.recentCallsRecycler);
        contactsRecycler = findViewById(R.id.contactsRecycler);
        
        tabRecent = findViewById(R.id.tabRecent);
        tabContacts = findViewById(R.id.tabContacts);
        tabKeypad = findViewById(R.id.tabKeypad);
        
        // Setup RecyclerViews
        recentCallsRecycler.setLayoutManager(new LinearLayoutManager(this));
        contactsRecycler.setLayoutManager(new LinearLayoutManager(this));
        
        // Setup adapters
        recentCallsAdapter = new RecentCallsAdapter(new ArrayList<>(), this::callNumber);
        contactsAdapter = new ContactsAdapter(new ArrayList<>(), this::callNumber);
        
        recentCallsRecycler.setAdapter(recentCallsAdapter);
        contactsRecycler.setAdapter(contactsAdapter);
        
        // Setup listeners
        callButton.setOnClickListener(v -> makeCall());
        deleteButton.setOnClickListener(v -> deleteLastDigit());
        closeButton.setOnClickListener(v -> finish());
        
        tabRecent.setOnClickListener(v -> switchTab(0));
        tabContacts.setOnClickListener(v -> switchTab(1));
        tabKeypad.setOnClickListener(v -> switchTab(2));
        
        numberInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentNumber = s.toString();
                updateCallButton();
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        switchTab(0); // Start with recent calls
    }
    
    private void setupKeypad() {
        findViewById(R.id.btn0).setOnClickListener(this);
        findViewById(R.id.btn1).setOnClickListener(this);
        findViewById(R.id.btn2).setOnClickListener(this);
        findViewById(R.id.btn3).setOnClickListener(this);
        findViewById(R.id.btn4).setOnClickListener(this);
        findViewById(R.id.btn5).setOnClickListener(this);
        findViewById(R.id.btn6).setOnClickListener(this);
        findViewById(R.id.btn7).setOnClickListener(this);
        findViewById(R.id.btn8).setOnClickListener(this);
        findViewById(R.id.btn9).setOnClickListener(this);
        findViewById(R.id.btnStar).setOnClickListener(this);
        findViewById(R.id.btnHash).setOnClickListener(this);
    }
    
    @Override
    public void onClick(View v) {
        String digit = "";
        int id = v.getId();
        
        if (id == R.id.btn0) digit = "0";
        else if (id == R.id.btn1) digit = "1";
        else if (id == R.id.btn2) digit = "2";
        else if (id == R.id.btn3) digit = "3";
        else if (id == R.id.btn4) digit = "4";
        else if (id == R.id.btn5) digit = "5";
        else if (id == R.id.btn6) digit = "6";
        else if (id == R.id.btn7) digit = "7";
        else if (id == R.id.btn8) digit = "8";
        else if (id == R.id.btn9) digit = "9";
        else if (id == R.id.btnStar) digit = "*";
        else if (id == R.id.btnHash) digit = "#";
        
        if (!digit.isEmpty()) {
            addDigit(digit);
        }
    }
    
    private void addDigit(String digit) {
        currentNumber += digit;
        numberInput.setText(currentNumber);
        numberInput.setSelection(currentNumber.length());
    }
    
    private void deleteLastDigit() {
        if (!currentNumber.isEmpty()) {
            currentNumber = currentNumber.substring(0, currentNumber.length() - 1);
            numberInput.setText(currentNumber);
            numberInput.setSelection(currentNumber.length());
        }
    }
    
    private void makeCall() {
        if (currentNumber.isEmpty()) return;
        
        if (!hasRequiredPermissions()) {
            requestPermissions();
            return;
        }
        
        try {
            Intent callIntent = new Intent(Intent.ACTION_CALL);
            callIntent.setData(Uri.parse("tel:" + currentNumber));
            startActivity(callIntent);
        } catch (SecurityException e) {
            Toast.makeText(this, "Permission denied to make calls", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void callNumber(String number) {
        currentNumber = number;
        numberInput.setText(currentNumber);
        makeCall();
    }
    
    private void switchTab(int tab) {
        currentTab = tab;
        
        // Update tab appearance
        tabRecent.setTextColor(getColor(tab == 0 ? R.color.neon_blue : R.color.text_secondary));
        tabContacts.setTextColor(getColor(tab == 1 ? R.color.neon_blue : R.color.text_secondary));
        tabKeypad.setTextColor(getColor(tab == 2 ? R.color.neon_blue : R.color.text_secondary));
        
        // Show/hide content
        findViewById(R.id.recentCallsContainer).setVisibility(tab == 0 ? View.VISIBLE : View.GONE);
        findViewById(R.id.contactsContainer).setVisibility(tab == 1 ? View.VISIBLE : View.GONE);
        findViewById(R.id.keypadContainer).setVisibility(tab == 2 ? View.VISIBLE : View.GONE);
    }
    
    private void updateCallButton() {
        boolean hasNumber = !currentNumber.isEmpty();
        callButton.setAlpha(hasNumber ? 1.0f : 0.5f);
        callButton.setEnabled(hasNumber);
        
        deleteButton.setVisibility(hasNumber ? View.VISIBLE : View.GONE);
    }
    
    private void loadData() {
        if (hasRequiredPermissions()) {
            loadRecentCalls();
            loadContacts();
        }
    }
    
    private void loadRecentCalls() {
        List<CallLogEntry> recentCalls = new ArrayList<>();
        
        try {
            Cursor cursor = getContentResolver().query(
                CallLog.Calls.CONTENT_URI,
                new String[]{
                    CallLog.Calls.NUMBER,
                    CallLog.Calls.CACHED_NAME,
                    CallLog.Calls.DATE,
                    CallLog.Calls.TYPE,
                    CallLog.Calls.DURATION
                },
                null, null,
                CallLog.Calls.DATE + " DESC LIMIT 50"
            );
            
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String number = cursor.getString(0);
                    String name = cursor.getString(1);
                    long date = cursor.getLong(2);
                    int type = cursor.getInt(3);
                    int duration = cursor.getInt(4);
                    
                    if (name == null) name = number;
                    
                    recentCalls.add(new CallLogEntry(number, name, date, type, duration));
                }
                cursor.close();
            }
        } catch (SecurityException e) {
            // Handle permission denied
        }
        
        recentCallsAdapter.updateCalls(recentCalls);
    }
    
    private void loadContacts() {
        List<Contact> contacts = new ArrayList<>();
        
        try {
            Cursor cursor = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                new String[]{
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                },
                null, null,
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
            );
            
            if (cursor != null) {
                while (cursor.moveToNext()) {
                    String name = cursor.getString(0);
                    String number = cursor.getString(1);
                    
                    contacts.add(new Contact(name, number));
                }
                cursor.close();
            }
        } catch (SecurityException e) {
            // Handle permission denied
        }
        
        contactsAdapter.updateContacts(contacts);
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
        ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_PHONE_PERMISSION);
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == REQUEST_PHONE_PERMISSION) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            
            if (allGranted) {
                loadData();
            } else {
                Toast.makeText(this, "Phone permissions are required for dialer functionality", Toast.LENGTH_LONG).show();
            }
        }
    }
    
    // Data classes
    public static class CallLogEntry {
        public String number;
        public String name;
        public long date;
        public int type;
        public int duration;
        
        public CallLogEntry(String number, String name, long date, int type, int duration) {
            this.number = number;
            this.name = name;
            this.date = date;
            this.type = type;
            this.duration = duration;
        }
        
        public String getFormattedDate() {
            return new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(new Date(date));
        }
        
        public String getCallTypeIcon() {
            switch (type) {
                case CallLog.Calls.INCOMING_TYPE: return "↓";
                case CallLog.Calls.OUTGOING_TYPE: return "↑";
                case CallLog.Calls.MISSED_TYPE: return "✗";
                default: return "•";
            }
        }
    }
    
    public static class Contact {
        public String name;
        public String number;
        
        public Contact(String name, String number) {
            this.name = name;
            this.number = number;
        }
    }
}