package com.finalprojectgroupae.immunization.data.local.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.Date;

/**
 * Room entity for Patient
 */
@Entity(tableName = "patients")
public class PatientEntity {
    @PrimaryKey
    public String patientId;
    
    public String firstName;
    public String lastName;
    public Date dateOfBirth;
    public String guardianId;

    public PatientEntity() {
    }

    public PatientEntity(String patientId, String firstName, String lastName, Date dateOfBirth, String guardianId) {
        this.patientId = patientId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.guardianId = guardianId;
    }
}

