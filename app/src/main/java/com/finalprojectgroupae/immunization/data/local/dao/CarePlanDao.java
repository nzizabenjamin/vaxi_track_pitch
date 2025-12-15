package com.finalprojectgroupae.immunization.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.finalprojectgroupae.immunization.data.local.entity.CarePlanEntity;

import java.util.List;

@Dao
public interface CarePlanDao {
    @Query("SELECT * FROM care_plans")
    List<CarePlanEntity> getAll();

    @Query("SELECT * FROM care_plans WHERE carePlanId = :carePlanId")
    CarePlanEntity getById(String carePlanId);

    @Query("SELECT * FROM care_plans WHERE patientId = :patientId")
    CarePlanEntity getByPatient(String patientId);

    @Insert
    void insert(CarePlanEntity carePlan);

    @Update
    void update(CarePlanEntity carePlan);

    @Delete
    void delete(CarePlanEntity carePlan);
}

