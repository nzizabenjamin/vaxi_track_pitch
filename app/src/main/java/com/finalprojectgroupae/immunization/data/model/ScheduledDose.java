package com.finalprojectgroupae.immunization.data.model;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Patient-specific scheduled vaccine based on birth date
 * Represents a single dose that has been scheduled for a patient
 */
public class ScheduledDose {
    private String scheduledDoseId;
    private String carePlanId;  // Reference to CarePlan
    private String doseId;      // Reference to VaccineDose template
    private String patientId;    // Reference to Patient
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
     * Schedules reminders for this dose
     */
    public void scheduleReminders(List<Date> reminderDates) {
        // This would typically interact with a notification service
        // For now, we just store the reminder dates
        if (reminderDates != null) {
            this.remindersSent.addAll(reminderDates);
        }
    }

    /**
     * Marks this dose as completed
     */
    public void markCompleted() {
        this.status = DoseStatus.COMPLETED;
        this.completedDate = new Date();
    }

    /**
     * Checks if the dose is overdue
     */
    public boolean isOverdue() {
        if (status == DoseStatus.COMPLETED || status == DoseStatus.CANCELLED) {
            return false;
        }
        
        Date now = new Date();
        return scheduledDate != null && scheduledDate.before(now);
    }

    /**
     * Gets the next reminder date
     */
    public Date getNextReminderDate() {
        if (remindersSent == null || remindersSent.isEmpty()) {
            return scheduledDate;
        }
        
        // Return the most recent reminder date
        return remindersSent.get(remindersSent.size() - 1);
    }

    /**
     * Updates status based on current date
     */
    public void updateStatus() {
        if (status == DoseStatus.COMPLETED || status == DoseStatus.CANCELLED) {
            return;
        }
        
        Date now = new Date();
        if (scheduledDate == null) {
            return;
        }
        
        Calendar cal = Calendar.getInstance();
        cal.setTime(scheduledDate);
        cal.add(Calendar.DAY_OF_MONTH, -1);
        Date dayBefore = cal.getTime();
        
        if (now.after(scheduledDate)) {
            this.status = DoseStatus.OVERDUE;
        } else if (now.after(dayBefore) && now.before(scheduledDate)) {
            this.status = DoseStatus.DUE;
        } else {
            this.status = DoseStatus.SCHEDULED;
        }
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

