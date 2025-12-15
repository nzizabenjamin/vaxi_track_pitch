package com.finalprojectgroupae.immunization.data.manager;

import android.content.Context;

import com.finalprojectgroupae.immunization.data.database.VaxiTrackRepository;
import com.finalprojectgroupae.immunization.data.model.CarePlan;
import com.finalprojectgroupae.immunization.data.model.Immunization;
import com.finalprojectgroupae.immunization.data.model.Notification;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.data.model.VaccineDefinition;
import com.finalprojectgroupae.immunization.data.model.VaccineDose;
import com.finalprojectgroupae.immunization.data.service.AppointmentService;
import com.finalprojectgroupae.immunization.data.service.CarePlanService;
import com.finalprojectgroupae.immunization.data.service.FHIRService;
import com.finalprojectgroupae.immunization.data.service.ImmunizationService;
import com.finalprojectgroupae.immunization.data.service.NotificationService;
import com.finalprojectgroupae.immunization.data.util.VaccineDataInitializer;

import java.util.ArrayList;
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
    private final VaxiTrackRepository repository;
    private final CarePlanService carePlanService;
    private final NotificationService notificationService;
    private final ImmunizationService immunizationService;
    private final AppointmentService appointmentService;
    private final FHIRService fhirService;
    private List<VaccineDose> vaccineDoses; // Renamed for clarity - these are templates

    public VaxiTrackManager(Context context) {
        // Initialize repository and services
        this.repository = new VaxiTrackRepository(context);
        this.fhirService = new FHIRService(); // FHIR service is separate for now
        this.carePlanService = new CarePlanService();
        this.notificationService = new NotificationService();
        this.immunizationService = new ImmunizationService(fhirService);
        this.appointmentService = new AppointmentService(fhirService);

        // Initialize vaccine dose templates from data initializer and save to repo if not already there
        this.vaccineDoses = repository.getAllVaccineDoses();
        if (this.vaccineDoses.isEmpty()) {
            this.vaccineDoses = VaccineDataInitializer.initializeVaccineDoses();
            for (VaccineDose dose : this.vaccineDoses) {
                repository.addVaccineDose(dose);
            }
        }
        this.carePlanService.setVaccineDoseTemplates(this.vaccineDoses);

        // Ensure Vaccine Definitions are in the repository
        List<VaccineDefinition> vaccineDefinitions = repository.getAllVaccineDefinitions();
        if (vaccineDefinitions.isEmpty()) {
            List<VaccineDefinition> initialDefinitions = VaccineDataInitializer.initializeVaccineDefinitions();
            for (VaccineDefinition def : initialDefinitions) {
                repository.addVaccineDefinition(def);
            }
        }

        // Pass repository to services for local persistence
        // For now, services are using FHIRService directly, but ideally should use repository for local operations
        // This will be a future enhancement if offline functionality becomes more robust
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

        // Save patient to local repository
        repository.addPatient(patient);

        // Generate care plan with scheduled doses
        CarePlan carePlan = carePlanService.generateCarePlan(patient, vaccineDoses);
        if (carePlan != null) {
            repository.addCarePlan(carePlan);
            for (ScheduledDose dose : carePlan.getScheduledDoses()) {
                repository.addScheduledDose(dose);
            }
            scheduleNotificationsForCarePlan(carePlan, patient);
        }

        // Sync to FHIR server
        if (fhirService != null) {
            fhirService.createOrUpdatePatient(patient);
            if (carePlan != null) {
                fhirService.createOrUpdateCarePlan(carePlan);
            }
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

                // Save notifications to local repository and log to FHIR
                for (Notification notification : notifications) {
                    repository.addNotification(notification);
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

        // Update scheduled dose status in repository
        ScheduledDose scheduledDose = repository.getScheduledDose(scheduledDoseId);
        if (scheduledDose != null) {
            scheduledDose.markCompleted();
            repository.addScheduledDose(scheduledDose); // Update existing one
        }

        // Save immunization to local repository
        repository.addImmunization(immunization);

        return immunization;
    }

    /**
     * Gets care plan for a patient
     */
    public CarePlan getCarePlan(String patientId) {
        // Try to fetch from local repository first
        CarePlan carePlan = repository.getCarePlanByPatientId(patientId);
        if (carePlan != null) {
            return carePlan;
        }
        // Fallback to FHIR if not found locally (or for initial sync)
        if (fhirService != null) {
            return fhirService.fetchCarePlan(patientId);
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
        return new ArrayList<>(); // Return empty list instead of null
    }

    /**
     * Gets pending (due/overdue) doses for a patient
     */
    public List<ScheduledDose> getPendingDoses(String patientId) {
        CarePlan carePlan = getCarePlan(patientId);
        if (carePlan != null) {
            return carePlan.getPendingDoses();
        }
        return new ArrayList<>(); // Return empty list instead of null
    }

    /**
     * Gets all patients from the repository
     */
    public List<Patient> getAllPatients() {
        return repository.getAllPatients();
    }

    /**
     * Finds a vaccine dose by ID
     */
    private VaccineDose findVaccineDose(String doseId) {
        // First, check in the in-memory list (initialized from repository)
        for (VaccineDose dose : vaccineDoses) {
            if (dose.getDoseId().equals(doseId)) {
                return dose;
            }
        }
        // If not found, try fetching from the repository directly
        return repository.getVaccineDose(doseId);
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

    // Getters for services and repository (for advanced usage or direct UI interaction)
    public VaxiTrackRepository getRepository() {
        return repository;
    }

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


