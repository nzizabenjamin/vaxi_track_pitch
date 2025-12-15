package com.finalprojectgroupae.immunization.data.model;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Template for each dose (e.g., Penta-1, Penta-2, Penta-3)
 * Defines the schedule and requirements for a specific dose of a vaccine
 */
public class VaccineDose {
    private String doseId;
    private String vaccineDefId;
    private int doseNumber;
    private int ageInMonths;
    private int minIntervalDays;  // Minimum days after previous dose
    private List<Integer> reminderDaysBefore;  // e.g., [7, 3, 1] days before
    private boolean isRequired;

    public VaccineDose() {
        this.reminderDaysBefore = new ArrayList<>();
    }

    public VaccineDose(String doseId, String vaccineDefId, int doseNumber, int ageInMonths,
                      int minIntervalDays, List<Integer> reminderDaysBefore, boolean isRequired) {
        this.doseId = doseId;
        this.vaccineDefId = vaccineDefId;
        this.doseNumber = doseNumber;
        this.ageInMonths = ageInMonths;
        this.minIntervalDays = minIntervalDays;
        this.reminderDaysBefore = reminderDaysBefore != null ? reminderDaysBefore : new ArrayList<>();
        this.isRequired = isRequired;
    }

    /**
     * Defines a new vaccine dose
     */
    public static VaccineDose defineDose(String doseId, String vaccineDefId, int doseNumber,
                                         int ageInMonths, int minIntervalDays,
                                         List<Integer> reminderDaysBefore, boolean isRequired) {
        return new VaccineDose(doseId, vaccineDefId, doseNumber, ageInMonths,
                              minIntervalDays, reminderDaysBefore, isRequired);
    }

    /**
     * Calculates the due date based on birth date
     * @param birthDate The patient's birth date
     * @return The calculated due date for this dose
     */
    public Date calculateDueDate(Date birthDate) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(birthDate);
        cal.add(Calendar.MONTH, ageInMonths);
        return cal.getTime();
    }

    /**
     * Gets list of reminder dates before the due date
     * @param dueDate The due date for the dose
     * @return List of reminder dates
     */
    public List<Date> getReminderDates(Date dueDate) {
        List<Date> reminderDates = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        cal.setTime(dueDate);

        for (Integer daysBefore : reminderDaysBefore) {
            Calendar reminderCal = Calendar.getInstance();
            reminderCal.setTime(dueDate);
            reminderCal.add(Calendar.DAY_OF_MONTH, -daysBefore);
            reminderDates.add(reminderCal.getTime());
        }

        return reminderDates;
    }

    // Getters and Setters
    public String getDoseId() {
        return doseId;
    }

    public void setDoseId(String doseId) {
        this.doseId = doseId;
    }

    public String getVaccineDefId() {
        return vaccineDefId;
    }

    public void setVaccineDefId(String vaccineDefId) {
        this.vaccineDefId = vaccineDefId;
    }

    public int getDoseNumber() {
        return doseNumber;
    }

    public void setDoseNumber(int doseNumber) {
        this.doseNumber = doseNumber;
    }

    public int getAgeInMonths() {
        return ageInMonths;
    }

    public void setAgeInMonths(int ageInMonths) {
        this.ageInMonths = ageInMonths;
    }

    public int getMinIntervalDays() {
        return minIntervalDays;
    }

    public void setMinIntervalDays(int minIntervalDays) {
        this.minIntervalDays = minIntervalDays;
    }

    public List<Integer> getReminderDaysBefore() {
        return reminderDaysBefore;
    }

    public void setReminderDaysBefore(List<Integer> reminderDaysBefore) {
        this.reminderDaysBefore = reminderDaysBefore;
    }

    public boolean isRequired() {
        return isRequired;
    }

    public void setRequired(boolean required) {
        isRequired = required;
    }
}

