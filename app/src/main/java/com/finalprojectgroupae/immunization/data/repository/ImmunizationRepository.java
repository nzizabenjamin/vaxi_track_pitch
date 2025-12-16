package com.finalprojectgroupae.immunization.data.repository;

import android.content.Context;

import com.finalprojectgroupae.immunization.data.api.ApiClient;
import com.finalprojectgroupae.immunization.data.api.FhirApiService;
import com.finalprojectgroupae.immunization.data.api.model.FhirImmunization;
import com.finalprojectgroupae.immunization.data.database.AppDatabase;
import com.finalprojectgroupae.immunization.data.database.dao.ImmunizationDao;
import com.finalprojectgroupae.immunization.data.database.entity.ImmunizationEntity;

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

public class ImmunizationRepository {
    private final ImmunizationDao immunizationDao;
    private final FhirApiService apiService;
    private final ExecutorService executor;

    public ImmunizationRepository(Context context) {
        AppDatabase database = AppDatabase.getInstance(context);
        immunizationDao = database.immunizationDao();
        apiService = ApiClient.getApiService();
        executor = Executors.newFixedThreadPool(2);
    }

    public void getAllImmunizations(RepositoryCallback<List<ImmunizationEntity>> callback) {
        executor.execute(() -> {
            try {
                List<ImmunizationEntity> immunizations = immunizationDao.getAllImmunizations();
                if (callback != null) {
                    callback.onSuccess(immunizations);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void getImmunizationsByChildId(String childId, RepositoryCallback<List<ImmunizationEntity>> callback) {
        executor.execute(() -> {
            try {
                List<ImmunizationEntity> immunizations = immunizationDao.getImmunizationsByChildId(childId);
                if (callback != null) {
                    callback.onSuccess(immunizations);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void insertImmunization(ImmunizationEntity immunization, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                immunizationDao.insertImmunization(immunization);
                syncImmunizationToFhir(immunization, null);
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

    public void syncUnsyncedImmunizations() {
        executor.execute(() -> {
            try {
                List<ImmunizationEntity> unsynced = immunizationDao.getUnsyncedImmunizations();
                for (ImmunizationEntity immunization : unsynced) {
                    syncImmunizationToFhir(immunization, null);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void syncImmunizationToFhir(ImmunizationEntity immunization, RepositoryCallback<String> callback) {
        FhirImmunization fhirImmunization = convertToFhirImmunization(immunization);
        
        Call<FhirImmunization> call = apiService.createImmunization(fhirImmunization);
        call.enqueue(new Callback<FhirImmunization>() {
            @Override
            public void onResponse(Call<FhirImmunization> call, Response<FhirImmunization> response) {
                if (response.isSuccessful() && response.body() != null) {
                    executor.execute(() -> {
                        immunizationDao.markImmunizationAsSynced(immunization.id, response.body().id);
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
            public void onFailure(Call<FhirImmunization> call, Throwable t) {
                if (callback != null) {
                    callback.onError(new Exception(t));
                }
            }
        });
    }

    private FhirImmunization convertToFhirImmunization(ImmunizationEntity immunization) {
        FhirImmunization fhirImmunization = new FhirImmunization();
        fhirImmunization.id = immunization.fhirImmunizationId;
        fhirImmunization.status = "completed";
        fhirImmunization.primarySource = true;
        fhirImmunization.lotNumber = immunization.lotNumber;
        
        // Set patient reference
        FhirImmunization.Reference patientRef = new FhirImmunization.Reference();
        patientRef.reference = "Patient/" + immunization.childId;
        fhirImmunization.patient = patientRef;
        
        // Set vaccine code
        FhirImmunization.VaccineCode vaccineCode = new FhirImmunization.VaccineCode();
        FhirImmunization.Coding coding = new FhirImmunization.Coding();
        coding.system = "http://hl7.org/fhir/sid/cvx";
        coding.code = immunization.vaccineCode;
        coding.display = immunization.vaccineName;
        vaccineCode.coding = java.util.Arrays.asList(coding);
        fhirImmunization.vaccineCode = vaccineCode;
        
        // Set occurrence date
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        fhirImmunization.occurrenceDateTime = sdf.format(new Date(immunization.administeredOn));
        
        // Set reaction if adverse event occurred
        if (immunization.adverseEvent) {
            FhirImmunization.Reaction reaction = new FhirImmunization.Reaction();
            reaction.reported = true;
            FhirImmunization.CodeableConcept detail = new FhirImmunization.CodeableConcept();
            detail.text = immunization.adverseEventDescription;
            reaction.detail = detail;
            fhirImmunization.reaction = java.util.Arrays.asList(reaction);
        }
        
        return fhirImmunization;
    }

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(Exception error);
    }
}



