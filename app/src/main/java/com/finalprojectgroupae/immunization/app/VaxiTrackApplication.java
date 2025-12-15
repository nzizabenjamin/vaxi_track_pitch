package com.finalprojectgroupae.immunization.app;

import android.app.Application;

import com.finalprojectgroupae.immunization.data.manager.VaxiTrackManager;

/**
 * Custom Application class to hold a singleton instance of VaxiTrackManager
 * This ensures that the manager is initialized once and accessible throughout the application lifecycle.
 */
public class VaxiTrackApplication extends Application {

    private VaxiTrackManager vaxiTrackManager;

    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize VaxiTrackManager once when the application starts
        // Pass the application context to initialize the repository
        vaxiTrackManager = new VaxiTrackManager(this);
    }

    /**
     * Provides the singleton instance of VaxiTrackManager
     * @return The VaxiTrackManager instance
     */
    public VaxiTrackManager getVaxiTrackManager() {
        return vaxiTrackManager;
    }
}


