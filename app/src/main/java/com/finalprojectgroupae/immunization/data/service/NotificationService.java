package com.finalprojectgroupae.immunization.data.service;

import com.finalprojectgroupae.immunization.data.model.Guardian;
import com.finalprojectgroupae.immunization.data.model.Notification;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.data.model.VaccineDose;
import com.finalprojectgroupae.immunization.data.model.enums.NotificationStatus;
import com.finalprojectgroupae.immunization.data.model.enums.NotificationType;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Service for managing notifications and reminders
 * Notifications are sent to Guardians (not directly to patients)
 */
public class NotificationService {
    private List<NotificationType> preferredChannels;

    public NotificationService() {
        this.preferredChannels = new ArrayList<>();
        // Default channels
        preferredChannels.add(NotificationType.SMS);
        preferredChannels.add(NotificationType.IN_APP);
    }

    /**
     * Schedules notifications for a scheduled dose
     * Notifications are sent to the guardian
     * 
     * @param scheduledDose The scheduled dose to create notifications for
     * @param vaccineDose The vaccine dose template with reminder days
     * @param patient The patient (to get guardian info)
     * @param guardian The guardian who will receive notifications
     * @return List of scheduled notifications
     */
    public List<Notification> scheduleNotificationsForDose(ScheduledDose scheduledDose,
                                                          VaccineDose vaccineDose,
                                                          Patient patient,
                                                          Guardian guardian) {
        List<Notification> notifications = new ArrayList<>();

        if (scheduledDose == null || vaccineDose == null || patient == null || guardian == null) {
            return notifications;
        }

        Date dueDate = scheduledDose.getScheduledDate();
        if (dueDate == null) {
            return notifications;
        }

        // Get reminder dates from vaccine dose
        List<Date> reminderDates = vaccineDose.getReminderDates(dueDate);

        // Create notifications for each reminder date and each preferred channel
        for (Date reminderDate : reminderDates) {
            for (NotificationType channel : preferredChannels) {
                String notificationId = UUID.randomUUID().toString();
                String message = buildReminderMessage(patient, vaccineDose, dueDate, reminderDate);

                Notification notification = Notification.scheduleNotification(
                    notificationId,
                    scheduledDose.getScheduledDoseId(),
                    guardian.getGuardianId(), // Recipient is guardian
                    channel,
                    message,
                    reminderDate
                );

                notifications.add(notification);
            }
        }

        // Schedule overdue escalation reminders if needed
        if (scheduledDose.isOverdue()) {
            List<Notification> overdueNotifications = scheduleOverdueReminders(
                scheduledDose, vaccineDose, patient, guardian
            );
            notifications.addAll(overdueNotifications);
        }

        return notifications;
    }

    /**
     * Legacy method for backward compatibility (uses patient's guardianId)
     * @deprecated Use scheduleNotificationsForDose with Guardian parameter
     */
    @Deprecated
    public List<Notification> scheduleNotificationsForDose(ScheduledDose scheduledDose,
                                                          VaccineDose vaccineDose,
                                                          Patient patient) {
        // This method is kept for backward compatibility but should not be used
        // In a real scenario, we would fetch the guardian here
        return new ArrayList<>();
    }

    /**
     * Schedules overdue escalation reminders
     * As per class diagram: 1, 3, 7, 14 days after due date
     */
    private List<Notification> scheduleOverdueReminders(ScheduledDose scheduledDose,
                                                       VaccineDose vaccineDose,
                                                       Patient patient,
                                                       Guardian guardian) {
        List<Notification> notifications = new ArrayList<>();
        Date dueDate = scheduledDose.getScheduledDate();
        if (dueDate == null) {
            return notifications;
        }

        // Overdue escalation days: 1, 3, 7, 14 days after due date
        int[] overdueDays = {1, 3, 7, 14};
        Date now = new Date();
        Calendar cal = Calendar.getInstance();

        for (int days : overdueDays) {
            cal.setTime(dueDate);
            cal.add(Calendar.DAY_OF_MONTH, days);
            Date escalationDate = cal.getTime();

            // Only schedule if escalation date hasn't passed
            if (escalationDate.after(now) || escalationDate.equals(now)) {
                for (NotificationType channel : preferredChannels) {
                    String notificationId = UUID.randomUUID().toString();
                    String message = buildOverdueMessage(patient, vaccineDose, dueDate, days);

                    Notification notification = Notification.scheduleNotification(
                        notificationId,
                        scheduledDose.getScheduledDoseId(),
                        guardian.getGuardianId(),
                        channel,
                        message,
                        escalationDate
                    );

                    notifications.add(notification);
                }
            }
        }

        return notifications;
    }

    /**
     * Builds reminder message for a scheduled dose
     */
    private String buildReminderMessage(Patient patient, VaccineDose vaccineDose,
                                       Date dueDate, Date reminderDate) {
        long daysUntil = (dueDate.getTime() - reminderDate.getTime()) / (1000 * 60 * 60 * 24);
        String daysText = daysUntil == 1 ? "day" : "days";
        
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        return String.format(
            "Reminder: %s is due for %s in %d %s (Due: %s)",
            patient.getFullName(),
            vaccineDose.getDoseId(), // Could be enhanced to get vaccine name
            daysUntil,
            daysText,
            sdf.format(dueDate)
        );
    }

    /**
     * Builds overdue message
     */
    private String buildOverdueMessage(Patient patient, VaccineDose vaccineDose,
                                      Date dueDate, int daysOverdue) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        return String.format(
            "URGENT: %s is %d days overdue for %s (Was due: %s). Please schedule immediately.",
            patient.getFullName(),
            daysOverdue,
            vaccineDose.getDoseId(),
            sdf.format(dueDate)
        );
    }

    /**
     * Sends a notification
     */
    public void sendNotification(Notification notification) {
        if (notification == null) {
            return;
        }

        if (notification.isDue() && notification.getStatus() == NotificationStatus.PENDING) {
            notification.sendNotification();
            // In a real implementation, this would call:
            // - SMS service for SMS type
            // - Email service for EMAIL type
            // - Push notification service for PUSH type
            // - WhatsApp API for WHATSAPP type
            // - In-app notification manager for IN_APP type
        }
    }

    /**
     * Updates the notification status
     */
    public void updateNotificationStatus(Notification notification, NotificationStatus status) {
        if (notification != null) {
            notification.updateStatus(status);
        }
    }

    /**
     * Sets preferred notification channels
     */
    public void setPreferredChannels(List<NotificationType> channels) {
        this.preferredChannels = channels != null ? channels : new ArrayList<>();
    }

    /**
     * Gets preferred notification channels
     */
    public List<NotificationType> getPreferredChannels() {
        return preferredChannels;
    }
}

