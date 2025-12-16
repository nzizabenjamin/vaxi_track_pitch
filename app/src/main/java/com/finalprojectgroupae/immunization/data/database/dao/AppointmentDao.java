package com.finalprojectgroupae.immunization.data.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.finalprojectgroupae.immunization.data.database.entity.AppointmentEntity;

import java.util.List;

@Dao
public interface AppointmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAppointment(AppointmentEntity appointment);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAppointments(List<AppointmentEntity> appointments);

    @Update
    void updateAppointment(AppointmentEntity appointment);

    @Delete
    void deleteAppointment(AppointmentEntity appointment);

    @Query("SELECT * FROM appointments ORDER BY dateTime ASC")
    List<AppointmentEntity> getAllAppointments();

    @Query("SELECT * FROM appointments WHERE id = :id LIMIT 1")
    AppointmentEntity getAppointmentById(String id);

    @Query("SELECT * FROM appointments WHERE childId = :childId ORDER BY dateTime ASC")
    List<AppointmentEntity> getAppointmentsByChildId(String childId);

    @Query("SELECT * FROM appointments WHERE dateTime >= :startTime AND dateTime <= :endTime ORDER BY dateTime ASC")
    List<AppointmentEntity> getAppointmentsByDateRange(long startTime, long endTime);

    @Query("SELECT * FROM appointments WHERE synced = 0")
    List<AppointmentEntity> getUnsyncedAppointments();

    @Query("UPDATE appointments SET synced = 1, fhirAppointmentId = :fhirId WHERE id = :appointmentId")
    void markAppointmentAsSynced(String appointmentId, String fhirId);

    @Query("DELETE FROM appointments WHERE id = :id")
    void deleteAppointmentById(String id);
}



