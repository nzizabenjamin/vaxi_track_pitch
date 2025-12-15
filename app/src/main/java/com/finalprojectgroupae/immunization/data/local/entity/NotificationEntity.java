package com.finalprojectgroupae.immunization.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.finalprojectgroupae.immunization.data.local.Converters;
import com.finalprojectgroupae.immunization.data.model.NotificationStatus;
import com.finalprojectgroupae.immunization.data.model.NotificationType;

import java.util.Date;

/**
 * Room entity for Notification
 */
@Entity(
    tableName = "notifications",
    foreignKeys = @ForeignKey(
        entity = ScheduledDoseEntity.class,
        parentColumns = "scheduledDoseId",
        childColumns = "scheduledDoseId",
        onDelete = ForeignKey.CASCADE
    )
)
@TypeConverters({Converters.class})
public class NotificationEntity {
    @PrimaryKey
    public String notificationId;
    
    public String scheduledDoseId;  // Foreign key to ScheduledDose
    public String recipientId;       // Guardian ID
    public NotificationType type;
    public String message;
    public Date scheduledDate;
    public Date sentDate;
    public NotificationStatus status;

    public NotificationEntity() {
    }

    public NotificationEntity(String notificationId, String scheduledDoseId, String recipientId,
                             NotificationType type, String message, Date scheduledDate,
                             Date sentDate, NotificationStatus status) {
        this.notificationId = notificationId;
        this.scheduledDoseId = scheduledDoseId;
        this.recipientId = recipientId;
        this.type = type;
        this.message = message;
        this.scheduledDate = scheduledDate;
        this.sentDate = sentDate;
        this.status = status;
    }
}

