package com.finalprojectgroupae.immunization.data.model;

import java.util.Calendar;
import java.util.Date;

/**
 * Patient model representing a child in the immunization system
 * Enhanced to link to Guardian and track CHW who created it
 */
public class Patient {
    private String patientId;
    private String firstName;
    private String lastName;
    private Date dateOfBirth;
    private String guardianId; // Reference to Guardian
    private String createdBy; // CHW userId who created this patient
    private Date createdAt;

    public Patient() {
        this.createdAt = new Date();
    }

    public Patient(String patientId, String firstName, String lastName, Date dateOfBirth,
                  String guardianId, String createdBy) {
        this.patientId = patientId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.guardianId = guardianId;
        this.createdBy = createdBy;
        this.createdAt = new Date();
    }

    /**
     * Registers a new patient (must be created by CHW and assigned to a guardian)
     */
    public static Patient registerPatient(String patientId, String firstName, String lastName,
                                          Date dateOfBirth, String guardianId, String createdByCHW) {
        return new Patient(patientId, firstName, lastName, dateOfBirth, guardianId, createdByCHW);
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
     * Gets the patient's age in months
     * @return Age in months
     */
    public int getAgeInMonths() {
        if (dateOfBirth == null) {
            return 0;
        }

        Calendar birthCal = Calendar.getInstance();
        birthCal.setTime(dateOfBirth);
        Calendar nowCal = Calendar.getInstance();

        int years = nowCal.get(Calendar.YEAR) - birthCal.get(Calendar.YEAR);
        int months = nowCal.get(Calendar.MONTH) - birthCal.get(Calendar.MONTH);

        return (years * 12) + months;
    }

    /**
     * Gets full name of the patient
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

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}

