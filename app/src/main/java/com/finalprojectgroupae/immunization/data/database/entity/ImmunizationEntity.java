package com.finalprojectgroupae.immunization.data.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.UUID;

@Entity(
    tableName = "immunizations",
    foreignKeys = @ForeignKey(
        entity = ChildEntity.class,
        parentColumns = "id",
        childColumns = "childId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("childId")}
)
public class ImmunizationEntity {
    @PrimaryKey
    @NonNull
    public String id;
    
    public String childId; // Foreign key to ChildEntity
    public String vaccineCode; // CVX or SNOMED code (format: "VACCINE-DOSE")
    public String vaccineName; // Human-readable name
    public int doseNumber; // Dose number (1, 2, 3, etc.)
    public long administeredOn; // Unix timestamp
    public String dateAdministered; // Date string (yyyy-MM-dd)
    public String status; // "completed", "not-done", "entered-in-error"
    public String lotNumber;
    public boolean adverseEvent;
    public String adverseEventDescription;
    public String fhirImmunizationId; // FHIR Immunization resource ID
    public String fhirImmunizationCode; // FHIR CVX code
    public long createdAt;
    public long updatedAt;
    public boolean synced;

    public ImmunizationEntity() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.synced = false;
        this.adverseEvent = false;
    }
}





