package com.finalprojectgroupae.immunization.data.manager;

import com.finalprojectgroupae.immunization.data.model.CarePlan;
import com.finalprojectgroupae.immunization.data.model.Immunization;
import com.finalprojectgroupae.immunization.data.model.Notification;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.data.model.VaccineDose;
import com.finalprojectgroupae.immunization.data.service.AppointmentService;
import com.finalprojectgroupae.immunization.data.service.CarePlanService;
import com.finalprojectgroupae.immunization.data.service.FHIRService;
import com.finalprojectgroupae.immunization.data.service.ImmunizationService;
import com.finalprojectgroupae.immunization.data.service.NotificationService;
import com.finalprojectgroupae.immunization.data.util.VaccineDataInitializer;

import java.util.List;

/**
 * Main manager class that coordinates all services
 * Provides a unified interface for the immunization tracking system
 * Implements the workflow from the class diagram:
 * 1. On patient registration -> generateCarePlan()
 * 2. CarePlan creates ScheduledDoses from VaccineDose templates
 * 3. Each ScheduledDose calculates due date: birthDate + ageInMonths
 * 4. Notifications auto-scheduled using reminderDaysBefore
 */
public class VaxiTrackManager {
    private CarePlanService carePlanService;
    private NotificationService notificationService;
    private ImmunizationService immunizationService;
    private AppointmentService appointmentService;
    private FHIRService fhirService;
    private List<VaccineDose> vaccineDoses;

    public VaxiTrackManager() {
        // Initialize services
        this.fhirService = new FHIRService();
        this.carePlanService = new CarePlanService();
        this.notificationService = new NotificationService();
        this.immunizationService = new ImmunizationService(fhirService);
        this.appointmentService = new AppointmentService(fhirService);

        // Initialize vaccine dose templates
        this.vaccineDoses = VaccineDataInitializer.initializeVaccineDoses();
        this.carePlanService.setVaccineDoseTemplates(vaccineDoses);
    }

    /**
     * Registers a new patient and generates their care plan
     * This is the main entry point as per class diagram
     * 
     * @param patient Patient to register
     * @return Generated care plan
     */
    public CarePlan registerPatient(Patient patient) {
        if (patient == null) {
            return null;
        }

        // Generate care plan with scheduled doses
        CarePlan carePlan = carePlanService.generateCarePlan(patient, vaccineDoses);

        // Schedule notifications for all scheduled doses
        if (carePlan != null) {
            scheduleNotificationsForCarePlan(carePlan, patient);
        }

        // Sync to FHIR server
        if (fhirService != null) {
            fhirService.createOrUpdatePatient(patient);
            fhirService.createOrUpdateCarePlan(carePlan);
        }

        return carePlan;
    }

    /**
     * Schedules notifications for all doses in a care plan
     */
    private void scheduleNotificationsForCarePlan(CarePlan carePlan, Patient patient) {
        List<ScheduledDose> scheduledDoses = carePlan.getScheduledDoses();
        
        for (ScheduledDose scheduledDose : scheduledDoses) {
            // Find the corresponding vaccine dose template
            VaccineDose vaccineDose = findVaccineDose(scheduledDose.getDoseId());
            
            if (vaccineDose != null) {
                // Schedule notifications
                List<Notification> notifications = notificationService.scheduleNotificationsForDose(
                    scheduledDose, vaccineDose, patient
                );

                // Log notifications to FHIR
                for (Notification notification : notifications) {
                    fhirService.logCommunication(
                        patient.getGuardianId(),
                        notification.getMessage(),
                        notification.getType().toString()
                    );
                }
            }
        }
    }

    /**
     * Records an immunization and updates the care plan
     */
    public Immunization recordImmunization(String patientId, String scheduledDoseId,
                                          String vaccineCode, String lotNumber,
                                          String administeredBy) {
        // Record immunization
        Immunization immunization = immunizationService.recordImmunization(
            patientId, scheduledDoseId, vaccineCode, lotNumber, administeredBy
        );

        return immunization;
    }

    /**
     * Gets care plan for a patient
     */
    public CarePlan getCarePlan(String patientId) {
        // Try to fetch from FHIR first
        if (fhirService != null) {
            CarePlan carePlan = fhirService.fetchCarePlan(patientId);
            if (carePlan != null) {
                return carePlan;
            }
        }
        return null;
    }

    /**
     * Gets all scheduled doses for a patient
     */
    public List<ScheduledDose> getScheduledDoses(String patientId) {
        CarePlan carePlan = getCarePlan(patientId);
        if (carePlan != null) {
            return carePlan.getScheduledDoses();
        }
        return null;
    }

    /**
     * Gets pending (due/overdue) doses for a patient
     */
    public List<ScheduledDose> getPendingDoses(String patientId) {
        CarePlan carePlan = getCarePlan(patientId);
        if (carePlan != null) {
            return carePlan.getPendingDoses();
        }
        return null;
    }

    /**
     * Finds a vaccine dose by ID
     */
    private VaccineDose findVaccineDose(String doseId) {
        for (VaccineDose dose : vaccineDoses) {
            if (dose.getDoseId().equals(doseId)) {
                return dose;
            }
        }
        return null;
    }

    /**
     * Syncs all local data to FHIR server
     * Used for offline support
     */
    public void syncToFHIR() {
        if (fhirService != null) {
            fhirService.syncToFHIR();
        }
    }

    // Getters for services (for advanced usage)
    public CarePlanService getCarePlanService() {
        return carePlanService;
    }

    public NotificationService getNotificationService() {
        return notificationService;
    }

    public ImmunizationService getImmunizationService() {
        return immunizationService;
    }

    public AppointmentService getAppointmentService() {
        return appointmentService;
    }

    public FHIRService getFhirService() {
        return fhirService;
    }
}

