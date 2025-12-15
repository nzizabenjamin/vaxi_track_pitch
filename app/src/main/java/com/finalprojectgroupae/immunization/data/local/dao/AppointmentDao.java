package com.finalprojectgroupae.immunization.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.finalprojectgroupae.immunization.data.local.entity.AppointmentEntity;

import java.util.Date;
import java.util.List;

@Dao
public interface AppointmentDao {
    @Query("SELECT * FROM appointments")
    List<AppointmentEntity> getAll();

    @Query("SELECT * FROM appointments WHERE appointmentId = :appointmentId")
    AppointmentEntity getById(String appointmentId);

    @Query("SELECT * FROM appointments WHERE patientId = :patientId ORDER BY appointmentDate")
    List<AppointmentEntity> getByPatient(String patientId);

    @Query("SELECT * FROM appointments WHERE scheduledDoseId = :scheduledDoseId")
    AppointmentEntity getByScheduledDose(String scheduledDoseId);

    @Query("SELECT * FROM appointments WHERE appointmentDate >= :date AND status != 'CANCELLED' ORDER BY appointmentDate")
    List<AppointmentEntity> getUpcoming(Date date);

    @Insert
    void insert(AppointmentEntity appointment);

    @Update
    void update(AppointmentEntity appointment);

    @Delete
    void delete(AppointmentEntity appointment);
}

