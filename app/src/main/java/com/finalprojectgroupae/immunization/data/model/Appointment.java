package com.finalprojectgroupae.immunization.data.model;

import androidx.annotation.ColorRes;

import java.util.Date;

/**
 * Appointment for vaccination
 * Enhanced to match class diagram with proper relationships
 */
public class Appointment {
    private String appointmentId;
    private String patientId;         // Reference to Patient
    private String scheduledDoseId;  // Reference to ScheduledDose (0..1)
    private Date appointmentDate;
    private String status;           // e.g., "SCHEDULED", "CONFIRMED", "CANCELLED", "COMPLETED"
    
    // Legacy fields for UI compatibility
    private String title;
    private String location;
    private String date;
    private String time;
    private String mode;
    @ColorRes
    private int modeColorRes;

    public Appointment() {
    }

    // New constructor matching class diagram
    public Appointment(String appointmentId, String patientId, String scheduledDoseId, Date appointmentDate, String status) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.scheduledDoseId = scheduledDoseId;
        this.appointmentDate = appointmentDate;
        this.status = status;
    }

    // Legacy constructor for backward compatibility
    public Appointment(String title,
                       String location,
                       String date,
                       String time,
                       String mode,
                       @ColorRes int modeColorRes) {
        this.title = title;
        this.location = location;
        this.date = date;
        this.time = time;
        this.mode = mode;
        this.modeColorRes = modeColorRes;
    }

    /**
     * Creates a new appointment
     */
    public static Appointment createAppointment(String appointmentId, String patientId,
                                               String scheduledDoseId, Date appointmentDate) {
        return new Appointment(appointmentId, patientId, scheduledDoseId, appointmentDate, "SCHEDULED");
    }

    /**
     * Reschedules the appointment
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

    // Legacy getters for UI compatibility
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
        return date;
    }

    public void setDate(String date) {
        this.date = date;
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

    @ColorRes
    public int getModeColorRes() {
        return modeColorRes;
    }

    public void setModeColorRes(@ColorRes int modeColorRes) {
        this.modeColorRes = modeColorRes;
    }
}

