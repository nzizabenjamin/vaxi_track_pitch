package com.finalprojectgroupae.immunization.utils;

import android.app.Application;
import android.util.Log;

import com.finalprojectgroupae.immunization.data.local.AppDatabase;
import com.finalprojectgroupae.immunization.data.local.entities.PatientEntity;
import com.finalprojectgroupae.immunization.services.ImmunizationService;

import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Populates the database with sample patient data for testing
 */
public class SampleDataPopulator {

    private static final String TAG = "SampleDataPopulator";

    private final Application application;
    private final ImmunizationService immunizationService;
    private final ExecutorService executorService;

    public SampleDataPopulator(Application application) {
        this.application = application;
        this.immunizationService = new ImmunizationService(application);
        this.executorService = Executors.newSingleThreadExecutor();
    }

    /**
     * Populate sample patients - call this from MainActivity or a debug menu
     */
    public void populateSampleData() {
        executorService.execute(() -> {
            AppDatabase database = AppDatabase.getInstance(application);

            // Check if data already exists (synchronous check on background thread)
            int patientCount = database.patientDao().getAllPatients().size();

            if (patientCount > 0) {
                Log.i(TAG, "Sample data already exists. Skipping population.");
                return;
            }

            Log.i(TAG, "Populating sample data...");

            // Create sample patients
            createPatient("Aisha", "Uwera", getBirthDate(0, 3, 15), "female", "Marie Uwera", "+250788123456", "Kigali", "Gasabo");
            createPatient("Jean", "Mugabo", getBirthDate(0, 6, 10), "male", "Claire Mugabo", "+250788234567", "Kigali", "Kicukiro");
            createPatient("Grace", "Uwase", getBirthDate(1, 2, 5), "female", "Paul Uwase", "+250788345678", "Kigali", "Nyarugenge");
            createPatient("David", "Nkusi", getBirthDate(0, 1, 20), "male", "Sarah Nkusi", "+250788456789", "Kigali", "Gasabo");
            createPatient("Hope", "Mutesi", getBirthDate(2, 0, 10), "female", "John Mutesi", "+250788567890", "Kigali", "Kicukiro");

            // Wait a bit for all registrations to complete
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            Log.i(TAG, "Sample data population completed!");
        });
    }

    private void createPatient(String firstName, String lastName, Date birthDate, String gender,
                               String guardianName, String guardianPhone,
                               String village, String district) {

        PatientEntity patient = new PatientEntity();
        patient.setFirstName(firstName);
        patient.setLastName(lastName);
        patient.setDateOfBirth(birthDate);
        patient.setGender(gender);
        patient.setGuardianName(guardianName);
        patient.setGuardianPhone(guardianPhone);
        patient.setVillage(village);
        patient.setDistrict(district);
        patient.setActive(true);

        // Register patient (this will create care plan and schedule)
        immunizationService.registerPatient(patient, (patientId, carePlanId) -> {
            Log.i(TAG, "Created patient: " + firstName + " " + lastName + " (ID: " + patientId + ")");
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
}