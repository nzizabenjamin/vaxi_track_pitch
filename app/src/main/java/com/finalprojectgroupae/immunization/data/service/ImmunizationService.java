package com.finalprojectgroupae.immunization.data.service;

import com.finalprojectgroupae.immunization.data.model.Immunization;

import java.util.Date;
import java.util.UUID;

/**
 * Service for recording immunizations
 */
public class ImmunizationService {
    private final FHIRService fhirService;

    public ImmunizationService(FHIRService fhirService) {
        this.fhirService = fhirService;
    }

    /**
     * Records an immunization
     * @param patientId Patient ID
     * @param scheduledDoseId Scheduled dose ID (can be null for catch-up immunizations)
     * @param vaccineCode CVX code
     * @param lotNumber Lot number
     * @param administeredBy CHW userId who administered the vaccine
     * @return Immunization record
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

        // Sync to FHIR if service is available
        if (fhirService != null) {
            fhirService.createOrUpdateImmunization(immunization);
        }

        return immunization;
    }
}

