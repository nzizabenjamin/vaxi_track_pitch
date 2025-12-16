package com.finalprojectgroupae.immunization.data.service;

import com.finalprojectgroupae.immunization.data.model.Appointment;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Service for managing appointments
 */
public class AppointmentService {
    private final FHIRService fhirService;

    public AppointmentService(FHIRService fhirService) {
        this.fhirService = fhirService;
    }

    /**
     * Gets all appointments for a patient
     */
    public List<Appointment> getPatientAppointments(String patientId) {
        List<Appointment> appointments = new ArrayList<>();
        
        if (fhirService != null) {
            appointments = fhirService.fetchAppointments(patientId);
        }

        return appointments;
    }

    /**
     * Creates a new appointment
     */
    public Appointment createAppointment(String patientId, String scheduledDoseId, Date appointmentDate) {
        Appointment appointment = Appointment.createAppointment(patientId, scheduledDoseId, appointmentDate);
        
        if (fhirService != null) {
            fhirService.createOrUpdateAppointment(appointment);
        }

        return appointment;
    }
}

