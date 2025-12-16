package com.finalprojectgroupae.immunization.data.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.finalprojectgroupae.immunization.data.database.entity.ImmunizationEntity;

import java.util.List;

@Dao
public interface ImmunizationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertImmunization(ImmunizationEntity immunization);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertImmunizations(List<ImmunizationEntity> immunizations);

    @Update
    void updateImmunization(ImmunizationEntity immunization);

    @Delete
    void deleteImmunization(ImmunizationEntity immunization);

    @Query("SELECT * FROM immunizations ORDER BY administeredOn DESC")
    List<ImmunizationEntity> getAllImmunizations();

    @Query("SELECT * FROM immunizations WHERE id = :id LIMIT 1")
    ImmunizationEntity getImmunizationById(String id);

    @Query("SELECT * FROM immunizations WHERE childId = :childId ORDER BY administeredOn DESC")
    List<ImmunizationEntity> getImmunizationsByChildId(String childId);

    @Query("SELECT * FROM immunizations WHERE synced = 0")
    List<ImmunizationEntity> getUnsyncedImmunizations();

    @Query("UPDATE immunizations SET synced = 1, fhirImmunizationId = :fhirId WHERE id = :immunizationId")
    void markImmunizationAsSynced(String immunizationId, String fhirId);

    @Query("DELETE FROM immunizations WHERE id = :id")
    void deleteImmunizationById(String id);
}



