package com.finalprojectgroupae.immunization.app;

import android.app.Application;

import com.finalprojectgroupae.immunization.data.manager.VaxiTrackManager;

/**
 * Application class to hold singleton instance of VaxiTrackManager
 */
public class VaxiTrackApplication extends Application {
    private static VaxiTrackManager vaxiTrackManager;

    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize VaxiTrackManager with application context
        vaxiTrackManager = new VaxiTrackManager(this);
    }

    /**
     * Gets the singleton instance of VaxiTrackManager
     */
    public static VaxiTrackManager getVaxiTrackManager() {
        return vaxiTrackManager;
    }
}



