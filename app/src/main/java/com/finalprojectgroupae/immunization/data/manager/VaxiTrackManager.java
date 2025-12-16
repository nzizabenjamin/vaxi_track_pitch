package com.finalprojectgroupae.immunization.data.manager;

import android.content.Context;

import com.finalprojectgroupae.immunization.data.database.VaxiTrackRepository;
import com.finalprojectgroupae.immunization.data.model.CarePlan;
import com.finalprojectgroupae.immunization.data.model.Guardian;
import com.finalprojectgroupae.immunization.data.model.Immunization;
import com.finalprojectgroupae.immunization.data.model.Notification;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.data.model.User;
import com.finalprojectgroupae.immunization.data.model.VaccineDefinition;
import com.finalprojectgroupae.immunization.data.model.VaccineDose;
import com.finalprojectgroupae.immunization.data.model.enums.UserRole;
import com.finalprojectgroupae.immunization.data.service.AppointmentService;
import com.finalprojectgroupae.immunization.data.service.CarePlanService;
import com.finalprojectgroupae.immunization.data.service.FHIRService;
import com.finalprojectgroupae.immunization.data.service.ImmunizationService;
import com.finalprojectgroupae.immunization.data.service.NotificationService;
import com.finalprojectgroupae.immunization.data.service.UserService;
import com.finalprojectgroupae.immunization.data.util.VaccineDataInitializer;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Main manager class that coordinates all services
 * Implements hierarchical business logic:
 * - Super Admin creates CHW
 * - CHW creates Parent (Guardian) and Child (Patient)
 * - Child must be assigned to Guardian when created
 */
public class VaxiTrackManager {
    private final VaxiTrackRepository repository;
    private final CarePlanService carePlanService;
    private final NotificationService notificationService;
    private final ImmunizationService immunizationService;
    private final AppointmentService appointmentService;
    private final FHIRService fhirService;
    private final UserService userService;
    private List<VaccineDose> vaccineDoses;

    public VaxiTrackManager(Context context) {
        // Initialize repository and services
        this.repository = new VaxiTrackRepository(context);
        this.fhirService = new FHIRService();
        this.carePlanService = new CarePlanService();
        this.notificationService = new NotificationService();
        this.immunizationService = new ImmunizationService(fhirService);
        this.appointmentService = new AppointmentService(fhirService);
        this.userService = new UserService(repository);

        // Initialize vaccine dose templates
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
    }

    //region User Management (Hierarchical)

    /**
     * Creates a CHW user (only Super Admin can do this)
     */
    public User createCHW(String superAdminUserId, String username, String password,
                          String firstName, String lastName, String email, String phoneNumber) {
        return userService.createCHW(superAdminUserId, username, password, firstName, lastName, email, phoneNumber);
    }

    /**
     * Creates a Parent user and Guardian (only CHW can do this)
     */
    public Guardian createParent(String chwUserId, String username, String password,
                                String firstName, String lastName, String email,
                                String phoneNumber, String address, String relationship) {
        return userService.createParent(chwUserId, username, password, firstName, lastName,
                                       email, phoneNumber, address, relationship);
    }

    /**
     * Authenticates a user
     */
    public User authenticate(String username, String password) {
        return userService.authenticate(username, password);
    }

    /**
     * Gets user by ID
     */
    public User getUser(String userId) {
        return userService.getUser(userId);
    }

    /**
     * Gets all CHWs (for Super Admin)
     */
    public List<User> getAllCHWs() {
        return userService.getAllCHWs();
    }

    /**
     * Gets all parents created by a CHW
     */
    public List<Guardian> getParentsByCHW(String chwUserId) {
        return userService.getParentsByCHW(chwUserId);
    }

    //endregion

    //region Patient Management

