package com.glassorbit.launcher.utils;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.content.Intent;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.net.wifi.WifiManager;
import android.provider.Settings;
import android.util.Log;

public class SystemUtils {
    private static final String TAG = "SystemUtils";
    private static boolean isFlashlightOn = false;
    
    public static void toggleWifi(Context context) {
        try {
            WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
            if (wifiManager != null) {
                // Note: setWifiEnabled is deprecated in API 29+
                // For newer versions, we need to use Settings intent
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(intent);
                } else {
                    wifiManager.setWifiEnabled(!wifiManager.isWifiEnabled());
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error toggling WiFi", e);
        }
    }
    
    public static void toggleBluetooth(Context context) {
        try {
            BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            if (bluetoothAdapter != null) {
                if (bluetoothAdapter.isEnabled()) {
                    bluetoothAdapter.disable();
                } else {
                    bluetoothAdapter.enable();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error toggling Bluetooth", e);
        }
    }
    
    public static void toggleFlashlight(Context context) {
        try {
            CameraManager cameraManager = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
            if (cameraManager != null) {
                String[] cameraIds = cameraManager.getCameraIdList();
                if (cameraIds.length > 0) {
                    String cameraId = cameraIds[0];
                    isFlashlightOn = !isFlashlightOn;
                    cameraManager.setTorchMode(cameraId, isFlashlightOn);
                }
            }
        } catch (CameraAccessException e) {
            Log.e(TAG, "Error toggling flashlight", e);
        }
    }
    
    public static void toggleAutoRotate(Context context) {
        try {
            int currentRotation = Settings.System.getInt(context.getContentResolver(), 
                Settings.System.ACCELEROMETER_ROTATION, 0);
            Settings.System.putInt(context.getContentResolver(), 
                Settings.System.ACCELEROMETER_ROTATION, currentRotation == 0 ? 1 : 0);
        } catch (Settings.SettingNotFoundException e) {
            Log.e(TAG, "Error toggling auto rotate", e);
        }
    }
    
    public static void toggleSilentMode(Context context) {
        try {
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (audioManager != null) {
                int currentMode = audioManager.getRingerMode();
                if (currentMode == AudioManager.RINGER_MODE_NORMAL) {
                    audioManager.setRingerMode(AudioManager.RINGER_MODE_SILENT);
                } else {
                    audioManager.setRingerMode(AudioManager.RINGER_MODE_NORMAL);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error toggling silent mode", e);
        }
    }
    
    public static void toggleAirplaneMode(Context context) {
        try {
            // Note: This requires WRITE_SECURE_SETTINGS permission which is system-level
            // For regular apps, we can only open the settings
            Intent intent = new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error toggling airplane mode", e);
        }
    }
    
    public static int getBrightness(Context context) {
        try {
            return Settings.System.getInt(context.getContentResolver(), Settings.System.SCREEN_BRIGHTNESS);
        } catch (Settings.SettingNotFoundException e) {
            Log.e(TAG, "Error getting brightness", e);
            return 128; // Default brightness
        }
    }
    
    public static void setBrightness(Context context, int brightness) {
        try {
            // Clamp brightness value between 0 and 255
            brightness = Math.max(0, Math.min(255, brightness * 255 / 100));
            Settings.System.putInt(context.getContentResolver(), 
                Settings.System.SCREEN_BRIGHTNESS, brightness);
        } catch (Exception e) {
            Log.e(TAG, "Error setting brightness", e);
        }
    }
    
    public static boolean isWifiEnabled(Context context) {
        try {
            WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
            return wifiManager != null && wifiManager.isWifiEnabled();
        } catch (Exception e) {
            Log.e(TAG, "Error checking WiFi status", e);
            return false;
        }
    }
    
    public static boolean isBluetoothEnabled() {
        try {
            BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
            return bluetoothAdapter != null && bluetoothAdapter.isEnabled();
        } catch (Exception e) {
            Log.e(TAG, "Error checking Bluetooth status", e);
            return false;
        }
    }
    
    public static boolean isFlashlightOn() {
        return isFlashlightOn;
    }
    
    public static boolean isAutoRotateEnabled(Context context) {
        try {
            return Settings.System.getInt(context.getContentResolver(), 
                Settings.System.ACCELEROMETER_ROTATION, 0) == 1;
        } catch (Exception e) {
            Log.e(TAG, "Error checking auto rotate status", e);
            return false;
        }
    }
    
    public static boolean isSilentModeEnabled(Context context) {
        try {
            AudioManager audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            return audioManager != null && audioManager.getRingerMode() == AudioManager.RINGER_MODE_SILENT;
        } catch (Exception e) {
            Log.e(TAG, "Error checking silent mode status", e);
            return false;
        }
    }
    
    public static boolean isAirplaneModeEnabled(Context context) {
        try {
            return Settings.Global.getInt(context.getContentResolver(), 
                Settings.Global.AIRPLANE_MODE_ON, 0) != 0;
        } catch (Exception e) {
            Log.e(TAG, "Error checking airplane mode status", e);
            return false;
        }
    }
}