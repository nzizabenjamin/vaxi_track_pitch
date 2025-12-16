package com.finalprojectgroupae.immunization.data.model;

import java.util.Date;

/**
 * Actual immunization record when a vaccine is administered
 * Records the completion of a ScheduledDose
 * administered_by is CHW userId
 */
public class Immunization {
    private String immunizationId;
    private String patientId;
    private String scheduledDoseId;  // Reference to ScheduledDose
    private String vaccineCode;  // CVX code
    private Date administeredDate;
    private String lotNumber;
    private String administeredBy;  // CHW userId
    private String status;  // e.g., "completed", "not-done"

    public Immunization() {
        this.status = "completed";
    }

    public Immunization(String immunizationId, String patientId, String scheduledDoseId,
                      String vaccineCode, Date administeredDate, String lotNumber,
                      String administeredBy) {
        this.immunizationId = immunizationId;
        this.patientId = patientId;
        this.scheduledDoseId = scheduledDoseId;
        this.vaccineCode = vaccineCode;
        this.administeredDate = administeredDate;
        this.lotNumber = lotNumber;
        this.administeredBy = administeredBy;
        this.status = "completed";
    }

    /**
     * Records a new immunization
     */
    public static Immunization recordImmunization(String immunizationId, String patientId,
                                                  String scheduledDoseId, String vaccineCode,
                                                  Date administeredDate, String lotNumber,
                                                  String administeredBy) {
        return new Immunization(immunizationId, patientId, scheduledDoseId, vaccineCode,
                               administeredDate, lotNumber, administeredBy);
    }

    /**
     * Marks the immunization as complete
     */
    public void markAsComplete() {
        this.status = "completed";
        if (administeredDate == null) {
            this.administeredDate = new Date();
        }
    }

    /**
     * Validates the lot number format
     */
    public boolean validateLotNumber() {
        if (lotNumber == null || lotNumber.trim().isEmpty()) {
            return false;
        }
        return lotNumber.matches("^[A-Za-z0-9]{3,}$");
    }

    /**
     * Syncs this immunization record to FHIR server
     */
    public void syncToFHIR() {
        // Implementation would call FHIR API service
    }

    // Getters and Setters
    public String getImmunizationId() {
        return immunizationId;
    }

    public void setImmunizationId(String immunizationId) {
        this.immunizationId = immunizationId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getScheduledDoseId() {
        return scheduledDoseId;
    }

    public void setScheduledDoseId(String scheduledDoseId) {
        this.scheduledDoseId = scheduledDoseId;
    }

    public String getVaccineCode() {
        return vaccineCode;
    }

    public void setVaccineCode(String vaccineCode) {
        this.vaccineCode = vaccineCode;
    }

    public Date getAdministeredDate() {
        return administeredDate;
    }

    public void setAdministeredDate(Date administeredDate) {
        this.administeredDate = administeredDate;
    }

    public String getLotNumber() {
        return lotNumber;
    }

    public void setLotNumber(String lotNumber) {
        this.lotNumber = lotNumber;
    }

    public String getAdministeredBy() {
        return administeredBy;
    }

    public void setAdministeredBy(String administeredBy) {
        this.administeredBy = administeredBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

