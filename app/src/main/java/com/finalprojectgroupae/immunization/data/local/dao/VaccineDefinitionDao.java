package com.finalprojectgroupae.immunization.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.finalprojectgroupae.immunization.data.local.entity.VaccineDefinitionEntity;

import java.util.List;

@Dao
public interface VaccineDefinitionDao {
    @Query("SELECT * FROM vaccine_definitions")
    List<VaccineDefinitionEntity> getAll();

    @Query("SELECT * FROM vaccine_definitions WHERE isActive = 1")
    List<VaccineDefinitionEntity> getActive();

    @Query("SELECT * FROM vaccine_definitions WHERE vaccineDefId = :vaccineDefId")
    VaccineDefinitionEntity getById(String vaccineDefId);

    @Query("SELECT * FROM vaccine_definitions WHERE vaccineCode = :vaccineCode")
    VaccineDefinitionEntity getByCode(String vaccineCode);

    @Insert
    void insert(VaccineDefinitionEntity vaccine);

    @Insert
    void insertAll(List<VaccineDefinitionEntity> vaccines);

    @Update
    void update(VaccineDefinitionEntity vaccine);

    @Delete
    void delete(VaccineDefinitionEntity vaccine);
}

