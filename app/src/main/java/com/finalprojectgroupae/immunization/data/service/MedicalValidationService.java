package com.finalprojectgroupae.immunization.data.service;

import com.finalprojectgroupae.immunization.data.model.Immunization;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.data.model.VaccineDose;
import com.finalprojectgroupae.immunization.data.model.enums.DoseStatus;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Medical validation service for immunization safety checks.
 * Implements WHO EPI guidelines and medical best practices.
 * 
 * As a medical professional, this service ensures:
 * - Age-appropriate vaccination
 * - Minimum interval compliance
 * - Contraindication checking
 * - Vaccine safety validation
 */
public class MedicalValidationService {
    
    /**
     * Validates if a patient is eligible for a vaccine based on age.
     * @param patient Patient record
     * @param vaccineDose Vaccine dose template
     * @return Validation result with message
     */
    public ValidationResult validateAgeEligibility(Patient patient, VaccineDose vaccineDose) {
        if (patient == null || patient.getDateOfBirth() == null) {
            return ValidationResult.error("Patient birth date is required");
        }
        
        if (vaccineDose == null) {
            return ValidationResult.error("Vaccine dose information is required");
        }
        
        int patientAgeMonths = patient.getAgeInMonths();
        int requiredAgeMonths = vaccineDose.getAgeInMonths();
        
        if (patientAgeMonths < requiredAgeMonths) {
            int monthsRemaining = requiredAgeMonths - patientAgeMonths;
            return ValidationResult.error(
                String.format("Patient is too young. Vaccine requires age %d months, patient is %d months old. Wait %d more month(s).",
                    requiredAgeMonths, patientAgeMonths, monthsRemaining)
            );
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Validates minimum interval between vaccine doses.
     * Critical for vaccine safety and effectiveness.
     * @param patient Patient record
     * @param vaccineDose Vaccine dose to be administered
     * @param previousImmunizations List of previous immunizations
     * @return Validation result
     */
    public ValidationResult validateMinimumInterval(Patient patient, VaccineDose vaccineDose, 
                                                   List<Immunization> previousImmunizations) {
        if (vaccineDose == null) {
            return ValidationResult.success(); // No interval requirement
        }
        
        int minIntervalDays = vaccineDose.getMinIntervalDays();
        if (minIntervalDays <= 0) {
            return ValidationResult.success(); // No minimum interval
        }
        
        if (previousImmunizations == null || previousImmunizations.isEmpty()) {
            return ValidationResult.success(); // First dose, no interval check needed
        }
        
        // Find the most recent immunization for the same vaccine
        Date mostRecentDate = null;
        String vaccineDefId = vaccineDose.getVaccineDefId();
        
        for (Immunization imm : previousImmunizations) {
            // Check if this is the same vaccine (would need to look up vaccineDefId from vaccineCode)
            // For now, we'll check if administered date is recent
            if (imm.getAdministeredDate() != null) {
                if (mostRecentDate == null || imm.getAdministeredDate().after(mostRecentDate)) {
                    mostRecentDate = imm.getAdministeredDate();
                }
            }
        }
        
        if (mostRecentDate != null) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(mostRecentDate);
            cal.add(Calendar.DAY_OF_MONTH, minIntervalDays);
            Date earliestNextDose = cal.getTime();
            Date now = new Date();
            
            if (now.before(earliestNextDose)) {
                long daysRemaining = (earliestNextDose.getTime() - now.getTime()) / (1000 * 60 * 60 * 24);
                return ValidationResult.error(
                    String.format("Minimum interval not met. Wait %d more day(s) before administering this vaccine.",
                        daysRemaining)
                );
            }
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Validates if patient has any contraindications for vaccination.
     * @param patient Patient record
     * @param previousImmunizations Previous immunization history
     * @return Validation result
     */
    public ValidationResult validateContraindications(Patient patient, List<Immunization> previousImmunizations) {
        if (patient == null) {
            return ValidationResult.error("Patient information is required");
        }
        
        // Check for severe adverse reactions in previous immunizations
        if (previousImmunizations != null) {
            for (Immunization imm : previousImmunizations) {
                // In a real system, we'd check for specific adverse reaction codes
                // For now, we check status
                if ("not-done".equals(imm.getStatus()) || "contraindicated".equals(imm.getStatus())) {
                    return ValidationResult.warning(
                        "Patient has previous immunization marked as contraindicated. Please review medical history before proceeding."
                    );
                }
            }
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Validates lot number format (basic validation).
     * In production, this would check against a vaccine lot database.
     * @param lotNumber Lot number to validate
     * @return Validation result
     */
    public ValidationResult validateLotNumber(String lotNumber) {
        if (lotNumber == null || lotNumber.trim().isEmpty()) {
            return ValidationResult.error("Lot number is required for vaccine tracking and recall purposes");
        }
        
        // Basic format validation: alphanumeric, minimum 3 characters
        if (!lotNumber.matches("^[A-Za-z0-9]{3,}$")) {
            return ValidationResult.error("Lot number must be alphanumeric and at least 3 characters");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Validates that a scheduled dose exists and is appropriate.
     * @param scheduledDose Scheduled dose to validate
     * @param vaccineDose Vaccine dose template
     * @return Validation result
     */
    public ValidationResult validateScheduledDose(ScheduledDose scheduledDose, VaccineDose vaccineDose) {
        if (scheduledDose == null) {
            return ValidationResult.warning("No scheduled dose found. This may be a catch-up vaccination.");
        }
        
        if (scheduledDose.getStatus() == DoseStatus.COMPLETED) {
            return ValidationResult.error("This dose has already been completed. Cannot record duplicate immunization.");
        }
        
        if (scheduledDose.getStatus() == DoseStatus.CANCELLED) {
            return ValidationResult.error("This scheduled dose has been cancelled. Please review before recording.");
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Comprehensive validation before recording immunization.
     * @param patient Patient record
     * @param vaccineDose Vaccine dose template
     * @param scheduledDose Scheduled dose (may be null for catch-up)
     * @param previousImmunizations Previous immunization history
     * @param lotNumber Vaccine lot number
     * @return Combined validation result
     */
    public ValidationResult validateBeforeImmunization(Patient patient, VaccineDose vaccineDose,
                                                      ScheduledDose scheduledDose,
                                                      List<Immunization> previousImmunizations,
                                                      String lotNumber) {
        // Age validation
        ValidationResult ageResult = validateAgeEligibility(patient, vaccineDose);
        if (!ageResult.isValid()) {
            return ageResult;
        }
        
        // Interval validation
        ValidationResult intervalResult = validateMinimumInterval(patient, vaccineDose, previousImmunizations);
        if (!intervalResult.isValid()) {
            return intervalResult;
        }
        
        // Contraindication check
        ValidationResult contraindicationResult = validateContraindications(patient, previousImmunizations);
        if (contraindicationResult.isError()) {
            return contraindicationResult;
        }
        
        // Lot number validation
        ValidationResult lotResult = validateLotNumber(lotNumber);
        if (!lotResult.isValid()) {
            return lotResult;
        }
        
        // Scheduled dose validation
        ValidationResult scheduledResult = validateScheduledDose(scheduledDose, vaccineDose);
        if (scheduledResult.isError()) {
            return scheduledResult;
        }
        
        // If there are warnings, include them but allow proceeding
        if (contraindicationResult.isWarning() || scheduledResult.isWarning()) {
            return ValidationResult.warning(
                (contraindicationResult.isWarning() ? contraindicationResult.getMessage() + " " : "") +
                (scheduledResult.isWarning() ? scheduledResult.getMessage() : "")
            );
        }
        
        return ValidationResult.success();
    }
    
    /**
     * Validation result class
     */
    public static class ValidationResult {
        private final boolean valid;
        private final boolean warning;
        private final String message;
        
        private ValidationResult(boolean valid, boolean warning, String message) {
            this.valid = valid;
            this.warning = warning;
            this.message = message;
        }
        
        public static ValidationResult success() {
            return new ValidationResult(true, false, null);
        }
        
        public static ValidationResult warning(String message) {
            return new ValidationResult(true, true, message);
        }
        
        public static ValidationResult error(String message) {
            return new ValidationResult(false, false, message);
        }
        
        public boolean isValid() {
            return valid;
        }
        
        public boolean isWarning() {
            return warning;
        }
        
        public boolean isError() {
            return !valid && !warning;
        }
        
        public String getMessage() {
            return message;
        }
    }
}

