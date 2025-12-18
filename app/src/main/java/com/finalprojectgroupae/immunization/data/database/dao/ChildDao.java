package com.finalprojectgroupae.immunization.data.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;

import java.util.List;

@Dao
public interface ChildDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertChild(ChildEntity child);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertChildren(List<ChildEntity> children);

    @Update
    void updateChild(ChildEntity child);

    @Delete
    void deleteChild(ChildEntity child);

    @Query("SELECT * FROM children ORDER BY createdAt DESC")
    List<ChildEntity> getAllChildren();
    
    @Query("SELECT * FROM children ORDER BY dueDate ASC")
    List<ChildEntity> getAllChildrenByDueDate();
    
    @Query("SELECT * FROM children WHERE name LIKE '%' || :query || '%' OR village LIKE '%' || :query || '%' OR caregiver LIKE '%' || :query || '%' ORDER BY createdAt DESC")
    List<ChildEntity> searchChildren(String query);

    @Query("SELECT * FROM children WHERE id = :id LIMIT 1")
    ChildEntity getChildById(String id);

    @Query("SELECT * FROM children WHERE status = :status ORDER BY dueDate ASC")
    List<ChildEntity> getChildrenByStatus(String status);

    @Query("SELECT * FROM children WHERE village = :village ORDER BY dueDate ASC")
    List<ChildEntity> getChildrenByVillage(String village);

    @Query("SELECT * FROM children WHERE synced = 0")
    List<ChildEntity> getUnsyncedChildren();

    @Query("UPDATE children SET synced = 1, fhirPatientId = :fhirId WHERE id = :childId")
    void markChildAsSynced(String childId, String fhirId);

    @Query("DELETE FROM children WHERE id = :id")
    void deleteChildById(String id);
    
    @Query("SELECT * FROM children WHERE guardianId = :guardianId ORDER BY name ASC")
    List<ChildEntity> getChildrenByGuardianId(String guardianId);
    
    @Query("SELECT * FROM children WHERE guardianId = :guardianId LIMIT 1")
    ChildEntity getChildByGuardianId(String guardianId);
}



