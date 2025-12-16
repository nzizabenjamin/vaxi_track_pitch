package com.finalprojectgroupae.immunization.data.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Patient-specific care plan that contains scheduled doses
 * Generated when a patient is registered
 */
public class CarePlan {
    private String carePlanId;
    private String patientId;
    private String status;  // e.g., "ACTIVE", "COMPLETED", "CANCELLED"
    private Date createdDate;
    private Date updatedDate;
    private List<ScheduledDose> scheduledDoses;
    
    // Additional fields for UI display
    private String patientName;  // Patient name for display purposes
    private String nextDueVaccine;  // Next vaccine due
    private String nextDueDate;  // Formatted next due date
    private String notes;  // Additional notes about the care plan

    public CarePlan() {
        this.scheduledDoses = new ArrayList<>();
        this.createdDate = new Date();
        this.updatedDate = new Date();
    }

    public CarePlan(String carePlanId, String patientId, String status, Date createdDate, Date updatedDate) {
        this.carePlanId = carePlanId;
        this.patientId = patientId;
        this.status = status;
        this.createdDate = createdDate;
        this.updatedDate = updatedDate;
        this.scheduledDoses = new ArrayList<>();
    }

    /**
     * Generates a new care plan for a patient
     */
    public static CarePlan generateCarePlan(String carePlanId, String patientId) {
        CarePlan carePlan = new CarePlan();
        carePlan.setCarePlanId(carePlanId);
        carePlan.setPatientId(patientId);
        carePlan.setStatus("ACTIVE");
        return carePlan;
    }

    /**
     * Updates the care plan
     */
    public void updateCarePlan() {
        this.updatedDate = new Date();
    }

    /**
     * Gets all scheduled doses for this care plan
     */
    public List<ScheduledDose> getScheduledDoses() {
        return scheduledDoses;
    }

    /**
     * Adds a scheduled dose to the care plan
     */
    public void addScheduledDose(ScheduledDose scheduledDose) {
        if (scheduledDoses == null) {
            scheduledDoses = new ArrayList<>();
        }
        scheduledDoses.add(scheduledDose);
        updateCarePlan();
    }

    /**
     * Marks the care plan as completed
     */
    public void markCompleted() {
        this.status = "COMPLETED";
        this.updatedDate = new Date();
    }

    /**
     * Gets pending scheduled doses
     */
    public List<ScheduledDose> getPendingDoses() {
        List<ScheduledDose> pending = new ArrayList<>();
        if (scheduledDoses != null) {
            for (ScheduledDose dose : scheduledDoses) {
                if (dose.getStatus() != com.finalprojectgroupae.immunization.data.model.enums.DoseStatus.COMPLETED &&
                    dose.getStatus() != com.finalprojectgroupae.immunization.data.model.enums.DoseStatus.CANCELLED) {
                    pending.add(dose);
                }
            }
        }
        return pending;
    }

    // Getters and Setters
    public String getCarePlanId() {
        return carePlanId;
    }

    public void setCarePlanId(String carePlanId) {
        this.carePlanId = carePlanId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }

    public Date getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(Date updatedDate) {
        this.updatedDate = updatedDate;
    }

    public void setScheduledDoses(List<ScheduledDose> scheduledDoses) {
        this.scheduledDoses = scheduledDoses;
    }

    // Additional getters and setters for UI display fields
    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getNextDueVaccine() {
        return nextDueVaccine;
    }

    public void setNextDueVaccine(String nextDueVaccine) {
        this.nextDueVaccine = nextDueVaccine;
    }

    public String getNextDueDate() {
        return nextDueDate;
    }

    public void setNextDueDate(String nextDueDate) {
        this.nextDueDate = nextDueDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}

