package com.finalprojectgroupae.immunization.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.finalprojectgroupae.immunization.data.local.entity.VaccineDoseEntity;

import java.util.List;

@Dao
public interface VaccineDoseDao {
    @Query("SELECT * FROM vaccine_doses")
    List<VaccineDoseEntity> getAll();

    @Query("SELECT * FROM vaccine_doses WHERE doseId = :doseId")
    VaccineDoseEntity getById(String doseId);

    @Query("SELECT * FROM vaccine_doses WHERE vaccineDefId = :vaccineDefId ORDER BY doseNumber")
    List<VaccineDoseEntity> getByVaccineDefinition(String vaccineDefId);

    @Insert
    void insert(VaccineDoseEntity dose);

    @Insert
    void insertAll(List<VaccineDoseEntity> doses);

    @Update
    void update(VaccineDoseEntity dose);

    @Delete
    void delete(VaccineDoseEntity dose);
}

