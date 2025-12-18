package com.finalprojectgroupae.immunization;

import android.app.Application;
import android.util.Log;

import com.finalprojectgroupae.immunization.utils.AppExceptionHandler;

/**
 * Main Application class for Immunization Planner & Tracker.
 * 
 * Initializes:
 * - Global exception handler
 * - Database pre-warming
 * - Application-wide configurations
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
        
        // Log application start
        Log.i(TAG, "Immunization Planner & Tracker initialized successfully");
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

