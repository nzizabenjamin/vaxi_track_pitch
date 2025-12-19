package com.finalprojectgroupae.immunization;

import android.app.Application;
import android.util.Log;

import com.finalprojectgroupae.immunization.data.cloud.FirebaseCloudSync;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.repository.ReminderRepository;
import com.finalprojectgroupae.immunization.utils.AppExceptionHandler;

/**
 * Main Application class for Immunization Planner & Tracker.
 * 
 * Initializes:
 * - Global exception handler
 * - Database pre-warming
 * - Application-wide configurations
 * - Firebase Cloud Sync (automatic data synchronization)
 * 
 * Professional-grade initialization for healthcare applications.
 */
public class ImmunizationApp extends Application {

    private static final String TAG = "ImmunizationApp";
    private static ImmunizationApp instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        
        // Initialize global exception handler
        initializeExceptionHandler();
        
        // Initialize and start cloud sync
        initializeCloudSync();
        
        // Log application start
        Log.i(TAG, "Immunization Planner & Tracker initialized successfully");
    }

    /**
     * Initializes Firebase Cloud Sync and performs initial data fetch
     */
    private void initializeCloudSync() {
        try {
            FirebaseCloudSync cloudSync = FirebaseCloudSync.getInstance(this);
            
            if (cloudSync.isFirebaseConfigured()) {
                Log.i(TAG, "Firebase Cloud Sync enabled - data will sync across all devices");
                
                // Perform initial sync from cloud to local database
                // This ensures all users see the latest data from other devices
                cloudSync.performFullSync(new FirebaseCloudSync.SyncCallback<String>() {
                    @Override
                    public void onSuccess(String result) {
                        Log.i(TAG, "Initial cloud sync completed: " + result);
                        
                        // Set up real-time listeners for automatic updates
                        setupRealtimeListeners(cloudSync);
                    }

                    @Override
                    public void onError(Exception e) {
                        Log.w(TAG, "Initial cloud sync failed (will retry): " + e.getMessage());
                        // Sync will retry automatically when data is accessed
                    }
                });
            } else {
                Log.w(TAG, "Firebase not configured - cloud sync disabled");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error initializing cloud sync", e);
        }
    }

    /**
     * Sets up real-time listeners for automatic updates when data changes on other devices
     */
    private void setupRealtimeListeners(FirebaseCloudSync cloudSync) {
        // Listen for real-time child updates
        cloudSync.listenForChildUpdates(new FirebaseCloudSync.SyncCallback<java.util.List<com.finalprojectgroupae.immunization.data.database.entity.ChildEntity>>() {
            @Override
            public void onSuccess(java.util.List<com.finalprojectgroupae.immunization.data.database.entity.ChildEntity> children) {
                // Update local database with changes from cloud
                ChildRepository childRepo = new ChildRepository(getApplicationContext());
                for (com.finalprojectgroupae.immunization.data.database.entity.ChildEntity child : children) {
                    childRepo.insertChild(child, null);
                }
                Log.d(TAG, "Real-time update: " + children.size() + " children synced");
            }

            @Override
            public void onError(Exception e) {
                Log.w(TAG, "Real-time listener error: " + e.getMessage());
            }
        });
    }

    /**
     * Initializes the global exception handler for crash recovery
     */
    private void initializeExceptionHandler() {
        try {
            Thread.setDefaultUncaughtExceptionHandler(new AppExceptionHandler(this));
            Log.d(TAG, "Global exception handler initialized");
            
            // Check for previous crash
            String lastCrash = AppExceptionHandler.getLastCrashLog(this);
            if (lastCrash != null) {
                Log.w(TAG, "Previous crash detected. Log saved.");
                // In production, you could send this to a crash reporting service
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize exception handler", e);
        }
    }

    /**
     * Gets the application instance
     */
    public static ImmunizationApp getInstance() {
        return instance;
    }

    /**
     * Gets the application context safely
     */
    public static android.content.Context getAppContext() {
        if (instance != null) {
            return instance.getApplicationContext();
        }
        return null;
    }
}

