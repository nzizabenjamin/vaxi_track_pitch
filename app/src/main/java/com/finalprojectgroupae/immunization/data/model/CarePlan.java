package com.finalprojectgroupae.immunization.data.model;

/**
 * UI model for CarePlan display.
 */
public class CarePlan {
    private String carePlanId;
    private String patientId;
    private String patientName;
    private String status;
    private String nextDueVaccine;
    private String nextDueDate;
    private String notes;
    private int statusColorRes;

    public CarePlan() {
    }

    public CarePlan(String carePlanId, String patientId, String patientName, String status, 
                   String nextDueVaccine, String nextDueDate, String notes) {
        this.carePlanId = carePlanId;
        this.patientId = patientId;
        this.patientName = patientName;
        this.status = status;
        this.nextDueVaccine = nextDueVaccine;
        this.nextDueDate = nextDueDate;
        this.notes = notes;
        this.statusColorRes = getStatusColor(status);
    }

    private int getStatusColor(String status) {
        if (status == null) return android.R.color.darker_gray;
        switch (status.toLowerCase()) {
            case "active":
                return android.R.color.holo_green_dark;
            case "completed":
                return android.R.color.holo_blue_dark;
            case "cancelled":
                return android.R.color.holo_red_dark;
            default:
                return android.R.color.darker_gray;
        }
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

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        this.statusColorRes = getStatusColor(status);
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

    public int getStatusColorRes() {
        return statusColorRes;
    }

    public void setStatusColorRes(int statusColorRes) {
        this.statusColorRes = statusColorRes;
    }
}

