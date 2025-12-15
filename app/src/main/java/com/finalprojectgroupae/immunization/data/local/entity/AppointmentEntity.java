package com.finalprojectgroupae.immunization.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

import java.util.Date;

/**
 * Room entity for Appointment
 */
@Entity(
    tableName = "appointments",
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
public class AppointmentEntity {
    @PrimaryKey
    public String appointmentId;
    
    public String patientId;         // Foreign key to Patient
    public String scheduledDoseId;   // Foreign key to ScheduledDose (nullable)
    public Date appointmentDate;
    public String status;

    public AppointmentEntity() {
    }

    public AppointmentEntity(String appointmentId, String patientId, String scheduledDoseId,
                            Date appointmentDate, String status) {
        this.appointmentId = appointmentId;
        this.patientId = patientId;
        this.scheduledDoseId = scheduledDoseId;
        this.appointmentDate = appointmentDate;
        this.status = status;
    }
}

