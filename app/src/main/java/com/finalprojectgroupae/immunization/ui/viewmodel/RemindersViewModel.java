package com.finalprojectgroupae.immunization.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.local.entities.NotificationEntity;
import com.finalprojectgroupae.immunization.data.model.Reminder;
import com.finalprojectgroupae.immunization.data.repository.NotificationRepository;
import com.finalprojectgroupae.immunization.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class RemindersViewModel extends AndroidViewModel {

    private final NotificationRepository notificationRepository;
    private final MutableLiveData<List<Reminder>> reminders = new MutableLiveData<>(new ArrayList<>());

    public RemindersViewModel(@NonNull Application application) {
        super(application);
        notificationRepository = new NotificationRepository(application);
        
        loadReminders();
    }

    private void loadReminders() {
        // Get pending notifications using LiveData
        // Note: observeForever is called from ViewModel constructor which runs on main thread
        notificationRepository.getNotificationsByStatus("pending").observeForever(notifications -> {
            if (notifications != null && !notifications.isEmpty()) {
                List<Reminder> reminderList = new ArrayList<>();
                for (NotificationEntity notification : notifications) {
                    String recipient = notification.getRecipientPhone() != null ? 
                            notification.getRecipientPhone() : "Unknown";
                    String dateStr = notification.getScheduledSendDate() != null ? 
                            DateUtils.formatForDisplay(notification.getScheduledSendDate()) : "Unknown";
                    
                    Reminder reminder = new Reminder(
                            notification.getType() != null ? notification.getType().toUpperCase() : "SMS",
                            recipient,
                            notification.getMessage() != null ? notification.getMessage() : "Reminder",
                            notification.getStatus() != null ? notification.getStatus() : "pending",
                            getChannelColor(notification.getType())
                    );
                    reminderList.add(reminder);
                }
                reminders.postValue(reminderList);
            } else {
                reminders.postValue(new ArrayList<>());
            }
        });
    }

    private int getChannelColor(String type) {
        if (type == null) return R.color.colorPrimary;
        switch (type.toLowerCase()) {
            case "sms":
                return android.R.color.holo_blue_dark;
            case "push":
                return android.R.color.holo_green_dark;
            case "whatsapp":
                return android.R.color.holo_green_light;
            default:
                return R.color.colorPrimary;
        }
    }

    public LiveData<List<Reminder>> getReminders() {
        return reminders;
    }

    public void refresh() {
        loadReminders();
    }
}

