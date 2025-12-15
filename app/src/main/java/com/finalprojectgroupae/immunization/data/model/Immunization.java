package com.finalprojectgroupae.immunization.data.model;

import java.util.Date;

/**
 * Actual immunization record
 * Represents a vaccine that has been administered to a patient
 */
public class Immunization {
    private String immunizationId;
    private String patientId;         // Reference to Patient
    private String scheduledDoseId;   // Reference to ScheduledDose (0..1)
    private String vaccineCode;       // CVX code
    private Date administeredDate;
    private String lotNumber;
    private String administeredBy;    // CHW ID

    public Immunization() {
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
        // Immunization is complete when recorded
        // This method can be used for additional processing
    }

    /**
     * Validates the lot number format
     */
    public boolean validateLotNumber() {
        if (lotNumber == null || lotNumber.trim().isEmpty()) {
            return false;
        }
        // Add specific validation rules for lot numbers
        return lotNumber.length() >= 3 && lotNumber.matches("[A-Z0-9-]+");
    }

    /**
     * Syncs the immunization record to FHIR server
     */
    public void syncToFHIR() {
        // This would typically make an API call to sync with FHIR server
        // Implementation would depend on the FHIR client library being used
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
}

