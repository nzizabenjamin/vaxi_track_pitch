package com.finalprojectgroupae.immunization.data.service;

import com.finalprojectgroupae.immunization.data.model.CarePlan;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.data.model.VaccineDose;
import com.finalprojectgroupae.immunization.data.model.enums.DoseStatus;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Service for generating care plans and scheduled doses
 */
public class CarePlanService {
    private List<VaccineDose> vaccineDoseTemplates;

    public CarePlanService() {
        this.vaccineDoseTemplates = new ArrayList<>();
    }

    /**
     * Sets the vaccine dose templates to use for generating care plans
     */
    public void setVaccineDoseTemplates(List<VaccineDose> templates) {
        this.vaccineDoseTemplates = templates != null ? templates : new ArrayList<>();
    }

    /**
     * Generates a care plan for a patient based on their birth date
     * Creates scheduled doses for all applicable vaccines
     */
    public CarePlan generateCarePlan(Patient patient, List<VaccineDose> vaccineDoses) {
        if (patient == null || patient.getDateOfBirth() == null) {
            return null;
        }

        // Use provided vaccine doses or templates
        List<VaccineDose> dosesToUse = vaccineDoses != null && !vaccineDoses.isEmpty() 
            ? vaccineDoses 
            : this.vaccineDoseTemplates;

        if (dosesToUse.isEmpty()) {
            return null;
        }

        // Create care plan
        String carePlanId = UUID.randomUUID().toString();
        CarePlan carePlan = CarePlan.generateCarePlan(carePlanId, patient.getPatientId());

        // Calculate patient's age in months
        int ageInMonths = patient.getAgeInMonths();
        Date birthDate = patient.getDateOfBirth();

        // Generate scheduled doses for applicable vaccines
        List<ScheduledDose> scheduledDoses = new ArrayList<>();
        for (VaccineDose vaccineDose : dosesToUse) {
            // Only schedule doses that are applicable based on age
            if (vaccineDose.getAgeInMonths() <= ageInMonths + 12) { // Schedule up to 12 months ahead
                Date dueDate = vaccineDose.calculateDueDate(birthDate);
                
                // Only schedule if due date is in the future or recent past (within 1 month)
                Date now = new Date();
                Calendar cal = Calendar.getInstance();
                cal.setTime(now);
                cal.add(Calendar.MONTH, -1);
                Date oneMonthAgo = cal.getTime();

                if (dueDate.after(oneMonthAgo) || dueDate.equals(oneMonthAgo)) {
                    String scheduledDoseId = UUID.randomUUID().toString();
                    ScheduledDose scheduledDose = new ScheduledDose(
                        scheduledDoseId,
                        carePlanId,
                        vaccineDose.getDoseId(),
                        patient.getPatientId(),
                        dueDate,
                        DoseStatus.SCHEDULED
                    );

                    // Update status based on due date
                    scheduledDose.updateStatus();
                    scheduledDoses.add(scheduledDose);
                }
            }
        }

        // Add scheduled doses to care plan
        for (ScheduledDose dose : scheduledDoses) {
            carePlan.addScheduledDose(dose);
        }

        return carePlan;
    }

    /**
     * Updates a care plan with new scheduled doses if needed
     */
    public void updateCarePlan(CarePlan carePlan, Patient patient, List<VaccineDose> vaccineDoses) {
        if (carePlan == null || patient == null) {
            return;
        }

        // Check if any new doses need to be added
        List<VaccineDose> dosesToUse = vaccineDoses != null && !vaccineDoses.isEmpty() 
            ? vaccineDoses 
            : this.vaccineDoseTemplates;

        int ageInMonths = patient.getAgeInMonths();
        Date birthDate = patient.getDateOfBirth();

        for (VaccineDose vaccineDose : dosesToUse) {
            // Check if this dose is already scheduled
            boolean alreadyScheduled = false;
            for (ScheduledDose scheduledDose : carePlan.getScheduledDoses()) {
                if (scheduledDose.getDoseId().equals(vaccineDose.getDoseId())) {
                    alreadyScheduled = true;
                    break;
                }
            }

            // Schedule if not already scheduled and applicable
            if (!alreadyScheduled && vaccineDose.getAgeInMonths() <= ageInMonths + 12) {
                Date dueDate = vaccineDose.calculateDueDate(birthDate);
                Date now = new Date();
                Calendar cal = Calendar.getInstance();
                cal.setTime(now);
                cal.add(Calendar.MONTH, -1);
                Date oneMonthAgo = cal.getTime();

                if (dueDate.after(oneMonthAgo) || dueDate.equals(oneMonthAgo)) {
                    String scheduledDoseId = UUID.randomUUID().toString();
                    ScheduledDose scheduledDose = new ScheduledDose(
                        scheduledDoseId,
                        carePlan.getCarePlanId(),
                        vaccineDose.getDoseId(),
                        patient.getPatientId(),
                        dueDate,
                        DoseStatus.SCHEDULED
                    );
                    scheduledDose.updateStatus();
                    carePlan.addScheduledDose(scheduledDose);
                }
            }
        }

        carePlan.updateCarePlan();
    }
}

