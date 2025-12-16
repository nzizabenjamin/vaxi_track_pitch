package com.finalprojectgroupae.immunization.data.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.UUID;

/**
 * Entity representing a Care Plan for a patient.
 * Each patient has exactly one care plan that tracks their vaccination schedule.
 */
@Entity(
    tableName = "care_plans",
    foreignKeys = @ForeignKey(
        entity = ChildEntity.class,
        parentColumns = "id",
        childColumns = "patientId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("patientId")}
)
public class CarePlanEntity {
    @PrimaryKey
    @NonNull
    public String carePlanId;
    
    public String patientId; // Foreign key to ChildEntity
    public String status; // active, completed, cancelled, etc.
    public String planDefinitionId; // Reference to the plan definition/protocol
    public String nextDueVaccine; // Next vaccine due
    public long nextDueDate; // Unix timestamp for next due date
    public String notes; // Additional notes about the care plan
    public String fhirCarePlanId; // FHIR CarePlan resource ID
    public long createdAt;
    public long updatedAt;
    public boolean synced;

    public CarePlanEntity() {
        this.carePlanId = UUID.randomUUID().toString();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.synced = false;
        this.status = "active";
    }

    /**
     * Alternative constructor for creating CarePlanEntity with specific ID.
     * Marked with @Ignore so Room uses the no-arg constructor.
     */
    @Ignore
    public CarePlanEntity(@NonNull String carePlanId, String patientId) {
        this.carePlanId = carePlanId;
        this.patientId = patientId;
        this.status = "active";
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.synced = false;
    }
}

