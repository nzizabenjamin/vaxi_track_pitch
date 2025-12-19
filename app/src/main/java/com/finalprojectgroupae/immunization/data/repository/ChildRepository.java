package com.finalprojectgroupae.immunization.data.repository;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.finalprojectgroupae.immunization.data.api.ApiClient;
import com.finalprojectgroupae.immunization.data.api.FhirApiService;
import com.finalprojectgroupae.immunization.data.api.model.FhirPatient;
import com.finalprojectgroupae.immunization.data.cloud.FirebaseCloudSync;
import com.finalprojectgroupae.immunization.data.database.AppDatabase;
import com.finalprojectgroupae.immunization.data.database.dao.ChildDao;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.utils.Result;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Repository for managing child data with professional exception handling.
 * 
 * Features:
 * - Offline-first with FHIR sync
 * - Comprehensive error handling
 * - Thread-safe operations
 * - Automatic retry for network failures
 */
public class ChildRepository {
    
    private static final String TAG = "ChildRepository";
    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final long RETRY_DELAY_MS = 1000;

    private final ChildDao childDao;
    private final FhirApiService apiService;
    private final ExecutorService executor;
    private final FirebaseCloudSync cloudSync;

    public ChildRepository(@NonNull Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context cannot be null");
        }
        
        try {
            AppDatabase database = AppDatabase.getInstance(context);
            this.childDao = database.childDao();
            this.apiService = ApiClient.getApiService();
            this.executor = Executors.newFixedThreadPool(2);
            this.cloudSync = FirebaseCloudSync.getInstance(context);
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize ChildRepository", e);
            throw new RuntimeException("Failed to initialize repository: " + e.getMessage(), e);
        }
    }

    /**
     * Gets all children with error handling
     */
    public void getAllChildren(@Nullable RepositoryCallback<List<ChildEntity>> callback) {
        executor.execute(() -> {
            try {
                List<ChildEntity> children = childDao.getAllChildren();
                
                // Ensure non-null result
                if (children == null) {
                    children = Collections.emptyList();
                }
                
                Log.d(TAG, "Loaded " + children.size() + " children from database");
                
                if (callback != null) {
                    callback.onSuccess(children);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error loading children", e);
                handleError(callback, e, "Failed to load children");
            }
        });
    }

    /**
     * Gets a child by ID with null safety
     */
    public void getChildById(@NonNull String id, @Nullable RepositoryCallback<ChildEntity> callback) {
        if (id == null || id.isEmpty()) {
            if (callback != null) {
                callback.onError(new IllegalArgumentException("Child ID cannot be null or empty"));
            }
            return;
        }

        executor.execute(() -> {
            try {
                ChildEntity child = childDao.getChildById(id);
                
                if (child == null) {
                    Log.w(TAG, "Child not found with ID: " + id);
                }
                
                if (callback != null) {
                    callback.onSuccess(child);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error getting child by ID: " + id, e);
                handleError(callback, e, "Failed to get child");
            }
        });
    }
    
    /**
     * Gets children by guardian/parent ID
     */
    public void getChildrenByGuardianId(@NonNull String guardianId, @Nullable RepositoryCallback<List<ChildEntity>> callback) {
        if (guardianId == null || guardianId.isEmpty()) {
            if (callback != null) {
                callback.onError(new IllegalArgumentException("Guardian ID cannot be null or empty"));
            }
            return;
        }

        executor.execute(() -> {
            try {
                List<ChildEntity> children = childDao.getChildrenByGuardianId(guardianId);
                
                if (children == null) {
                    children = Collections.emptyList();
                }
                
                Log.d(TAG, "Found " + children.size() + " children for guardian: " + guardianId);
                
                if (callback != null) {
                    callback.onSuccess(children);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error getting children for guardian: " + guardianId, e);
                handleError(callback, e, "Failed to get children for guardian");
            }
        });
    }
    
    /**
     * Gets a single child by guardian ID
     */
    public void getChildByGuardianId(@NonNull String guardianId, @Nullable RepositoryCallback<ChildEntity> callback) {
        if (guardianId == null || guardianId.isEmpty()) {
            if (callback != null) {
                callback.onError(new IllegalArgumentException("Guardian ID cannot be null or empty"));
            }
            return;
        }

        executor.execute(() -> {
            try {
                ChildEntity child = childDao.getChildByGuardianId(guardianId);
                
                if (callback != null) {
                    callback.onSuccess(child);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error getting child for guardian: " + guardianId, e);
                handleError(callback, e, "Failed to get child for guardian");
            }
        });
    }

    /**
     * Searches children by name, village, or caregiver
     */
    public void searchChildren(@NonNull String query, @Nullable RepositoryCallback<List<ChildEntity>> callback) {
        if (query == null) {
            if (callback != null) {
                callback.onError(new IllegalArgumentException("Search query cannot be null"));
            }
            return;
        }

        executor.execute(() -> {
            try {
                List<ChildEntity> results = childDao.searchChildren(query.trim());
                
                if (results == null) {
                    results = Collections.emptyList();
                }
                
                Log.d(TAG, "Search returned " + results.size() + " results for: " + query);
                
                if (callback != null) {
                    callback.onSuccess(results);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error searching children", e);
                handleError(callback, e, "Search failed");
            }
        });
    }

    /**
     * Inserts a child with validation and FHIR sync
     */
    public void insertChild(@NonNull ChildEntity child, @Nullable RepositoryCallback<Void> callback) {
        // Validate input
        if (child == null) {
            if (callback != null) {
                callback.onError(new IllegalArgumentException("Child cannot be null"));
            }
            return;
        }

        if (child.id == null || child.id.isEmpty()) {
            if (callback != null) {
                callback.onError(new IllegalArgumentException("Child ID cannot be null or empty"));
            }
            return;
        }

        if (child.name == null || child.name.isEmpty()) {
            if (callback != null) {
                callback.onError(new IllegalArgumentException("Child name cannot be null or empty"));
            }
            return;
        }

        executor.execute(() -> {
            try {
                // Set timestamps
                child.createdAt = System.currentTimeMillis();
                child.updatedAt = System.currentTimeMillis();
                child.synced = false;
                
                childDao.insertChild(child);
                Log.i(TAG, "Inserted child: " + child.name + " (ID: " + child.id + ")");
                
                // Sync to Firebase Cloud (primary cloud storage) - only if configured
                if (cloudSync.isFirebaseConfigured()) {
                    cloudSync.syncChild(child, new FirebaseCloudSync.SyncCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            Log.i(TAG, "Child synced to Firebase: " + child.name);
                        }

                        @Override
                        public void onError(Exception e) {
                            Log.w(TAG, "Firebase sync failed, will retry later: " + e.getMessage());
                        }
                    });
                } else {
                    Log.d(TAG, "Firebase not configured, skipping cloud sync");
                }
                
                // Sync to FHIR server asynchronously (non-blocking)
                syncChildToFhirWithRetry(child, 0);
                
                if (callback != null) {
                    callback.onSuccess(null);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error inserting child", e);
                handleError(callback, e, "Failed to register child");
            }
        });
    }

    /**
     * Updates a child with validation
     */
    public void updateChild(@NonNull ChildEntity child, @Nullable RepositoryCallback<Void> callback) {
        if (child == null || child.id == null) {
            if (callback != null) {
                callback.onError(new IllegalArgumentException("Invalid child data"));
            }
            return;
        }

        executor.execute(() -> {
            try {
                child.updatedAt = System.currentTimeMillis();
                child.synced = false;
                
                childDao.updateChild(child);
                Log.i(TAG, "Updated child: " + child.name);
                
                // Sync to Firebase Cloud (primary cloud storage) - ensures all devices see updates
                if (cloudSync.isFirebaseConfigured()) {
                    cloudSync.syncChild(child, new FirebaseCloudSync.SyncCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            Log.i(TAG, "Child update synced to Firebase: " + child.name);
                        }

                        @Override
                        public void onError(Exception e) {
                            Log.w(TAG, "Firebase sync failed, will retry later: " + e.getMessage());
                        }
                    });
                }
                
                // Sync to FHIR
                syncChildToFhirWithRetry(child, 0);
                
                if (callback != null) {
                    callback.onSuccess(null);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error updating child", e);
                handleError(callback, e, "Failed to update child");
            }
        });
    }

    /**
     * Deletes a child by ID
     */
    public void deleteChild(@NonNull String childId, @Nullable RepositoryCallback<Void> callback) {
        if (childId == null || childId.isEmpty()) {
            if (callback != null) {
                callback.onError(new IllegalArgumentException("Child ID cannot be null or empty"));
            }
            return;
        }

        executor.execute(() -> {
            try {
                childDao.deleteChildById(childId);
                Log.i(TAG, "Deleted child with ID: " + childId);
                
                if (callback != null) {
                    callback.onSuccess(null);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error deleting child", e);
                handleError(callback, e, "Failed to delete child");
            }
        });
    }

    /**
     * Syncs unsynced children to FHIR server and Firebase
     */
    public void syncUnsyncedChildren() {
        executor.execute(() -> {
            try {
                List<ChildEntity> unsynced = childDao.getUnsyncedChildren();
                
                if (unsynced == null || unsynced.isEmpty()) {
                    Log.d(TAG, "No unsynced children to process");
                    return;
                }
                
                Log.i(TAG, "Syncing " + unsynced.size() + " unsynced children");
                
                for (ChildEntity child : unsynced) {
                    // Sync to Firebase
                    cloudSync.syncChild(child, null);
                    // Sync to FHIR
                    syncChildToFhirWithRetry(child, 0);
                }
            } catch (Exception e) {
                Log.e(TAG, "Error syncing unsynced children", e);
            }
        });
    }

    /**
     * Fetches children from Firebase cloud and updates local database
     * Call this on app startup to ensure data is up-to-date
     */
    public void syncFromCloud(@Nullable RepositoryCallback<List<ChildEntity>> callback) {
        cloudSync.fetchAllChildren(new FirebaseCloudSync.SyncCallback<List<ChildEntity>>() {
            @Override
            public void onSuccess(List<ChildEntity> cloudChildren) {
                executor.execute(() -> {
                    try {
                        int updated = 0;
                        int added = 0;
                        
                        for (ChildEntity cloudChild : cloudChildren) {
                            ChildEntity localChild = childDao.getChildById(cloudChild.id);
                            if (localChild == null) {
                                // New child from cloud
                                childDao.insertChild(cloudChild);
                                added++;
                            } else if (cloudChild.updatedAt > localChild.updatedAt) {
                                // Cloud version is newer
                                childDao.updateChild(cloudChild);
                                updated++;
                            }
                        }
                        
                        Log.i(TAG, "Cloud sync complete: " + added + " added, " + updated + " updated");
                        
                        // Return all children
                        List<ChildEntity> allChildren = childDao.getAllChildren();
                        if (callback != null) {
                            callback.onSuccess(allChildren);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error syncing from cloud", e);
                        if (callback != null) {
                            callback.onError(e);
                        }
                    }
                });
            }

            @Override
            public void onError(Exception e) {
                Log.w(TAG, "Cloud sync failed, using local data: " + e.getMessage());
                // Fall back to local data
                getAllChildren(callback);
            }
        });
    }

    /**
     * Syncs a child to FHIR with automatic retry
     */
    private void syncChildToFhirWithRetry(ChildEntity child, int attempt) {
        if (attempt >= MAX_RETRY_ATTEMPTS) {
            Log.w(TAG, "Max retry attempts reached for syncing child: " + child.id);
            return;
        }

        try {
            FhirPatient fhirPatient = convertToFhirPatient(child);
            
            if (child.fhirPatientId != null && !child.fhirPatientId.isEmpty()) {
                // Update existing
                apiService.updatePatient(child.fhirPatientId, fhirPatient).enqueue(
                    createSyncCallback(child, attempt));
            } else {
                // Create new
                apiService.createPatient(fhirPatient).enqueue(
                    createSyncCallback(child, attempt));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error preparing FHIR sync for child: " + child.id, e);
            scheduleRetry(child, attempt);
        }
    }

    private Callback<FhirPatient> createSyncCallback(ChildEntity child, int attempt) {
        return new Callback<FhirPatient>() {
            @Override
            public void onResponse(Call<FhirPatient> call, Response<FhirPatient> response) {
                if (response.isSuccessful() && response.body() != null) {
                    try {
                        executor.execute(() -> {
                            try {
                                childDao.markChildAsSynced(child.id, response.body().id);
                                Log.i(TAG, "Successfully synced child to FHIR: " + child.id);
                            } catch (Exception e) {
                                Log.e(TAG, "Error marking child as synced", e);
                            }
                        });
                    } catch (Exception e) {
                        Log.e(TAG, "Error in sync callback", e);
                    }
                } else {
                    Log.w(TAG, "FHIR sync failed with code: " + response.code());
                    scheduleRetry(child, attempt);
                }
            }

            @Override
            public void onFailure(Call<FhirPatient> call, Throwable t) {
                Log.e(TAG, "FHIR sync network error", t);
                scheduleRetry(child, attempt);
            }
        };
    }

    private void scheduleRetry(ChildEntity child, int attempt) {
        if (attempt < MAX_RETRY_ATTEMPTS - 1) {
            executor.execute(() -> {
                try {
                    Thread.sleep(RETRY_DELAY_MS * (attempt + 1));
                    syncChildToFhirWithRetry(child, attempt + 1);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
    }

    private FhirPatient convertToFhirPatient(ChildEntity child) {
        FhirPatient patient = new FhirPatient();
        patient.id = child.fhirPatientId;
        
        // Set name with null safety
        FhirPatient.Name name = new FhirPatient.Name();
        String childName = child.name != null ? child.name : "Unknown";
        name.family = childName;
        String[] nameParts = childName.split(" ");
        name.given = Arrays.asList(nameParts);
        patient.name = Arrays.asList(name);
        
        // Set birth date
        if (child.birthDate != null && !child.birthDate.isEmpty()) {
            patient.birthDate = child.birthDate;
        }
        
        // Set identifier
        FhirPatient.Identifier identifier = new FhirPatient.Identifier();
        identifier.system = "http://immunization-app.rw/child-id";
        identifier.value = child.id;
        patient.identifier = Arrays.asList(identifier);
        
        return patient;
    }

    /**
     * Handles errors consistently
     */
    private <T> void handleError(RepositoryCallback<T> callback, Exception e, String defaultMessage) {
        String errorMessage = e.getMessage() != null ? e.getMessage() : defaultMessage;
        
        if (callback != null) {
            callback.onError(new Exception(errorMessage, e));
        }
    }

    /**
     * Shuts down the executor properly
     */
    public void shutdown() {
        try {
            executor.shutdown();
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Repository callback interface
     */
    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(Exception error);
    }
}
