package com.finalprojectgroupae.immunization.data.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "children")
public class ChildEntity {
    @PrimaryKey
    @NonNull
    public String id;
    
    public String name;
    public String caregiver;
    public String village;
    public String dueVaccine;
    public String dueDate;
    public String status;
    public int months;
    public int statusColorRes;
    public String birthDate;
    public String locationCode;
    public String fhirPatientId; // FHIR Patient resource ID
    public String photoPath; // Path to child's photo in photos folder
    public long createdAt;
    public long updatedAt;
    public boolean synced; // Whether synced to FHIR server

    public ChildEntity(@NonNull String id, String name, String caregiver, String village) {
        this.id = id;
        this.name = name;
        this.caregiver = caregiver;
        this.village = village;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.synced = false;
    }
}



