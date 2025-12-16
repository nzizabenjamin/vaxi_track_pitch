package com.finalprojectgroupae.immunization.data.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.UUID;

@Entity(
    tableName = "appointments",
    foreignKeys = @ForeignKey(
        entity = ChildEntity.class,
        parentColumns = "id",
        childColumns = "childId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("childId")}
)
public class AppointmentEntity {
    @PrimaryKey
    @NonNull
    public String id;
    
    public String childId; // Foreign key to ChildEntity
    public String title;
    public String location;
    public long dateTime; // Unix timestamp
    public String mode; // "Outreach team", "Facility visit", "Logistics"
    public int modeColorRes;
    public String fhirAppointmentId; // FHIR Appointment resource ID
    public String status; // "scheduled", "completed", "cancelled"
    public long createdAt;
    public long updatedAt;
    public boolean synced;

    public AppointmentEntity() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.synced = false;
        this.status = "scheduled";
    }
}



