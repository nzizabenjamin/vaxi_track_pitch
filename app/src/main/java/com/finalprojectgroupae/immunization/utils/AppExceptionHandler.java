package com.finalprojectgroupae.immunization.utils;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Global Exception Handler for the Immunization Planner & Tracker Application.
 * 
 * Provides:
 * - Uncaught exception handling
 * - Crash logging
 * - Graceful error recovery
 * - User-friendly error messages
 * 
 * Professional-grade error handling for healthcare applications.
 */
public class AppExceptionHandler implements Thread.UncaughtExceptionHandler {

    private static final String TAG = "AppExceptionHandler";
    
    private final Application application;
    private final Thread.UncaughtExceptionHandler defaultHandler;
    private Activity currentActivity;

    public AppExceptionHandler(Application application) {
        this.application = application;
        this.defaultHandler = Thread.getDefaultUncaughtExceptionHandler();
        
        // Register activity lifecycle callbacks to track current activity
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {}

            @Override
            public void onActivityStarted(@NonNull Activity activity) {
                currentActivity = activity;
            }

            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                currentActivity = activity;
            }

            @Override
            public void onActivityPaused(@NonNull Activity activity) {}

            @Override
            public void onActivityStopped(@NonNull Activity activity) {
                if (currentActivity == activity) {
                    currentActivity = null;
                }
            }

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {}

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {}
        });
    }

    @Override
    public void uncaughtException(@NonNull Thread thread, @NonNull Throwable throwable) {
        try {
            // Log the exception
            String errorReport = buildErrorReport(thread, throwable);
            Log.e(TAG, "UNCAUGHT EXCEPTION:\n" + errorReport);
            
            // Save crash log to preferences for later retrieval
            saveCrashLog(errorReport);
            
            // Try to restart the app gracefully
            restartApplication();
            
        } catch (Exception e) {
            Log.e(TAG, "Error in exception handler", e);
        }
        
        // Let the default handler finish the process
        if (defaultHandler != null) {
            defaultHandler.uncaughtException(thread, throwable);
        }
    }

    private String buildErrorReport(Thread thread, Throwable throwable) {
        StringBuilder report = new StringBuilder();
        
        report.append("=== IMMUNIZATION PLANNER CRASH REPORT ===\n\n");
        report.append("Time: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date())).append("\n");
        report.append("Thread: ").append(thread.getName()).append("\n");
        report.append("Activity: ").append(currentActivity != null ? currentActivity.getClass().getSimpleName() : "Unknown").append("\n\n");
        
        report.append("=== EXCEPTION ===\n");
        report.append("Type: ").append(throwable.getClass().getName()).append("\n");
        report.append("Message: ").append(throwable.getMessage()).append("\n\n");
        
        report.append("=== STACK TRACE ===\n");
        StringWriter sw = new StringWriter();
        throwable.printStackTrace(new PrintWriter(sw));
        report.append(sw.toString()).append("\n");
        
        // Include cause if available
        Throwable cause = throwable.getCause();
        if (cause != null) {
            report.append("=== ROOT CAUSE ===\n");
            report.append("Type: ").append(cause.getClass().getName()).append("\n");
            report.append("Message: ").append(cause.getMessage()).append("\n");
            sw = new StringWriter();
            cause.printStackTrace(new PrintWriter(sw));
            report.append(sw.toString()).append("\n");
        }
        
        return report.toString();
    }

    private void saveCrashLog(String errorReport) {
        try {
            application.getSharedPreferences("crash_logs", Context.MODE_PRIVATE)
                .edit()
                .putString("last_crash", errorReport)
                .putLong("last_crash_time", System.currentTimeMillis())
                .apply();
        } catch (Exception e) {
            Log.e(TAG, "Failed to save crash log", e);
        }
    }

    private void restartApplication() {
        try {
            Intent intent = application.getPackageManager()
                .getLaunchIntentForPackage(application.getPackageName());
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                application.startActivity(intent);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to restart application", e);
        }
    }

    /**
     * Retrieves the last crash log if available
     */
    public static String getLastCrashLog(Context context) {
        return context.getSharedPreferences("crash_logs", Context.MODE_PRIVATE)
            .getString("last_crash", null);
    }

    /**
     * Clears the last crash log
     */
    public static void clearCrashLog(Context context) {
        context.getSharedPreferences("crash_logs", Context.MODE_PRIVATE)
            .edit()
            .remove("last_crash")
            .remove("last_crash_time")
            .apply();
    }
}

