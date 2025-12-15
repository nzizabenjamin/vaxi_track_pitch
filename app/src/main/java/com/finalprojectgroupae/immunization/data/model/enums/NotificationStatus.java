package com.finalprojectgroupae.immunization.data.model.enums;

/**
 * Enum representing the status of a notification
 */
public enum NotificationStatus {
    PENDING,    // Notification is scheduled but not sent
    SENT,       // Notification has been sent
    DELIVERED,  // Notification has been delivered
    FAILED,     // Notification failed to send
    CANCELLED   // Notification was cancelled
}

