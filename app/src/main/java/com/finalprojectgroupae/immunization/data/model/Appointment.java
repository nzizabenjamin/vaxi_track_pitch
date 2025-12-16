package com.finalprojectgroupae.immunization.data.model;

import java.util.Date;
import java.util.UUID;

/**
 * Appointment model for tracking scheduled visits
 * Enhanced to match the class diagram specification
 */
public class Appointment {
    private String appointmentId;
    private String patientId;
    private String scheduledDoseId;  // Reference to ScheduledDose
    private Date appointmentDate;
    private String status;  // e.g., "SCHEDULED", "CONFIRMED", "COMPLETED", "CANCELLED", "NO_SHOW"

    // Legacy fields for backward compatibility
    private String title;
    private String location;
    private String time;
    private String mode;
    private int modeColorRes;

    public Appointment() {
        this.status = "SCHEDULED";
    }

    public Appointment(String appointmentId, String patientId, String scheduledDoseId, Date appointmentDate, String status) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.scheduledDoseId = scheduledDoseId;
        this.appointmentDate = appointmentDate;
        this.status = status != null ? status : "SCHEDULED";
    }

    // Legacy constructor for backward compatibility
    public Appointment(String title, String location, String date, String time, String mode, int modeColorRes) {
        this.title = title;
        this.location = location;
        this.time = time;
        this.mode = mode;
        this.modeColorRes = modeColorRes;
        this.status = "SCHEDULED";
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            this.appointmentDate = sdf.parse(date);
        } catch (Exception e) {
            this.appointmentDate = new Date();
        }
        this.appointmentId = UUID.randomUUID().toString();
    }

    /**
     * Creates a new appointment
     */
    public static Appointment createAppointment(String patientId, String scheduledDoseId, Date appointmentDate) {
        String appointmentId = UUID.randomUUID().toString();
        return new Appointment(appointmentId, patientId, scheduledDoseId, appointmentDate, "SCHEDULED");
    }

    /**
     * Reschedules the appointment to a new date
     */
    public void rescheduleAppointment(Date newDate) {
        this.appointmentDate = newDate;
        this.status = "SCHEDULED";
    }

    /**
     * Cancels the appointment
     */
    public void cancelAppointment() {
        this.status = "CANCELLED";
    }

    /**
     * Marks appointment as completed
     */
    public void markCompleted() {
        this.status = "COMPLETED";
    }

    /**
     * Checks if appointment is upcoming
     */
    public boolean isUpcoming() {
        if (appointmentDate == null) {
            return false;
        }
        Date now = new Date();
        return appointmentDate.after(now) &&
               (status.equals("SCHEDULED") || status.equals("CONFIRMED"));
    }

    // Getters and Setters
    public String getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(String appointmentId) {
        this.appointmentId = appointmentId;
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

    public Date getAppointmentDate() {
        return appointmentDate;
    }

    public void setAppointmentDate(Date appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Legacy getters for backward compatibility
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDate() {
        if (appointmentDate != null) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault());
            return sdf.format(appointmentDate);
        }
        return "";
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public int getModeColorRes() {
        return modeColorRes;
    }

    public void setModeColorRes(int modeColorRes) {
        this.modeColorRes = modeColorRes;
    }
}

