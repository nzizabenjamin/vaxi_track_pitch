package com.finalprojectgroupae.immunization.data.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Personalized care plan for a patient
 * Contains all scheduled doses for a patient
 */
public class CarePlan {
    private String carePlanId;
    private String patientId;  // Reference to Patient
    private String status;    // e.g., "ACTIVE", "COMPLETED", "CANCELLED"
    private Date createdDate;
    private Date updatedDate;
    private List<ScheduledDose> scheduledDoses;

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
        CarePlan plan = new CarePlan();
        plan.setCarePlanId(carePlanId);
        plan.setPatientId(patientId);
        plan.setStatus("ACTIVE");
        return plan;
    }

    /**
     * Updates the care plan
     */
    public void updateCarePlan(String status) {
        this.status = status;
        this.updatedDate = new Date();
    }

    /**
     * Gets all scheduled doses in this care plan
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
        this.updatedDate = new Date();
    }

    /**
     * Marks the care plan as completed
     */
    public void markCompleted() {
        this.status = "COMPLETED";
        this.updatedDate = new Date();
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
}

