package com.finalprojectgroupae.immunization.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

import java.util.Date;

/**
 * Room entity for CarePlan
 */
@Entity(
    tableName = "care_plans",
    foreignKeys = @ForeignKey(
        entity = PatientEntity.class,
        parentColumns = "patientId",
        childColumns = "patientId",
        onDelete = ForeignKey.CASCADE
    )
)
public class CarePlanEntity {
    @PrimaryKey
    public String carePlanId;
    
    public String patientId;  // Foreign key to Patient
    public String status;
    public Date createdDate;
    public Date updatedDate;

    public CarePlanEntity() {
    }

    public CarePlanEntity(String carePlanId, String patientId, String status, Date createdDate, Date updatedDate) {
        this.carePlanId = carePlanId;
        this.patientId = patientId;
        this.status = status;
        this.createdDate = createdDate;
        this.updatedDate = updatedDate;
    }
}

