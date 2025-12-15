package com.finalprojectgroupae.immunization.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

import java.util.Date;

/**
 * Room entity for Immunization
 */
@Entity(
    tableName = "immunizations",
    foreignKeys = {
        @ForeignKey(
            entity = PatientEntity.class,
            parentColumns = "patientId",
            childColumns = "patientId",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = ScheduledDoseEntity.class,
            parentColumns = "scheduledDoseId",
            childColumns = "scheduledDoseId",
            onDelete = ForeignKey.SET_NULL
        )
    }
)
public class ImmunizationEntity {
    @PrimaryKey
    public String immunizationId;
    
    public String patientId;         // Foreign key to Patient
    public String scheduledDoseId;   // Foreign key to ScheduledDose (nullable)
    public String vaccineCode;       // CVX code
    public Date administeredDate;
    public String lotNumber;
    public String administeredBy;    // CHW ID

    public ImmunizationEntity() {
    }

    public ImmunizationEntity(String immunizationId, String patientId, String scheduledDoseId,
                             String vaccineCode, Date administeredDate, String lotNumber,
                             String administeredBy) {
        this.immunizationId = immunizationId;
        this.patientId = patientId;
        this.scheduledDoseId = scheduledDoseId;
        this.vaccineCode = vaccineCode;
        this.administeredDate = administeredDate;
        this.lotNumber = lotNumber;
        this.administeredBy = administeredBy;
    }
}

