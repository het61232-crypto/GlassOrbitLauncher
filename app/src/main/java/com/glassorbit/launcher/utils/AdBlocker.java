package com.glassorbit.launcher.utils;

import android.content.Context;
import android.util.Log;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class AdBlocker {
    private static final String TAG = "AdBlocker";
    
    private Context context;
    private Set<String> adDomains;
    private Set<String> trackerDomains;
    private Set<String> adKeywords;
    private Set<String> trackerKeywords;
    
    public AdBlocker(Context context) {
        this.context = context;
        initializeBlockLists();
    }
    
    private void initializeBlockLists() {
        // Common ad domains
        adDomains = new HashSet<>(Arrays.asList(
            "doubleclick.net",
            "googleadservices.com",
            "googlesyndication.com",
            "googletagmanager.com",
            "google-analytics.com",
            "facebook.com/tr",
            "amazon-adsystem.com",
            "adsystem.amazon.com",
            "ads.yahoo.com",
            "advertising.com",
            "adsystem.com",
            "adnxs.com",
            "adsystem.amazon.de",
            "adsystem.amazon.co.uk",
            "outbrain.com",
            "taboola.com",
            "criteo.com",
            "adsystem.amazon.fr",
            "adsystem.amazon.it",
            "adsystem.amazon.es",
            "scorecardresearch.com",
            "quantserve.com",
            "2mdn.net",
            "adsystem.amazon.ca",
            "adsystem.amazon.com.au"
        ));
        
        // Common tracker domains
        trackerDomains = new HashSet<>(Arrays.asList(
            "google-analytics.com",
            "googletagmanager.com",
            "facebook.com/tr",
            "connect.facebook.net",
            "scorecardresearch.com",
            "quantserve.com",
            "hotjar.com",
            "fullstory.com",
            "mixpanel.com",
            "segment.com",
            "amplitude.com",
            "mouseflow.com",
            "crazyegg.com",
            "optimizely.com",
            "kissmetrics.com",
            "chartbeat.com",
            "newrelic.com",
            "bugsnag.com",
            "sentry.io",
            "loggly.com",
            "sumologic.com",
            "splunk.com",
            "datadog.com",
            "pingdom.net",
            "gtm.js"
        ));
        
        // Ad-related keywords in URLs
        adKeywords = new HashSet<>(Arrays.asList(
            "/ads/",
            "/ad/",
            "/advertisement/",
            "/advertising/",
            "/advert/",
            "/adserver/",
            "/adsystem/",
            "/adservice/",
            "/adimg/",
            "/adframe/",
            "/adbanner/",
            "/adview/",
            "/adclick/",
            "/adtrack/",
            "/sponsor/",
            "/sponsored/",
            "/popup/",
            "/popunder/",
            "/banner/",
            "/promo/",
            "/promotion/",
            "googleads",
            "googlesyndication",
            "doubleclick",
            "adsystem",
            "adnxs",
            "amazon-adsystem"
        ));
        
        // Tracker-related keywords in URLs
        trackerKeywords = new HashSet<>(Arrays.asList(
            "/analytics/",
            "/tracking/",
            "/tracker/",
            "/track/",
            "/pixel/",
            "/beacon/",
            "/collect/",
            "/event/",
            "/stats/",
            "/metrics/",
            "/telemetry/",
            "/log/",
            "/logger/",
            "/report/",
            "/reporter/",
            "google-analytics",
            "googletagmanager",
            "facebook.com/tr",
            "scorecardresearch",
            "quantserve",
            "mixpanel",
            "segment",
            "amplitude",
            "hotjar",
            "fullstory",
            "mouseflow",
            "crazyegg",
            "optimizely",
            "kissmetrics",
            "chartbeat"
        ));
    }
    
    public boolean shouldBlockUrl(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        
        String lowerUrl = url.toLowerCase();
        
        // Check if it's an ad or tracker
        return isAd(lowerUrl) || isTracker(lowerUrl);
    }
    
    public boolean isAd(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        
        String lowerUrl = url.toLowerCase();
        
        // Check ad domains
        for (String domain : adDomains) {
            if (lowerUrl.contains(domain)) {
                Log.d(TAG, "Blocked ad domain: " + domain + " in " + url);
                return true;
            }
        }
        
        // Check ad keywords
        for (String keyword : adKeywords) {
            if (lowerUrl.contains(keyword)) {
                Log.d(TAG, "Blocked ad keyword: " + keyword + " in " + url);
                return true;
            }
        }
        
        return false;
    }
    
    public boolean isTracker(String url) {
        if (url == null || url.isEmpty()) {
            return false;
        }
        
        String lowerUrl = url.toLowerCase();
        
        // Check tracker domains
        for (String domain : trackerDomains) {
            if (lowerUrl.contains(domain)) {
                Log.d(TAG, "Blocked tracker domain: " + domain + " in " + url);
                return true;
            }
        }
        
        // Check tracker keywords
        for (String keyword : trackerKeywords) {
            if (lowerUrl.contains(keyword)) {
                Log.d(TAG, "Blocked tracker keyword: " + keyword + " in " + url);
                return true;
            }
        }
        
        return false;
    }
    
    public void addCustomAdDomain(String domain) {
        if (domain != null && !domain.isEmpty()) {
            adDomains.add(domain.toLowerCase());
        }
    }
    
    public void addCustomTrackerDomain(String domain) {
        if (domain != null && !domain.isEmpty()) {
            trackerDomains.add(domain.toLowerCase());
        }
    }
    
    public void removeCustomAdDomain(String domain) {
        if (domain != null && !domain.isEmpty()) {
            adDomains.remove(domain.toLowerCase());
        }
    }
    
    public void removeCustomTrackerDomain(String domain) {
        if (domain != null && !domain.isEmpty()) {
            trackerDomains.remove(domain.toLowerCase());
        }
    }
    
    public Set<String> getAdDomains() {
        return new HashSet<>(adDomains);
    }
    
    public Set<String> getTrackerDomains() {
        return new HashSet<>(trackerDomains);
    }
    
    public void updateBlockLists() {
        // This method could be used to update block lists from online sources
        // For now, we use the static lists defined above
        Log.d(TAG, "Block lists updated. Ad domains: " + adDomains.size() + 
              ", Tracker domains: " + trackerDomains.size());
    }
    
    public boolean isBlockingEnabled() {
        // Could be tied to user preferences
        return true;
    }
    
    public void setBlockingEnabled(boolean enabled) {
        // Could save to preferences
        Log.d(TAG, "Ad/Tracker blocking " + (enabled ? "enabled" : "disabled"));
    }
}