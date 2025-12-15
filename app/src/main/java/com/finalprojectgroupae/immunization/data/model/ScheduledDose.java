package com.finalprojectgroupae.immunization.data.model;

import com.finalprojectgroupae.immunization.data.model.enums.DoseStatus;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Patient-specific scheduled vaccine based on birth date
 * Created from VaccineDose template for a specific patient
 */
public class ScheduledDose {
    private String scheduledDoseId;
    private String carePlanId;
    private String doseId;  // Reference to VaccineDose
    private String patientId;
    private Date scheduledDate;
    private DoseStatus status;
    private List<Date> remindersSent;
    private Date completedDate;

    public ScheduledDose() {
        this.remindersSent = new ArrayList<>();
        this.status = DoseStatus.SCHEDULED;
    }

    public ScheduledDose(String scheduledDoseId, String carePlanId, String doseId, String patientId,
                       Date scheduledDate, DoseStatus status) {
        this.scheduledDoseId = scheduledDoseId;
        this.carePlanId = carePlanId;
        this.doseId = doseId;
        this.patientId = patientId;
        this.scheduledDate = scheduledDate;
        this.status = status;
        this.remindersSent = new ArrayList<>();
    }

    /**
     * Schedules reminders for this dose based on reminderDaysBefore from VaccineDose
     */
    public void scheduleReminders(List<Integer> reminderDaysBefore) {
        if (reminderDaysBefore == null || scheduledDate == null) {
            return;
        }

        Calendar cal = Calendar.getInstance();
        for (Integer daysBefore : reminderDaysBefore) {
            cal.setTime(scheduledDate);
            cal.add(Calendar.DAY_OF_MONTH, -daysBefore);
            // Reminders will be scheduled by NotificationService
        }
    }

    /**
     * Marks this scheduled dose as completed
     */
    public void markCompleted() {
        this.status = DoseStatus.COMPLETED;
        this.completedDate = new Date();
    }

    /**
     * Checks if the dose is overdue
     * @return true if scheduled date has passed and status is not COMPLETED
     */
    public boolean isOverdue() {
        if (scheduledDate == null || status == DoseStatus.COMPLETED || status == DoseStatus.CANCELLED) {
            return false;
        }

        Date now = new Date();
        return scheduledDate.before(now) && (status == DoseStatus.SCHEDULED || status == DoseStatus.DUE);
    }

    /**
     * Gets the next reminder date based on reminder days before
     * @param reminderDaysBefore List of days before scheduled date for reminders
     * @return Next reminder date or null if all reminders have passed
     */
    public Date getNextReminderDate(List<Integer> reminderDaysBefore) {
        if (reminderDaysBefore == null || scheduledDate == null) {
            return null;
        }

        Date now = new Date();
        Calendar cal = Calendar.getInstance();

        for (Integer daysBefore : reminderDaysBefore) {
            cal.setTime(scheduledDate);
            cal.add(Calendar.DAY_OF_MONTH, -daysBefore);
            Date reminderDate = cal.getTime();

            if (reminderDate.after(now) || reminderDate.equals(now)) {
                // Check if this reminder has already been sent
                boolean alreadySent = false;
                for (Date sentDate : remindersSent) {
                    Calendar sentCal = Calendar.getInstance();
                    sentCal.setTime(sentDate);
                    if (sentCal.get(Calendar.YEAR) == cal.get(Calendar.YEAR) &&
                        sentCal.get(Calendar.DAY_OF_YEAR) == cal.get(Calendar.DAY_OF_YEAR)) {
                        alreadySent = true;
                        break;
                    }
                }
                if (!alreadySent) {
                    return reminderDate;
                }
            }
        }

        return null;
    }

    /**
     * Updates status based on current date
     */
    public void updateStatus() {
        if (status == DoseStatus.COMPLETED || status == DoseStatus.CANCELLED) {
            return;
        }

        Date now = new Date();
        if (scheduledDate != null) {
            if (scheduledDate.before(now)) {
                this.status = DoseStatus.OVERDUE;
            } else if (scheduledDate.equals(now) || 
                      (scheduledDate.getTime() - now.getTime()) <= 86400000) { // Within 24 hours
                this.status = DoseStatus.DUE;
            } else {
                this.status = DoseStatus.SCHEDULED;
            }
        }
    }

    /**
     * Records that a reminder was sent
     */
    public void recordReminderSent(Date reminderDate) {
        if (remindersSent == null) {
            remindersSent = new ArrayList<>();
        }
        remindersSent.add(reminderDate);
    }

    // Getters and Setters
    public String getScheduledDoseId() {
        return scheduledDoseId;
    }

    public void setScheduledDoseId(String scheduledDoseId) {
        this.scheduledDoseId = scheduledDoseId;
    }

    public String getCarePlanId() {
        return carePlanId;
    }

    public void setCarePlanId(String carePlanId) {
        this.carePlanId = carePlanId;
    }

    public String getDoseId() {
        return doseId;
    }

    public void setDoseId(String doseId) {
        this.doseId = doseId;
    }

    public String getPatientId() {
        return patientId;
    }

    public void setPatientId(String patientId) {
        this.patientId = patientId;
    }

    public Date getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(Date scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public DoseStatus getStatus() {
        return status;
    }

    public void setStatus(DoseStatus status) {
        this.status = status;
    }

    public List<Date> getRemindersSent() {
        return remindersSent;
    }

    public void setRemindersSent(List<Date> remindersSent) {
        this.remindersSent = remindersSent;
    }

    public Date getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(Date completedDate) {
        this.completedDate = completedDate;
    }
}

