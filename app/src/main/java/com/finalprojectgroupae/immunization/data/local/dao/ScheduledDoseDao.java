package com.finalprojectgroupae.immunization.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.finalprojectgroupae.immunization.data.local.entity.ScheduledDoseEntity;
import com.finalprojectgroupae.immunization.data.model.DoseStatus;

import java.util.Date;
import java.util.List;

@Dao
public interface ScheduledDoseDao {
    @Query("SELECT * FROM scheduled_doses")
    List<ScheduledDoseEntity> getAll();

    @Query("SELECT * FROM scheduled_doses WHERE scheduledDoseId = :scheduledDoseId")
    ScheduledDoseEntity getById(String scheduledDoseId);

    @Query("SELECT * FROM scheduled_doses WHERE patientId = :patientId ORDER BY scheduledDate")
    List<ScheduledDoseEntity> getByPatient(String patientId);

    @Query("SELECT * FROM scheduled_doses WHERE carePlanId = :carePlanId ORDER BY scheduledDate")
    List<ScheduledDoseEntity> getByCarePlan(String carePlanId);

    @Query("SELECT * FROM scheduled_doses WHERE status = :status")
    List<ScheduledDoseEntity> getByStatus(DoseStatus status);

    @Query("SELECT * FROM scheduled_doses WHERE scheduledDate <= :date AND status != 'COMPLETED'")
    List<ScheduledDoseEntity> getOverdue(Date date);

    @Insert
    void insert(ScheduledDoseEntity scheduledDose);

    @Insert
    void insertAll(List<ScheduledDoseEntity> scheduledDoses);

    @Update
    void update(ScheduledDoseEntity scheduledDose);

    @Delete
    void delete(ScheduledDoseEntity scheduledDose);
}

