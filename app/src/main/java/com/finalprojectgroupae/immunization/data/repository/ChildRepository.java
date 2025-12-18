package com.finalprojectgroupae.immunization.data.repository;

import android.content.Context;

import com.finalprojectgroupae.immunization.data.api.ApiClient;
import com.finalprojectgroupae.immunization.data.api.FhirApiService;
import com.finalprojectgroupae.immunization.data.api.model.FhirPatient;
import com.finalprojectgroupae.immunization.data.database.AppDatabase;
import com.finalprojectgroupae.immunization.data.database.dao.ChildDao;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ChildRepository {
    private final ChildDao childDao;
    private final FhirApiService apiService;
    private final ExecutorService executor;

    public ChildRepository(Context context) {
        AppDatabase database = AppDatabase.getInstance(context);
        childDao = database.childDao();
        apiService = ApiClient.getApiService();
        executor = Executors.newFixedThreadPool(2);
    }

    public void getAllChildren(RepositoryCallback<List<ChildEntity>> callback) {
        executor.execute(() -> {
            try {
                List<ChildEntity> children = childDao.getAllChildren();
                if (callback != null) {
                    callback.onSuccess(children);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void getChildById(String id, RepositoryCallback<ChildEntity> callback) {
        executor.execute(() -> {
            try {
                ChildEntity child = childDao.getChildById(id);
                if (callback != null) {
                    callback.onSuccess(child);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }
    
    /**
     * Gets children by guardian/parent ID (username)
     */
    public void getChildrenByGuardianId(String guardianId, RepositoryCallback<List<ChildEntity>> callback) {
        executor.execute(() -> {
            try {
                List<ChildEntity> children = childDao.getChildrenByGuardianId(guardianId);
                if (callback != null) {
                    callback.onSuccess(children);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }
    
    /**
     * Gets a single child by guardian/parent ID (username)
     */
    public void getChildByGuardianId(String guardianId, RepositoryCallback<ChildEntity> callback) {
        executor.execute(() -> {
            try {
                ChildEntity child = childDao.getChildByGuardianId(guardianId);
                if (callback != null) {
                    callback.onSuccess(child);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void insertChild(ChildEntity child, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                childDao.insertChild(child);
                // Sync to FHIR server asynchronously
                syncChildToFhir(child, null);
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

    public void updateChild(ChildEntity child, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                child.updatedAt = System.currentTimeMillis();
                child.synced = false;
                childDao.updateChild(child);
                // Sync to FHIR server asynchronously
                syncChildToFhir(child, null);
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

    public void syncUnsyncedChildren() {
        executor.execute(() -> {
            try {
                List<ChildEntity> unsynced = childDao.getUnsyncedChildren();
                for (ChildEntity child : unsynced) {
                    syncChildToFhir(child, null);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void syncChildToFhir(ChildEntity child, RepositoryCallback<String> callback) {
        FhirPatient fhirPatient = convertToFhirPatient(child);
        
        if (child.fhirPatientId != null && !child.fhirPatientId.isEmpty()) {
            // Update existing patient
            Call<FhirPatient> call = apiService.updatePatient(child.fhirPatientId, fhirPatient);
            call.enqueue(new Callback<FhirPatient>() {
                @Override
                public void onResponse(Call<FhirPatient> call, Response<FhirPatient> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        executor.execute(() -> {
                            childDao.markChildAsSynced(child.id, response.body().id);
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
                public void onFailure(Call<FhirPatient> call, Throwable t) {
                    if (callback != null) {
                        callback.onError(new Exception(t));
                    }
                }
            });
        } else {
            // Create new patient
            Call<FhirPatient> call = apiService.createPatient(fhirPatient);
            call.enqueue(new Callback<FhirPatient>() {
                @Override
                public void onResponse(Call<FhirPatient> call, Response<FhirPatient> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        executor.execute(() -> {
                            childDao.markChildAsSynced(child.id, response.body().id);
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
                public void onFailure(Call<FhirPatient> call, Throwable t) {
                    if (callback != null) {
                        callback.onError(new Exception(t));
                    }
                }
            });
        }
    }

    private FhirPatient convertToFhirPatient(ChildEntity child) {
        FhirPatient patient = new FhirPatient();
        patient.id = child.fhirPatientId;
        
        // Set name
        FhirPatient.Name name = new FhirPatient.Name();
        name.family = child.name;
        name.given = java.util.Arrays.asList(child.name.split(" "));
        patient.name = java.util.Arrays.asList(name);
        
        // Set birth date if available
        if (child.birthDate != null) {
            patient.birthDate = child.birthDate;
        }
        
        // Set identifier
        FhirPatient.Identifier identifier = new FhirPatient.Identifier();
        identifier.system = "http://example.org/patient-id";
        identifier.value = child.id;
        patient.identifier = java.util.Arrays.asList(identifier);
        
        return patient;
    }

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(Exception error);
    }
}



