package com.glassorbit.launcher.browser;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.glassorbit.launcher.R;
import com.glassorbit.launcher.utils.AdBlocker;
import com.glassorbit.launcher.utils.PrivacyManager;

public class BrowserActivity extends AppCompatActivity {
    
    private WebView webView;
    private EditText urlEditText;
    private ProgressBar progressBar;
    private TextView statusText;
    private ImageView backButton, forwardButton, refreshButton, homeButton;
    private PrivacyManager privacyManager;
    private AdBlocker adBlocker;
    private int blockedAds = 0;
    private int blockedTrackers = 0;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_browser);
        
        setupSystemUI();
        initializeViews();
        setupWebView();
        setupControls();
        
        privacyManager = new PrivacyManager(this);
        adBlocker = new AdBlocker(this);
        
        // Load default search page
        loadUrl("https://duckduckgo.com");
    }
    
    private void setupSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat windowInsetsController = 
            WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        windowInsetsController.setSystemBarsBehavior(
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    }
    
    private void initializeViews() {
        webView = findViewById(R.id.webView);
        urlEditText = findViewById(R.id.urlEditText);
        progressBar = findViewById(R.id.progressBar);
        statusText = findViewById(R.id.statusText);
        backButton = findViewById(R.id.backButton);
        forwardButton = findViewById(R.id.forwardButton);
        refreshButton = findViewById(R.id.refreshButton);
        homeButton = findViewById(R.id.homeButton);
        
        findViewById(R.id.closeButton).setOnClickListener(v -> finish());
    }
    
    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView() {
        WebSettings webSettings = webView.getSettings();
        
        // Enable JavaScript (required for most modern websites)
        webSettings.setJavaScriptEnabled(true);
        
        // Privacy settings
        webSettings.setDomStorageEnabled(false);
        webSettings.setDatabaseEnabled(false);
        webSettings.setAppCacheEnabled(false);
        webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        webSettings.setSaveFormData(false);
        webSettings.setSavePassword(false);
        webSettings.setGeolocationEnabled(false);
        
        // Security settings
        webSettings.setAllowFileAccess(false);
        webSettings.setAllowContentAccess(false);
        webSettings.setAllowFileAccessFromFileURLs(false);
        webSettings.setAllowUniversalAccessFromFileURLs(false);
        webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        
        // User agent (use default but could be customized for privacy)
        webSettings.setUserAgentString(webSettings.getUserAgentString());
        
        // Disable cookies
        CookieManager.getInstance().setAcceptCookie(false);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, false);
        
        // Set WebView clients
        webView.setWebViewClient(new PrivateWebViewClient());
        webView.setWebChromeClient(new PrivateWebChromeClient());
    }
    
    private void setupControls() {
        // URL bar
        urlEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO || actionId == EditorInfo.IME_ACTION_SEARCH) {
                String url = urlEditText.getText().toString().trim();
                loadUrl(url);
                hideKeyboard();
                return true;
            }
            return false;
        });
        
        // Navigation buttons
        backButton.setOnClickListener(v -> {
            if (webView.canGoBack()) {
                webView.goBack();
            }
        });
        
        forwardButton.setOnClickListener(v -> {
            if (webView.canGoForward()) {
                webView.goForward();
            }
        });
        
        refreshButton.setOnClickListener(v -> webView.reload());
        
        homeButton.setOnClickListener(v -> loadUrl("https://duckduckgo.com"));
        
        updateNavigationButtons();
    }
    
    private void loadUrl(String input) {
        String url;
        
        if (input.startsWith("http://") || input.startsWith("https://")) {
            url = input;
        } else if (input.contains(".") && !input.contains(" ")) {
            url = "https://" + input;
        } else {
            // Search query
            url = "https://duckduckgo.com/?q=" + input.replace(" ", "+");
        }
        
        webView.loadUrl(url);
    }
    
    private void updateNavigationButtons() {
        backButton.setAlpha(webView.canGoBack() ? 1.0f : 0.5f);
        forwardButton.setAlpha(webView.canGoForward() ? 1.0f : 0.5f);
    }
    
    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(urlEditText.getWindowToken(), 0);
        }
    }
    
    private void updateStatus() {
        String status = "Private Browsing";
        if (blockedAds > 0 || blockedTrackers > 0) {
            status += " • " + blockedAds + " ads blocked • " + blockedTrackers + " trackers blocked";
        }
        statusText.setText(status);
    }
    
    private class PrivateWebViewClient extends WebViewClient {
        
        @Override
        public void onPageStarted(WebView view, String url, Bitmap favicon) {
            super.onPageStarted(view, url, favicon);
            progressBar.setVisibility(View.VISIBLE);
            urlEditText.setText(url);
            updateNavigationButtons();
        }
        
        @Override
        public void onPageFinished(WebView view, String url) {
            super.onPageFinished(view, url);
            progressBar.setVisibility(View.GONE);
            updateNavigationButtons();
            
            // Clear any stored data after page load
            clearBrowserData();
        }
        
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            // Block ads and trackers
            if (adBlocker.shouldBlockUrl(url)) {
                if (adBlocker.isAd(url)) {
                    blockedAds++;
                } else if (adBlocker.isTracker(url)) {
                    blockedTrackers++;
                }
                updateStatus();
                return true; // Block the request
            }
            
            return false; // Allow the request
        }
        
        @Override
        public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
            super.onReceivedError(view, errorCode, description, failingUrl);
            // Handle errors gracefully
        }
    }
    
    private class PrivateWebChromeClient extends WebChromeClient {
        
        @Override
        public void onProgressChanged(WebView view, int newProgress) {
            super.onProgressChanged(view, newProgress);
            progressBar.setProgress(newProgress);
            
            if (newProgress == 100) {
                progressBar.setVisibility(View.GONE);
            } else {
                progressBar.setVisibility(View.VISIBLE);
            }
        }
        
        @Override
        public void onReceivedTitle(WebView view, String title) {
            super.onReceivedTitle(view, title);
            // Could update title bar if needed
        }
    }
    
    private void clearBrowserData() {
        // Clear cache
        webView.clearCache(true);
        
        // Clear history
        webView.clearHistory();
        
        // Clear form data
        webView.clearFormData();
        
        // Clear cookies
        CookieManager.getInstance().removeAllCookies(null);
        CookieManager.getInstance().flush();
        
        // Clear web storage
        WebStorage.getInstance().deleteAllData();
    }
    
    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        webView.onPause();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        webView.onResume();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        
        // Clear all browser data on exit
        clearBrowserData();
        
        if (webView != null) {
            webView.clearHistory();
            webView.clearCache(true);
            webView.loadUrl("about:blank");
            webView.onPause();
            webView.removeAllViews();
            webView.destroyDrawingCache();
            webView.pauseTimers();
            webView.destroy();
        }
    }
}