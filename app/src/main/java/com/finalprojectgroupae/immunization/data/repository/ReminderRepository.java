package com.finalprojectgroupae.immunization.data.repository;

import android.content.Context;

import com.finalprojectgroupae.immunization.data.api.ApiClient;
import com.finalprojectgroupae.immunization.data.api.FhirApiService;
import com.finalprojectgroupae.immunization.data.api.model.FhirCommunication;
import com.finalprojectgroupae.immunization.data.database.AppDatabase;
import com.finalprojectgroupae.immunization.data.database.dao.ReminderDao;
import com.finalprojectgroupae.immunization.data.database.entity.ReminderEntity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ReminderRepository {
    private final ReminderDao reminderDao;
    private final FhirApiService apiService;
    private final ExecutorService executor;

    public ReminderRepository(Context context) {
        AppDatabase database = AppDatabase.getInstance(context);
        reminderDao = database.reminderDao();
        apiService = ApiClient.getApiService();
        executor = Executors.newFixedThreadPool(2);
    }

    public void getAllReminders(RepositoryCallback<List<ReminderEntity>> callback) {
        executor.execute(() -> {
            try {
                List<ReminderEntity> reminders = reminderDao.getAllReminders();
                if (callback != null) {
                    callback.onSuccess(reminders);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void getRemindersByChildId(String childId, RepositoryCallback<List<ReminderEntity>> callback) {
        executor.execute(() -> {
            try {
                List<ReminderEntity> reminders = reminderDao.getRemindersByChildId(childId);
                if (callback != null) {
                    callback.onSuccess(reminders);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void insertReminder(ReminderEntity reminder, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                reminderDao.insertReminder(reminder);
                syncReminderToFhir(reminder, null);
                if (callback != null) {
                    callback.onSuccess(null);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    /**
     * Synchronous insert for batch operations (call from background thread only)
     */
    public void insertReminderSync(ReminderEntity reminder) {
        reminderDao.insertReminder(reminder);
        syncReminderToFhir(reminder, null);
    }

    public void syncUnsyncedReminders() {
        executor.execute(() -> {
            try {
                List<ReminderEntity> unsynced = reminderDao.getUnsyncedReminders();
                for (ReminderEntity reminder : unsynced) {
                    syncReminderToFhir(reminder, null);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void syncReminderToFhir(ReminderEntity reminder, RepositoryCallback<String> callback) {
        FhirCommunication fhirCommunication = convertToFhirCommunication(reminder);
        
        if (reminder.fhirCommunicationId != null && !reminder.fhirCommunicationId.isEmpty()) {
            // Update existing communication (not standard FHIR, but some servers support it)
            // For now, we'll create new ones
        }
        
        Call<FhirCommunication> call = apiService.createCommunication(fhirCommunication);
        call.enqueue(new Callback<FhirCommunication>() {
            @Override
            public void onResponse(Call<FhirCommunication> call, Response<FhirCommunication> response) {
                if (response.isSuccessful() && response.body() != null) {
                    executor.execute(() -> {
                        reminderDao.markReminderAsSynced(reminder.id, response.body().id, "sent");
                    });
                    if (callback != null) {
                        callback.onSuccess(response.body().id);
                    }
                } else {
                    if (callback != null) {
                        callback.onError(new Exception("Failed to sync: " + response.message()));
                    }
                }
            }

            @Override
            public void onFailure(Call<FhirCommunication> call, Throwable t) {
                if (callback != null) {
                    callback.onError(new Exception(t));
                }
            }
        });
    }

    private FhirCommunication convertToFhirCommunication(ReminderEntity reminder) {
        FhirCommunication communication = new FhirCommunication();
        communication.id = reminder.fhirCommunicationId;
        communication.status = reminder.status;
        
        // Set medium (channel)
        FhirCommunication.CodeableConcept medium = new FhirCommunication.CodeableConcept();
        FhirCommunication.Coding coding = new FhirCommunication.Coding();
        coding.code = reminder.channel.toLowerCase();
        coding.display = reminder.channel;
        medium.coding = java.util.Arrays.asList(coding);
        medium.text = reminder.channel;
        communication.medium = medium;
        
        // Set subject (patient)
        FhirCommunication.Reference subject = new FhirCommunication.Reference();
        subject.reference = "Patient/" + reminder.childId;
        communication.subject = subject;
        
        // Set payload (message)
        FhirCommunication.Payload payload = new FhirCommunication.Payload();
        payload.contentString = reminder.message;
        communication.payload = java.util.Arrays.asList(payload);
        
        // Set sent time
        if (reminder.sentAt > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            communication.sent = sdf.format(new Date(reminder.sentAt));
        }
        
        return communication;
    }

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(Exception error);
    }
}



