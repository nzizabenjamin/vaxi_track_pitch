package com.finalprojectgroupae.immunization.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.finalprojectgroupae.immunization.data.local.entity.ImmunizationEntity;

import java.util.Date;
import java.util.List;

@Dao
public interface ImmunizationDao {
    @Query("SELECT * FROM immunizations")
    List<ImmunizationEntity> getAll();

    @Query("SELECT * FROM immunizations WHERE immunizationId = :immunizationId")
    ImmunizationEntity getById(String immunizationId);

    @Query("SELECT * FROM immunizations WHERE patientId = :patientId ORDER BY administeredDate DESC")
    List<ImmunizationEntity> getByPatient(String patientId);

    @Query("SELECT * FROM immunizations WHERE scheduledDoseId = :scheduledDoseId")
    ImmunizationEntity getByScheduledDose(String scheduledDoseId);

    @Query("SELECT * FROM immunizations WHERE vaccineCode = :vaccineCode")
    List<ImmunizationEntity> getByVaccineCode(String vaccineCode);

    @Query("SELECT * FROM immunizations WHERE administeredDate BETWEEN :startDate AND :endDate")
    List<ImmunizationEntity> getByDateRange(Date startDate, Date endDate);

    @Insert
    void insert(ImmunizationEntity immunization);

    @Insert
    void insertAll(List<ImmunizationEntity> immunizations);

    @Update
    void update(ImmunizationEntity immunization);

    @Delete
    void delete(ImmunizationEntity immunization);
}

