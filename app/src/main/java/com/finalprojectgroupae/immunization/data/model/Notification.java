package com.finalprojectgroupae.immunization.data.model;

import com.finalprojectgroupae.immunization.data.model.enums.NotificationStatus;
import com.finalprojectgroupae.immunization.data.model.enums.NotificationType;

import java.util.Date;

/**
 * Auto-generated reminders for guardians
 * Enhanced version of Reminder with more functionality
 */
public class Notification {
    private String notificationId;
    private String scheduledDoseId;  // Reference to ScheduledDose
    private String recipientId;  // Guardian ID
    private NotificationType type;
    private String message;
    private Date scheduledDate;  // When notification should be sent
    private Date sentDate;  // When notification was actually sent
    private NotificationStatus status;

    public Notification() {
        this.status = NotificationStatus.PENDING;
    }

    public Notification(String notificationId, String scheduledDoseId, String recipientId,
                      NotificationType type, String message, Date scheduledDate) {
        this.notificationId = notificationId;
        this.scheduledDoseId = scheduledDoseId;
        this.recipientId = recipientId;
        this.type = type;
        this.message = message;
        this.scheduledDate = scheduledDate;
        this.status = NotificationStatus.PENDING;
    }

    /**
     * Schedules a new notification
     */
    public static Notification scheduleNotification(String notificationId, String scheduledDoseId,
                                                    String recipientId, NotificationType type,
                                                    String message, Date scheduledDate) {
        return new Notification(notificationId, scheduledDoseId, recipientId, type, message, scheduledDate);
    }

    /**
     * Sends the notification
     * This would typically integrate with SMS, Email, Push, or WhatsApp services
     */
    public void sendNotification() {
        // Implementation would call appropriate notification service based on type
        // This is a placeholder for actual notification sending logic
        this.sentDate = new Date();
        this.status = NotificationStatus.SENT;
    }

    /**
     * Updates the notification status
     */
    public void updateStatus(NotificationStatus newStatus) {
        this.status = newStatus;
        if (newStatus == NotificationStatus.SENT && sentDate == null) {
            this.sentDate = new Date();
        }
    }

    /**
     * Checks if notification is due to be sent
     * @return true if scheduled date has arrived or passed
     */
    public boolean isDue() {
        if (scheduledDate == null) {
            return false;
        }
        Date now = new Date();
        return scheduledDate.before(now) || scheduledDate.equals(now);
    }

    // Getters and Setters
    public String getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(String notificationId) {
        this.notificationId = notificationId;
    }

    public String getScheduledDoseId() {
        return scheduledDoseId;
    }

    public void setScheduledDoseId(String scheduledDoseId) {
        this.scheduledDoseId = scheduledDoseId;
    }

    public String getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(String recipientId) {
        this.recipientId = recipientId;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(Date scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public Date getSentDate() {
        return sentDate;
    }

    public void setSentDate(Date sentDate) {
        this.sentDate = sentDate;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public void setStatus(NotificationStatus status) {
        this.status = status;
    }
}

