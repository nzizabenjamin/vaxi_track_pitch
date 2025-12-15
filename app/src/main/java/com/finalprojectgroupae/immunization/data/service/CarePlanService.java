package com.finalprojectgroupae.immunization.data.service;

import com.finalprojectgroupae.immunization.data.model.CarePlan;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.data.model.VaccineDose;
import com.finalprojectgroupae.immunization.data.model.enums.DoseStatus;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Service for managing care plans and generating scheduled doses
 * Implements the logic from the class diagram: On patient registration -> generateCarePlan()
 */
public class CarePlanService {
    private List<VaccineDose> vaccineDoseTemplates;

    public CarePlanService() {
        this.vaccineDoseTemplates = new ArrayList<>();
    }

    /**
     * Generates a care plan for a patient based on their birth date
     * Creates ScheduledDoses from VaccineDose templates
     * 
     * @param patient The patient to generate care plan for
     * @param availableDoses List of available vaccine doses (templates)
     * @return Generated CarePlan with scheduled doses
     */
    public CarePlan generateCarePlan(Patient patient, List<VaccineDose> availableDoses) {
        if (patient == null || patient.getDateOfBirth() == null) {
            return null;
        }

        // Create care plan
        String carePlanId = UUID.randomUUID().toString();
        CarePlan carePlan = CarePlan.generateCarePlan(carePlanId, patient.getPatientId());

        // Generate scheduled doses from templates
        List<ScheduledDose> scheduledDoses = new ArrayList<>();
        Date birthDate = patient.getDateOfBirth();

        for (VaccineDose doseTemplate : availableDoses) {
            // Calculate due date: birthDate + ageInMonths
            Date scheduledDate = doseTemplate.calculateDueDate(birthDate);
            
            // Create scheduled dose
            String scheduledDoseId = UUID.randomUUID().toString();
            ScheduledDose scheduledDose = new ScheduledDose(
                scheduledDoseId,
                carePlanId,
                doseTemplate.getDoseId(),
                patient.getPatientId(),
                scheduledDate,
                DoseStatus.SCHEDULED
            );

            // Update status based on current date
            scheduledDose.updateStatus();

            // Schedule reminders
            scheduledDose.scheduleReminders(doseTemplate.getReminderDaysBefore());

            scheduledDoses.add(scheduledDose);
        }

        // Add all scheduled doses to care plan
        for (ScheduledDose dose : scheduledDoses) {
            carePlan.addScheduledDose(dose);
        }

        return carePlan;
    }

    /**
     * Updates a care plan when patient information changes
     */
    public CarePlan updateCarePlan(CarePlan carePlan, Patient updatedPatient, List<VaccineDose> availableDoses) {
        if (carePlan == null || updatedPatient == null) {
            return carePlan;
        }

        // Regenerate scheduled doses with new birth date
        Date birthDate = updatedPatient.getDateOfBirth();
        List<ScheduledDose> newScheduledDoses = new ArrayList<>();

        for (VaccineDose doseTemplate : availableDoses) {
            Date scheduledDate = doseTemplate.calculateDueDate(birthDate);
            
            String scheduledDoseId = UUID.randomUUID().toString();
            ScheduledDose scheduledDose = new ScheduledDose(
                scheduledDoseId,
                carePlan.getCarePlanId(),
                doseTemplate.getDoseId(),
                updatedPatient.getPatientId(),
                scheduledDate,
                DoseStatus.SCHEDULED
            );

            scheduledDose.updateStatus();
            scheduledDose.scheduleReminders(doseTemplate.getReminderDaysBefore());
            newScheduledDoses.add(scheduledDose);
        }

        // Replace scheduled doses
        carePlan.setScheduledDoses(newScheduledDoses);
        carePlan.updateCarePlan();

        return carePlan;
    }

    /**
     * Gets all scheduled doses for a care plan
     */
    public List<ScheduledDose> getScheduledDoses(CarePlan carePlan) {
        if (carePlan == null) {
            return new ArrayList<>();
        }
        return carePlan.getScheduledDoses();
    }

    /**
     * Marks a care plan as completed
     */
    public void markCarePlanCompleted(CarePlan carePlan) {
        if (carePlan != null) {
            carePlan.markCompleted();
        }
    }

    /**
     * Sets the vaccine dose templates
     */
    public void setVaccineDoseTemplates(List<VaccineDose> templates) {
        this.vaccineDoseTemplates = templates;
    }

    /**
     * Gets the vaccine dose templates
     */
    public List<VaccineDose> getVaccineDoseTemplates() {
        return vaccineDoseTemplates;
    }
}

