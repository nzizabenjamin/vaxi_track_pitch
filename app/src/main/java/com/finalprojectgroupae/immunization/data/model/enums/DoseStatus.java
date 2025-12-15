package com.finalprojectgroupae.immunization.data.model.enums;

/**
 * Enum representing the status of a scheduled vaccine dose
 */
public enum DoseStatus {
    SCHEDULED,  // Dose is scheduled for future
    DUE,        // Dose is due now
    OVERDUE,    // Dose is past due date
    COMPLETED,  // Dose has been administered
    MISSED,     // Dose was missed
    CANCELLED   // Dose was cancelled
}

