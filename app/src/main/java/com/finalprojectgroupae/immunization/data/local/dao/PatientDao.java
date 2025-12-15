package com.finalprojectgroupae.immunization.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.finalprojectgroupae.immunization.data.local.entity.PatientEntity;

import java.util.List;

@Dao
public interface PatientDao {
    @Query("SELECT * FROM patients")
    List<PatientEntity> getAll();

    @Query("SELECT * FROM patients WHERE patientId = :patientId")
    PatientEntity getById(String patientId);

    @Query("SELECT * FROM patients WHERE guardianId = :guardianId")
    List<PatientEntity> getByGuardian(String guardianId);

    @Insert
    void insert(PatientEntity patient);

    @Insert
    void insertAll(List<PatientEntity> patients);

    @Update
    void update(PatientEntity patient);

    @Delete
    void delete(PatientEntity patient);

    @Query("DELETE FROM patients WHERE patientId = :patientId")
    void deleteById(String patientId);
}

