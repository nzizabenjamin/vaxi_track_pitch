package com.finalprojectgroupae.immunization.data.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.finalprojectgroupae.immunization.data.database.entity.CarePlanEntity;

import java.util.List;

/**
 * Data Access Object for CarePlan operations.
 */
@Dao
public interface CarePlanDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertCarePlan(CarePlanEntity carePlan);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertCarePlans(List<CarePlanEntity> carePlans);

    @Update
    void updateCarePlan(CarePlanEntity carePlan);

    @Delete
    void deleteCarePlan(CarePlanEntity carePlan);

    @Query("SELECT * FROM care_plans")
    List<CarePlanEntity> getAllCarePlans();

    @Query("SELECT * FROM care_plans WHERE carePlanId = :carePlanId LIMIT 1")
    CarePlanEntity getCarePlanById(String carePlanId);

    @Query("SELECT * FROM care_plans WHERE patientId = :patientId LIMIT 1")
    CarePlanEntity getCarePlanByPatientId(String patientId);

    @Query("SELECT * FROM care_plans WHERE status = :status")
    List<CarePlanEntity> getCarePlansByStatus(String status);

    @Query("SELECT * FROM care_plans WHERE synced = 0")
    List<CarePlanEntity> getUnsyncedCarePlans();

    @Query("UPDATE care_plans SET synced = 1, fhirCarePlanId = :fhirId WHERE carePlanId = :carePlanId")
    void markCarePlanAsSynced(String carePlanId, String fhirId);
}

