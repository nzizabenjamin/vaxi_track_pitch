package com.finalprojectgroupae.immunization.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.PrimaryKey;

import java.util.List;

/**
 * Room entity for VaccineDose
 */
@Entity(
    tableName = "vaccine_doses",
    foreignKeys = @ForeignKey(
        entity = VaccineDefinitionEntity.class,
        parentColumns = "vaccineDefId",
        childColumns = "vaccineDefId",
        onDelete = ForeignKey.CASCADE
    )
)
public class VaccineDoseEntity {
    @PrimaryKey
    public String doseId;
    
    public String vaccineDefId;  // Foreign key to VaccineDefinition
    public int doseNumber;
    public int ageInMonths;
    public int minIntervalDays;
    public String reminderDaysBefore;  // Stored as comma-separated string, converted by TypeConverter
    public boolean isRequired;

    public VaccineDoseEntity() {
    }

    public VaccineDoseEntity(String doseId, String vaccineDefId, int doseNumber, int ageInMonths,
                            int minIntervalDays, String reminderDaysBefore, boolean isRequired) {
        this.doseId = doseId;
        this.vaccineDefId = vaccineDefId;
        this.doseNumber = doseNumber;
        this.ageInMonths = ageInMonths;
        this.minIntervalDays = minIntervalDays;
        this.reminderDaysBefore = reminderDaysBefore;
        this.isRequired = isRequired;
    }
}

