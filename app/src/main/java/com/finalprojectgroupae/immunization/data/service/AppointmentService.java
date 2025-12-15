package com.finalprojectgroupae.immunization.data.service;

import com.finalprojectgroupae.immunization.data.model.Appointment;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;

import java.util.Date;
import java.util.List;

/**
 * Service for managing appointments
 * Handles appointment creation, rescheduling, and cancellation
 */
public class AppointmentService {
    private FHIRService fhirService;

    public AppointmentService(FHIRService fhirService) {
        this.fhirService = fhirService;
    }

    /**
     * Creates an appointment for a scheduled dose
     * As per class diagram: ScheduledDose schedules Appointment
     * 
     * @param patient Patient
     * @param scheduledDose Scheduled dose
     * @param appointmentDate Appointment date
     * @return Created appointment
     */
    public Appointment createAppointment(Patient patient, ScheduledDose scheduledDose, Date appointmentDate) {
        if (patient == null || scheduledDose == null || appointmentDate == null) {
            return null;
        }

        Appointment appointment = Appointment.createAppointment(
            patient.getPatientId(),
            scheduledDose.getScheduledDoseId(),
            appointmentDate
        );

        // Sync to FHIR server
        if (fhirService != null) {
            fhirService.createAppointment(appointment);
        }

        return appointment;
    }

    /**
     * Reschedules an appointment to a new date
     */
    public void rescheduleAppointment(Appointment appointment, Date newDate) {
        if (appointment != null && newDate != null) {
            appointment.rescheduleAppointment(newDate);
            
            // Sync to FHIR server
            if (fhirService != null) {
                fhirService.createAppointment(appointment);
            }
        }
    }

    /**
     * Cancels an appointment
     */
    public void cancelAppointment(Appointment appointment) {
        if (appointment != null) {
            appointment.cancelAppointment();
            
            // Sync to FHIR server
            if (fhirService != null) {
                fhirService.createAppointment(appointment);
            }
        }
    }

    /**
     * Gets all appointments for a patient
     */
    public List<Appointment> getPatientAppointments(String patientId) {
        if (fhirService != null) {
            return fhirService.fetchAppointments(patientId);
        }
        return null;
    }

    /**
     * Gets upcoming appointments for a patient
     */
    public List<Appointment> getUpcomingAppointments(String patientId) {
        List<Appointment> allAppointments = getPatientAppointments(patientId);
        if (allAppointments == null) {
            return null;
        }

        List<Appointment> upcoming = new java.util.ArrayList<>();
        for (Appointment appointment : allAppointments) {
            if (appointment.isUpcoming()) {
                upcoming.add(appointment);
            }
        }
        return upcoming;
    }

    /**
     * Marks appointment as completed
     */
    public void markAppointmentCompleted(Appointment appointment) {
        if (appointment != null) {
            appointment.markCompleted();
            
            // Sync to FHIR server
            if (fhirService != null) {
                fhirService.createAppointment(appointment);
            }
        }
    }

    /**
     * Sets the FHIR service
     */
    public void setFhirService(FHIRService fhirService) {
        this.fhirService = fhirService;
    }
}

