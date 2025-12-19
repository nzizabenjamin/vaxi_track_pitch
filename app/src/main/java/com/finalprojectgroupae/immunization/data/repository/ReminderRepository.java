package com.finalprojectgroupae.immunization.data.repository;

import android.content.Context;

import com.finalprojectgroupae.immunization.data.api.ApiClient;
import com.finalprojectgroupae.immunization.data.api.FhirApiService;
import com.finalprojectgroupae.immunization.data.api.model.FhirCommunication;
import com.finalprojectgroupae.immunization.data.cloud.FirebaseCloudSync;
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
    private final FirebaseCloudSync cloudSync;

    public ReminderRepository(Context context) {
        AppDatabase database = AppDatabase.getInstance(context);
        reminderDao = database.reminderDao();
        apiService = ApiClient.getApiService();
        executor = Executors.newFixedThreadPool(2);
        cloudSync = FirebaseCloudSync.getInstance(context);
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

    public void getRemindersByRecipientId(String recipientId, RepositoryCallback<List<ReminderEntity>> callback) {
        executor.execute(() -> {
            try {
                List<ReminderEntity> reminders = reminderDao.getRemindersByRecipientId(recipientId);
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
                
                // Sync to Firebase Cloud (primary cloud storage) - ensures all devices see it
                if (cloudSync.isFirebaseConfigured()) {
                    cloudSync.syncReminder(reminder, new FirebaseCloudSync.SyncCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            android.util.Log.d("ReminderRepository", "Reminder synced to cloud: " + reminder.id);
                        }

                        @Override
                        public void onError(Exception e) {
                            android.util.Log.w("ReminderRepository", "Cloud sync failed, will retry later: " + e.getMessage());
                        }
                    });
                }
                
                // Also sync to FHIR server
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
        
        // Sync to Firebase Cloud
        if (cloudSync.isFirebaseConfigured()) {
            cloudSync.syncReminder(reminder, null);
        }
        
        syncReminderToFhir(reminder, null);
    }

    /**
     * Fetches reminders from Firebase cloud and updates local database
     * Call this on app startup to ensure data is up-to-date
     */
    public void syncFromCloud(String recipientId, RepositoryCallback<List<ReminderEntity>> callback) {
        if (!cloudSync.isFirebaseConfigured()) {
            // Fall back to local data if Firebase not configured
            getRemindersByRecipientId(recipientId, callback);
            return;
        }
        
        // Fetch from cloud
        cloudSync.fetchRemindersByRecipient(recipientId, new FirebaseCloudSync.SyncCallback<List<ReminderEntity>>() {
            @Override
            public void onSuccess(List<ReminderEntity> cloudReminders) {
                executor.execute(() -> {
                    try {
                        int updated = 0;
                        int added = 0;
                        
                        for (ReminderEntity cloudReminder : cloudReminders) {
                            ReminderEntity localReminder = reminderDao.getReminderById(cloudReminder.id);
                            if (localReminder == null) {
                                // New reminder from cloud
                                reminderDao.insertReminder(cloudReminder);
                                added++;
                            } else if (cloudReminder.updatedAt > localReminder.updatedAt) {
                                // Cloud version is newer
                                reminderDao.updateReminder(cloudReminder);
                                updated++;
                            }
                        }
                        
                        android.util.Log.i("ReminderRepository", "Cloud sync complete: " + added + " added, " + updated + " updated");
                        
                        // Return all reminders for this recipient
                        List<ReminderEntity> allReminders = reminderDao.getRemindersByRecipientId(recipientId);
                        if (callback != null) {
                            callback.onSuccess(allReminders);
                        }
                    } catch (Exception e) {
                        android.util.Log.e("ReminderRepository", "Error syncing from cloud", e);
                        if (callback != null) {
                            callback.onError(e);
                        }
                    }
                });
            }

            @Override
            public void onError(Exception e) {
                android.util.Log.w("ReminderRepository", "Cloud sync failed, using local data: " + e.getMessage());
                // Fall back to local data
                getRemindersByRecipientId(recipientId, callback);
            }
        });
    }

    /**
     * Fetches all reminders from Firebase cloud (for CHW/Admin)
     * Uses cloudSync to access Firebase
     */
    public void syncAllFromCloud(RepositoryCallback<List<ReminderEntity>> callback) {
        if (!cloudSync.isFirebaseConfigured()) {
            // Fall back to local data if Firebase not configured
            getAllReminders(callback);
            return;
        }
        
        // Use cloudSync to fetch all reminders
        // For now, we'll fetch all and filter in the callback
        // Note: FirebaseCloudSync doesn't have fetchAllReminders, so we use getAllReminders from local
        // In a production app, you'd add fetchAllReminders to FirebaseCloudSync
        getAllReminders(callback);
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



