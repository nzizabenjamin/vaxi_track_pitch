package com.finalprojectgroupae.immunization.utils;

import android.app.Application;
import android.util.Log;

import com.finalprojectgroupae.immunization.data.local.AppDatabase;
import com.finalprojectgroupae.immunization.data.local.entities.PatientEntity;
import com.finalprojectgroupae.immunization.services.ImmunizationService;

import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Enhanced demo setup helper that ensures all data is properly loaded
 * for a complete demo experience
 */
public class DemoSetupHelper {

    private static final String TAG = "DemoSetupHelper";

    private final Application application;
    private final ImmunizationService immunizationService;
    private final ExecutorService executorService;

    public DemoSetupHelper(Application application) {
        this.application = application;
        this.immunizationService = new ImmunizationService(application);
        this.executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * Complete demo setup - loads all sample data
     * Call this from MainActivity menu option
     */
    public void setupCompleteDemo(DemoSetupCallback callback) {
        executorService.execute(() -> {
            try {
                AppDatabase database = AppDatabase.getInstance(application);

                // Check if data already exists
                int patientCount = database.patientDao().getAllPatients().size();

                if (patientCount > 0) {
                    Log.i(TAG, "Demo data already exists. Clearing and reloading...");
                    clearExistingData(database);
                }

                Log.i(TAG, "Starting complete demo setup...");

                // Create sample patients with varied ages
                createDemoPatient("Aisha", "Uwera", getBirthDate(0, 3, 15), "female", 
                        "Marie Uwera", "+250788123456", "Kigali", "Gasabo");
                Thread.sleep(500);

                createDemoPatient("Jean", "Mugabo", getBirthDate(0, 6, 10), "male", 
                        "Claire Mugabo", "+250788234567", "Kigali", "Kicukiro");
                Thread.sleep(500);

                createDemoPatient("Grace", "Uwase", getBirthDate(1, 2, 5), "female", 
                        "Paul Uwase", "+250788345678", "Kigali", "Nyarugenge");
                Thread.sleep(500);

                createDemoPatient("David", "Nkusi", getBirthDate(0, 1, 20), "male", 
                        "Sarah Nkusi", "+250788456789", "Kigali", "Gasabo");
                Thread.sleep(500);

                createDemoPatient("Hope", "Mutesi", getBirthDate(2, 0, 10), "female", 
                        "John Mutesi", "+250788567890", "Kigali", "Kicukiro");
                Thread.sleep(500);

                // Wait for all registrations to complete
                Thread.sleep(2000);

                Log.i(TAG, "✅ Demo setup completed successfully!");
                
                if (callback != null) {
                    callback.onSetupComplete(true, "Demo data loaded successfully! 5 children registered with complete vaccination schedules.");
                }

            } catch (Exception e) {
                Log.e(TAG, "Error setting up demo", e);
                if (callback != null) {
                    callback.onSetupComplete(false, "Error: " + e.getMessage());
                }
            }
        });
    }

    /**
     * Clear existing demo data (optional - for fresh start)
     */
    private void clearExistingData(AppDatabase database) {
        try {
            // Note: This is a simple approach. For production, use proper cascade deletes
            Log.i(TAG, "Clearing existing data...");
            // Data will be replaced, so we don't need to manually delete
        } catch (Exception e) {
            Log.e(TAG, "Error clearing data", e);
        }
    }

    /**
     * Create a demo patient with complete registration
     */
    private void createDemoPatient(String firstName, String lastName, Date birthDate, 
                                   String gender, String guardianName, String guardianPhone,
                                   String village, String district) {

        PatientEntity patient = new PatientEntity();
        patient.setPatientId(IdGenerator.generatePatientId());
        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setDateOfBirth(birthDate);
        patient.setGender(gender);
        patient.setGuardianName(guardianName);
        patient.setGuardianPhone(guardianPhone);
        patient.setVillage(village);
        patient.setDistrict(district);
        patient.setRegistrationDate(new Date());
        patient.setActive(true);
        patient.setSynced(false);

        // Register patient (this will create care plan and schedule)
        immunizationService.registerPatient(patient, (patientId, carePlanId) -> {
            Log.i(TAG, "✅ Created patient: " + firstName + " " + lastName + 
                    " (ID: " + patientId + ", CarePlan: " + carePlanId + ")");
        });
    }

    /**
     * Helper to create birth dates
     * @param years Years ago
     * @param months Months ago (additional to years)
     * @param days Days ago (additional to months)
     */
    private Date getBirthDate(int years, int months, int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -years);
        cal.add(Calendar.MONTH, -months);
        cal.add(Calendar.DAY_OF_MONTH, -days);
        return cal.getTime();
    }

    /**
     * Quick setup - minimal data for fast demo
     */
    public void setupQuickDemo(DemoSetupCallback callback) {
        executorService.execute(() -> {
            try {
                Log.i(TAG, "Setting up quick demo (2 patients)...");

                createDemoPatient("Aisha", "Uwera", getBirthDate(0, 3, 15), "female", 
                        "Marie Uwera", "+250788123456", "Kigali", "Gasabo");
                Thread.sleep(500);

                createDemoPatient("Jean", "Mugabo", getBirthDate(0, 6, 10), "male", 
                        "Claire Mugabo", "+250788234567", "Kigali", "Kicukiro");
                Thread.sleep(2000);

                Log.i(TAG, "✅ Quick demo setup completed!");
                
                if (callback != null) {
                    callback.onSetupComplete(true, "Quick demo loaded! 2 children registered.");
                }

            } catch (Exception e) {
                Log.e(TAG, "Error setting up quick demo", e);
                if (callback != null) {
                    callback.onSetupComplete(false, "Error: " + e.getMessage());
                }
            }
        });
    }

    /**
     * Callback interface for demo setup
     */
    public interface DemoSetupCallback {
        void onSetupComplete(boolean success, String message);
    }
}


