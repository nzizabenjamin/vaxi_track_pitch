package com.finalprojectgroupae.immunization.data.service;

import com.finalprojectgroupae.immunization.data.model.Immunization;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.data.model.enums.DoseStatus;

import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing immunizations
 * Handles recording immunizations and updating scheduled doses
 */
public class ImmunizationService {
    private FHIRService fhirService;

    public ImmunizationService(FHIRService fhirService) {
        this.fhirService = fhirService;
    }

    /**
     * Records a new immunization
     * Marks the corresponding ScheduledDose as completed
     * 
     * @param patientId Patient ID
     * @param scheduledDoseId Scheduled dose ID
     * @param vaccineCode Vaccine CVX code
     * @param lotNumber Lot number
     * @param administeredBy CHW ID
     * @return Created immunization record
     */
    public Immunization recordImmunization(String patientId, String scheduledDoseId,
                                          String vaccineCode, String lotNumber,
                                          String administeredBy) {
        String immunizationId = UUID.randomUUID().toString();
        Date administeredDate = new Date();

        Immunization immunization = Immunization.recordImmunization(
            immunizationId,
            patientId,
            scheduledDoseId,
            vaccineCode,
            administeredDate,
            lotNumber,
            administeredBy
        );

        // Validate lot number
        if (!immunization.validateLotNumber()) {
            throw new IllegalArgumentException("Invalid lot number format");
        }

        // Mark as complete
        immunization.markAsComplete();

        // Sync to FHIR server
        if (fhirService != null) {
            fhirService.createImmunization(immunization);
        }

        return immunization;
    }

    /**
     * Records immunization and updates scheduled dose status
     */
    public Immunization recordImmunizationWithDoseUpdate(String patientId, ScheduledDose scheduledDose,
                                                         String vaccineCode, String lotNumber,
                                                         String administeredBy) {
        // Record immunization
        Immunization immunization = recordImmunization(
            patientId,
            scheduledDose.getScheduledDoseId(),
            vaccineCode,
            lotNumber,
            administeredBy
        );

        // Update scheduled dose status
        if (scheduledDose != null) {
            scheduledDose.markCompleted();
        }

        return immunization;
    }

    /**
     * Gets all immunizations for a patient
     */
    public List<Immunization> getPatientImmunizations(String patientId) {
        if (fhirService != null) {
            return fhirService.fetchImmunizations(patientId);
        }
        return null;
    }

    /**
     * Validates immunization data before recording
     */
    public boolean validateImmunizationData(String vaccineCode, String lotNumber, String administeredBy) {
        if (vaccineCode == null || vaccineCode.trim().isEmpty()) {
            return false;
        }
        if (lotNumber == null || lotNumber.trim().isEmpty()) {
            return false;
        }
        if (administeredBy == null || administeredBy.trim().isEmpty()) {
            return false;
        }
        return true;
    }

    /**
     * Sets the FHIR service
     */
    public void setFhirService(FHIRService fhirService) {
        this.fhirService = fhirService;
    }
}

