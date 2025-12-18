package com.finalprojectgroupae.immunization.data.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.UUID;

@Entity(
    tableName = "reminders",
    foreignKeys = @ForeignKey(
        entity = ChildEntity.class,
        parentColumns = "id",
        childColumns = "childId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("childId")}
)
public class ReminderEntity {
    @PrimaryKey
    @NonNull
    public String id;
    
    public String childId; // Foreign key to ChildEntity
    public String channel; // "SMS", "Push", "WhatsApp", "USSD"
    public String recipient;
    public String recipientId; // Parent/Guardian username for targeting
    public String message;
    public String status; // "scheduled", "sent", "acknowledged", "failed"
    public int channelColorRes;
    public long scheduledAt;
    public long sentAt;
    public String fhirCommunicationId; // FHIR Communication resource ID
    public long createdAt;
    public long updatedAt;
    public boolean synced;

    public ReminderEntity() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.synced = false;
        this.status = "scheduled";
    }
}



