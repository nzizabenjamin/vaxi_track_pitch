package com.finalprojectgroupae.immunization.data.local.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.finalprojectgroupae.immunization.data.local.entity.NotificationEntity;
import com.finalprojectgroupae.immunization.data.model.NotificationStatus;
import com.finalprojectgroupae.immunization.data.model.NotificationType;

import java.util.Date;
import java.util.List;

@Dao
public interface NotificationDao {
    @Query("SELECT * FROM notifications")
    List<NotificationEntity> getAll();

    @Query("SELECT * FROM notifications WHERE notificationId = :notificationId")
    NotificationEntity getById(String notificationId);

    @Query("SELECT * FROM notifications WHERE scheduledDoseId = :scheduledDoseId")
    List<NotificationEntity> getByScheduledDose(String scheduledDoseId);

    @Query("SELECT * FROM notifications WHERE recipientId = :recipientId ORDER BY scheduledDate DESC")
    List<NotificationEntity> getByRecipient(String recipientId);

    @Query("SELECT * FROM notifications WHERE status = :status")
    List<NotificationEntity> getByStatus(NotificationStatus status);

    @Query("SELECT * FROM notifications WHERE type = :type")
    List<NotificationEntity> getByType(NotificationType type);

    @Query("SELECT * FROM notifications WHERE scheduledDate <= :date AND status = 'PENDING'")
    List<NotificationEntity> getPendingNotifications(Date date);

    @Insert
    void insert(NotificationEntity notification);

    @Insert
    void insertAll(List<NotificationEntity> notifications);

    @Update
    void update(NotificationEntity notification);

    @Delete
    void delete(NotificationEntity notification);
}

