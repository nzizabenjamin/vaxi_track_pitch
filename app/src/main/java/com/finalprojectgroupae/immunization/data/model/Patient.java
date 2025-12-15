package com.finalprojectgroupae.immunization.data.model;

import java.util.Calendar;
import java.util.Date;

/**
 * Patient/Child record with demographic information
 */
public class Patient {
    private String patientId;
    private String firstName;
    private String lastName;
    private Date dateOfBirth;
    private String guardianId;  // Reference to guardian/parent

    public Patient() {
    }

    public Patient(String patientId, String firstName, String lastName, Date dateOfBirth, String guardianId) {
        this.patientId = patientId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.guardianId = guardianId;
    }

    /**
     * Registers a new patient
     */
    public static Patient registerPatient(String patientId, String firstName, String lastName,
                                         Date dateOfBirth, String guardianId) {
        return new Patient(patientId, firstName, lastName, dateOfBirth, guardianId);
    }

    /**
     * Updates patient information
     */
    public void updatePatientInfo(String firstName, String lastName, Date dateOfBirth, String guardianId) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.guardianId = guardianId;
    }

    /**
     * Calculates and returns the patient's age in months
     */
    public int getAgeInMonths() {
        if (dateOfBirth == null) {
            return 0;
        }
        
        Calendar birthCal = Calendar.getInstance();
        birthCal.setTime(dateOfBirth);
        Calendar now = Calendar.getInstance();
        
        int years = now.get(Calendar.YEAR) - birthCal.get(Calendar.YEAR);
        int months = now.get(Calendar.MONTH) - birthCal.get(Calendar.MONTH);
        
        return years * 12 + months;
    }

    /**
     * Gets the full name of the patient
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Getters and Setters
    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Date getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGuardianId() {
        return guardianId;
    }

    public void setGuardianId(String guardianId) {
        this.guardianId = guardianId;
    }
}

