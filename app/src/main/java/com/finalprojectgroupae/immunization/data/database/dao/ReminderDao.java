package com.finalprojectgroupae.immunization.data.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.finalprojectgroupae.immunization.data.database.entity.ReminderEntity;

import java.util.List;

@Dao
public interface ReminderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertReminder(ReminderEntity reminder);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertReminders(List<ReminderEntity> reminders);

    @Update
    void updateReminder(ReminderEntity reminder);

    @Delete
    void deleteReminder(ReminderEntity reminder);

    @Query("SELECT * FROM reminders ORDER BY scheduledAt ASC")
    List<ReminderEntity> getAllReminders();

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    ReminderEntity getReminderById(String id);

    @Query("SELECT * FROM reminders WHERE childId = :childId ORDER BY scheduledAt ASC")
    List<ReminderEntity> getRemindersByChildId(String childId);

    @Query("SELECT * FROM reminders WHERE recipientId = :recipientId ORDER BY scheduledAt DESC")
    List<ReminderEntity> getRemindersByRecipientId(String recipientId);

    @Query("SELECT * FROM reminders WHERE status = :status ORDER BY scheduledAt ASC")
    List<ReminderEntity> getRemindersByStatus(String status);

    @Query("SELECT * FROM reminders WHERE synced = 0")
    List<ReminderEntity> getUnsyncedReminders();

    @Query("UPDATE reminders SET synced = 1, fhirCommunicationId = :fhirId, status = :status WHERE id = :reminderId")
    void markReminderAsSynced(String reminderId, String fhirId, String status);

    @Query("DELETE FROM reminders WHERE id = :id")
    void deleteReminderById(String id);
}



