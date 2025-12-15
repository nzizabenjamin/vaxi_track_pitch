package com.finalprojectgroupae.immunization.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.finalprojectgroupae.immunization.data.local.Converters;
import com.finalprojectgroupae.immunization.data.model.DoseStatus;

import java.util.Date;

/**
 * Room entity for ScheduledDose
 */
@Entity(
    tableName = "scheduled_doses",
    foreignKeys = {
        @ForeignKey(
            entity = CarePlanEntity.class,
            parentColumns = "carePlanId",
            childColumns = "carePlanId",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = VaccineDoseEntity.class,
            parentColumns = "doseId",
            childColumns = "doseId",
            onDelete = ForeignKey.CASCADE
        ),
        @ForeignKey(
            entity = PatientEntity.class,
            parentColumns = "patientId",
            childColumns = "patientId",
            onDelete = ForeignKey.CASCADE
        )
    }
)
@TypeConverters({Converters.class})
public class ScheduledDoseEntity {
    @PrimaryKey
    public String scheduledDoseId;
    
    public String carePlanId;  // Foreign key to CarePlan
    public String doseId;      // Foreign key to VaccineDose
    public String patientId;   // Foreign key to Patient
    public Date scheduledDate;
    public DoseStatus status;
    public String remindersSent;  // Stored as comma-separated timestamps, converted by TypeConverter
    public Date completedDate;

    public ScheduledDoseEntity() {
    }

    public ScheduledDoseEntity(String scheduledDoseId, String carePlanId, String doseId, String patientId,
                              Date scheduledDate, DoseStatus status, String remindersSent, Date completedDate) {
        this.scheduledDoseId = scheduledDoseId;
        this.carePlanId = carePlanId;
        this.doseId = doseId;
        this.patientId = patientId;
        this.scheduledDate = scheduledDate;
        this.status = status;
        this.remindersSent = remindersSent;
        this.completedDate = completedDate;
    }
}

