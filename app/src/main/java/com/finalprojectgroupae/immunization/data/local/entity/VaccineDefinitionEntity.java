package com.finalprojectgroupae.immunization.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Room entity for VaccineDefinition
 */
@Entity(tableName = "vaccine_definitions")
public class VaccineDefinitionEntity {
    @PrimaryKey
    public String vaccineDefId;
    
    public String vaccineName;
    public String vaccineCode;  // CVX code
    public String description;
    public String manufacturer;
    public boolean isActive;

    public VaccineDefinitionEntity() {
    }

    public VaccineDefinitionEntity(String vaccineDefId, String vaccineName, String vaccineCode,
                                  String description, String manufacturer, boolean isActive) {
        this.vaccineDefId = vaccineDefId;
        this.vaccineName = vaccineName;
        this.vaccineCode = vaccineCode;
        this.description = description;
        this.manufacturer = manufacturer;
        this.isActive = isActive;
    }
}