    /**
     * Registers a new patient (child) - only CHW can do this
     * Child must be assigned to a Guardian
     * 
     * @param chwUserId The CHW creating the patient
     * @param firstName Child's first name
     * @param lastName Child's last name
     * @param dateOfBirth Child's date of birth
     * @param guardianId Guardian ID (must exist)
     * @return Generated CarePlan with scheduled doses
     * @throws IllegalArgumentException if guardian doesn't exist or creator is not CHW
     */
    public CarePlan registerPatient(String chwUserId, String firstName, String lastName,
                                    Date dateOfBirth, String guardianId) {
        // Verify creator is CHW
        User creator = repository.getUser(chwUserId);
        if (creator == null || creator.getRole() != UserRole.CHW) {
            throw new IllegalArgumentException("Only CHW can register patients");
        }

        // Verify guardian exists
        Guardian guardian = repository.getGuardian(guardianId);
        if (guardian == null) {
            throw new IllegalArgumentException("Guardian does not exist. Please create guardian first.");
        }

        // Create patient
        String patientId = UUID.randomUUID().toString();
        Patient patient = Patient.registerPatient(patientId, firstName, lastName, dateOfBirth, guardianId, chwUserId);
        repository.addPatient(patient);

        // Generate care plan with scheduled doses
        CarePlan carePlan = carePlanService.generateCarePlan(patient, vaccineDoses);
        if (carePlan != null) {
            repository.addCarePlan(carePlan);
            for (ScheduledDose dose : carePlan.getScheduledDoses()) {
                repository.addScheduledDose(dose);
            }
            scheduleNotificationsForCarePlan(carePlan, patient, guardian);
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
     * Notifications are sent to the guardian
     */
    private void scheduleNotificationsForCarePlan(CarePlan carePlan, Patient patient, Guardian guardian) {
        List<ScheduledDose> scheduledDoses = carePlan.getScheduledDoses();
        
        for (ScheduledDose scheduledDose : scheduledDoses) {
            // Find the corresponding vaccine dose template
            VaccineDose vaccineDose = findVaccineDose(scheduledDose.getDoseId());
            
            if (vaccineDose != null) {
                // Schedule notifications - recipient is the guardian
                List<Notification> notifications = notificationService.scheduleNotificationsForDose(
                    scheduledDose, vaccineDose, patient
                );

                // Update notifications to use guardian ID as recipient
                for (Notification notification : notifications) {
                    notification.setRecipientId(guardian.getGuardianId());
                    repository.addNotification(notification);
                    fhirService.logCommunication(
                        guardian.getGuardianId(),
                        notification.getMessage(),
                        notification.getType().toString()
                    );
                }
            }
        }
    }

    /**
     * Records an immunization (only CHW can do this)
     */
    public Immunization recordImmunization(String chwUserId, String patientId, String scheduledDoseId,
                                          String vaccineCode, String lotNumber) {
        // Verify creator is CHW
        User creator = repository.getUser(chwUserId);
        if (creator == null || creator.getRole() != UserRole.CHW) {
            throw new IllegalArgumentException("Only CHW can record immunizations");
        }

        // Record immunization
        Immunization immunization = immunizationService.recordImmunization(
            patientId, scheduledDoseId, vaccineCode, lotNumber, chwUserId
        );

        // Update scheduled dose status
        ScheduledDose scheduledDose = repository.getScheduledDose(scheduledDoseId);
        if (scheduledDose != null) {
            scheduledDose.markCompleted();
            repository.addScheduledDose(scheduledDose);
        }

        // Save immunization to repository
        repository.addImmunization(immunization);

        return immunization;
    }

    /**
     * Gets care plan for a patient
     */
    public CarePlan getCarePlan(String patientId) {
        CarePlan carePlan = repository.getCarePlanByPatientId(patientId);
        if (carePlan != null) {
            return carePlan;
        }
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
        return new ArrayList<>();
    }

    /**
     * Gets pending (due/overdue) doses for a patient
     */
    public List<ScheduledDose> getPendingDoses(String patientId) {
        CarePlan carePlan = getCarePlan(patientId);
        if (carePlan != null) {
            return carePlan.getPendingDoses();
        }
        return new ArrayList<>();
    }

    /**
     * Gets all patients created by a CHW
     */
    public List<Patient> getPatientsByCHW(String chwUserId) {
        return repository.getPatientsByCreatedBy(chwUserId);
    }

    /**
     * Gets all patients for a guardian
     */
    public List<Patient> getPatientsByGuardian(String guardianId) {
        return repository.getPatientsByGuardianId(guardianId);
    }

    /**
     * Gets all patients
     */
    public List<Patient> getAllPatients() {
        return repository.getAllPatients();
    }

    //endregion

    /**
     * Finds a vaccine dose by ID
     */
    private VaccineDose findVaccineDose(String doseId) {
        for (VaccineDose dose : vaccineDoses) {
            if (dose.getDoseId().equals(doseId)) {
                return dose;
            }
        }
        return repository.getVaccineDose(doseId);
    }

    /**
     * Syncs all local data to FHIR server
     */
    public void syncToFHIR() {
        if (fhirService != null) {
            fhirService.syncToFHIR();
        }
    }

    // Getters for services and repository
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

    public UserService getUserService() {
        return userService;
    }
}

