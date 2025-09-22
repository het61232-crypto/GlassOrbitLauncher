package com.glassorbit.launcher.ocr;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.glassorbit.launcher.R;
import com.glassorbit.launcher.utils.PrivacyManager;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OCRActivity extends AppCompatActivity {
    
    private static final String TAG = "OCRActivity";
    private static final int REQUEST_CODE_PERMISSIONS = 10;
    private static final int REQUEST_CODE_GALLERY = 20;
    private static final String[] REQUIRED_PERMISSIONS = {Manifest.permission.CAMERA};
    
    private PreviewView previewView;
    private TextView resultText, statusText;
    private ImageView captureButton, galleryButton, closeButton;
    private ImageView copyButton, shareButton, clearButton;
    private ProgressBar progressBar;
    
    private ProcessCameraProvider cameraProvider;
    private TextRecognizer textRecognizer;
    private ExecutorService cameraExecutor;
    private PrivacyManager privacyManager;
    
    private boolean isScanning = false;
    private String lastRecognizedText = "";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ocr);
        
        setupSystemUI();
        initializeViews();
        initializeMLKit();
        
        privacyManager = new PrivacyManager(this);
        cameraExecutor = Executors.newSingleThreadExecutor();
        
        if (allPermissionsGranted()) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS);
        }
    }
    
    private void setupSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat windowInsetsController = 
            WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        windowInsetsController.setSystemBarsBehavior(
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    }
    
    private void initializeViews() {
        previewView = findViewById(R.id.previewView);
        resultText = findViewById(R.id.resultText);
        statusText = findViewById(R.id.statusText);
        captureButton = findViewById(R.id.captureButton);
        galleryButton = findViewById(R.id.galleryButton);
        closeButton = findViewById(R.id.closeButton);
        copyButton = findViewById(R.id.copyButton);
        shareButton = findViewById(R.id.shareButton);
        clearButton = findViewById(R.id.clearButton);
        progressBar = findViewById(R.id.progressBar);
        
        closeButton.setOnClickListener(v -> finish());
        captureButton.setOnClickListener(v -> toggleScanning());
        galleryButton.setOnClickListener(v -> openGallery());
        copyButton.setOnClickListener(v -> copyToClipboard());
        shareButton.setOnClickListener(v -> shareText());
        clearButton.setOnClickListener(v -> clearResults());
        
        updateUI();
    }
    
    private void initializeMLKit() {
        textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
    }
    
    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = 
            ProcessCameraProvider.getInstance(this);
        
        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                bindCameraUseCases();
            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Error starting camera", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }
    
    private void bindCameraUseCases() {
        if (cameraProvider == null) return;
        
        // Preview
        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(previewView.getSurfaceProvider());
        
        // Image analysis for text recognition
        ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build();
        
        imageAnalysis.setAnalyzer(cameraExecutor, new TextAnalyzer());
        
        // Camera selector
        CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;
        
        try {
            // Unbind use cases before rebinding
            cameraProvider.unbindAll();
            
            // Bind use cases to camera
            cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis);
            
        } catch (Exception e) {
            Log.e(TAG, "Use case binding failed", e);
        }
    }
    
    private class TextAnalyzer implements ImageAnalysis.Analyzer {
        @Override
        public void analyze(@NonNull ImageProxy imageProxy) {
            if (!isScanning) {
                imageProxy.close();
                return;
            }
            
            @SuppressWarnings("UnsafeOptInUsageError")
            InputImage image = InputImage.fromMediaImage(
                imageProxy.getImage(), 
                imageProxy.getImageInfo().getRotationDegrees()
            );
            
            textRecognizer.process(image)
                .addOnSuccessListener(new OnSuccessListener<Text>() {
                    @Override
                    public void onSuccess(Text visionText) {
                        processTextResult(visionText);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e(TAG, "Text recognition failed", e);
                    }
                })
                .addOnCompleteListener(task -> imageProxy.close());
        }
    }
    
    private void processTextResult(Text visionText) {
        String recognizedText = visionText.getText();
        
        if (!recognizedText.isEmpty() && !recognizedText.equals(lastRecognizedText)) {
            lastRecognizedText = recognizedText;
            
            runOnUiThread(() -> {
                resultText.setText(recognizedText);
                statusText.setText("Text detected");
                updateUI();
            });
        }
    }
    
    private void toggleScanning() {
        isScanning = !isScanning;
        
        if (isScanning) {
            captureButton.setImageResource(R.drawable.ic_stop);
            captureButton.setColorFilter(getColor(R.color.error));
            statusText.setText("Scanning for text...");
            progressBar.setVisibility(View.VISIBLE);
        } else {
            captureButton.setImageResource(R.drawable.ic_camera_capture);
            captureButton.setColorFilter(getColor(R.color.neon_blue));
            statusText.setText("Tap to start scanning");
            progressBar.setVisibility(View.GONE);
        }
        
        updateUI();
    }
    
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, REQUEST_CODE_GALLERY);
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == REQUEST_CODE_GALLERY && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                processImageFromGallery(imageUri);
            }
        }
    }
    
    private void processImageFromGallery(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            
            if (bitmap != null) {
                InputImage image = InputImage.fromBitmap(bitmap, 0);
                
                progressBar.setVisibility(View.VISIBLE);
                statusText.setText("Processing image...");
                
                textRecognizer.process(image)
                    .addOnSuccessListener(new OnSuccessListener<Text>() {
                        @Override
                        public void onSuccess(Text visionText) {
                            String recognizedText = visionText.getText();
                            
                            runOnUiThread(() -> {
                                resultText.setText(recognizedText);
                                statusText.setText("Text extracted from image");
                                progressBar.setVisibility(View.GONE);
                                lastRecognizedText = recognizedText;
                                updateUI();
                            });
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            runOnUiThread(() -> {
                                statusText.setText("Failed to process image");
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(OCRActivity.this, "Error processing image", Toast.LENGTH_SHORT).show();
                            });
                        }
                    });
            }
            
        } catch (IOException e) {
            Log.e(TAG, "Error processing image from gallery", e);
            Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void copyToClipboard() {
        if (!lastRecognizedText.isEmpty()) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("OCR Text", lastRecognizedText);
            clipboard.setPrimaryClip(clip);
            
            Toast.makeText(this, "Text copied to clipboard", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void shareText() {
        if (!lastRecognizedText.isEmpty()) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, lastRecognizedText);
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "OCR Text");
            
            startActivity(Intent.createChooser(shareIntent, "Share text"));
        }
    }
    
    private void clearResults() {
        lastRecognizedText = "";
        resultText.setText("");
        statusText.setText("Tap to start scanning");
        updateUI();
    }
    
    private void updateUI() {
        boolean hasText = !lastRecognizedText.isEmpty();
        
        copyButton.setVisibility(hasText ? View.VISIBLE : View.GONE);
        shareButton.setVisibility(hasText ? View.VISIBLE : View.GONE);
        clearButton.setVisibility(hasText ? View.VISIBLE : View.GONE);
        
        if (hasText) {
            copyButton.setAlpha(1.0f);
            shareButton.setAlpha(1.0f);
            clearButton.setAlpha(1.0f);
        }
    }
    
    private boolean allPermissionsGranted() {
        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) {
                startCamera();
            } else {
                Toast.makeText(this, "Camera permission is required for OCR scanning.", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (cameraExecutor != null) {
            cameraExecutor.shutdown();
        }
        if (textRecognizer != null) {
            textRecognizer.close();
        }
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        if (isScanning) {
            toggleScanning();
        }
    }
}