package com.finalprojectgroupae.immunization.data.repository;

import android.content.Context;

import com.finalprojectgroupae.immunization.data.api.ApiClient;
import com.finalprojectgroupae.immunization.data.api.FhirApiService;
import com.finalprojectgroupae.immunization.data.api.model.FhirAppointment;
import com.finalprojectgroupae.immunization.data.database.AppDatabase;
import com.finalprojectgroupae.immunization.data.database.dao.AppointmentDao;
import com.finalprojectgroupae.immunization.data.database.entity.AppointmentEntity;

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

public class AppointmentRepository {
    private final AppointmentDao appointmentDao;
    private final FhirApiService apiService;
    private final ExecutorService executor;

    public AppointmentRepository(Context context) {
        AppDatabase database = AppDatabase.getInstance(context);
        appointmentDao = database.appointmentDao();
        apiService = ApiClient.getApiService();
        executor = Executors.newFixedThreadPool(2);
    }

    public void getAllAppointments(RepositoryCallback<List<AppointmentEntity>> callback) {
        executor.execute(() -> {
            try {
                List<AppointmentEntity> appointments = appointmentDao.getAllAppointments();
                if (callback != null) {
                    callback.onSuccess(appointments);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void getAppointmentsByChildId(String childId, RepositoryCallback<List<AppointmentEntity>> callback) {
        executor.execute(() -> {
            try {
                List<AppointmentEntity> appointments = appointmentDao.getAppointmentsByChildId(childId);
                if (callback != null) {
                    callback.onSuccess(appointments);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void insertAppointment(AppointmentEntity appointment, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                appointmentDao.insertAppointment(appointment);
                syncAppointmentToFhir(appointment, null);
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

    public void syncUnsyncedAppointments() {
        executor.execute(() -> {
            try {
                List<AppointmentEntity> unsynced = appointmentDao.getUnsyncedAppointments();
                for (AppointmentEntity appointment : unsynced) {
                    syncAppointmentToFhir(appointment, null);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void syncAppointmentToFhir(AppointmentEntity appointment, RepositoryCallback<String> callback) {
        FhirAppointment fhirAppointment = convertToFhirAppointment(appointment);
        
        if (appointment.fhirAppointmentId != null && !appointment.fhirAppointmentId.isEmpty()) {
            Call<FhirAppointment> call = apiService.updateAppointment(appointment.fhirAppointmentId, fhirAppointment);
            call.enqueue(new Callback<FhirAppointment>() {
                @Override
                public void onResponse(Call<FhirAppointment> call, Response<FhirAppointment> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        executor.execute(() -> {
                            appointmentDao.markAppointmentAsSynced(appointment.id, response.body().id);
                        });
                        if (callback != null) {
                            callback.onSuccess(response.body().id);
                        }
                    }
                }

                @Override
                public void onFailure(Call<FhirAppointment> call, Throwable t) {
                    if (callback != null) {
                        callback.onError(new Exception(t));
                    }
                }
            });
        } else {
            Call<FhirAppointment> call = apiService.createAppointment(fhirAppointment);
            call.enqueue(new Callback<FhirAppointment>() {
                @Override
                public void onResponse(Call<FhirAppointment> call, Response<FhirAppointment> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        executor.execute(() -> {
                            appointmentDao.markAppointmentAsSynced(appointment.id, response.body().id);
                        });
                        if (callback != null) {
                            callback.onSuccess(response.body().id);
                        }
                    }
                }

                @Override
                public void onFailure(Call<FhirAppointment> call, Throwable t) {
                    if (callback != null) {
                        callback.onError(new Exception(t));
                    }
                }
            });
        }
    }

    private FhirAppointment convertToFhirAppointment(AppointmentEntity appointment) {
        FhirAppointment fhirAppointment = new FhirAppointment();
        fhirAppointment.id = appointment.fhirAppointmentId;
        fhirAppointment.status = appointment.status;
        fhirAppointment.description = appointment.title;
        
        // Convert timestamp to ISO 8601
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        fhirAppointment.start = sdf.format(new Date(appointment.dateTime));
        
        // Set patient reference
        FhirAppointment.Reference patientRef = new FhirAppointment.Reference();
        patientRef.reference = "Patient/" + appointment.childId;
        fhirAppointment.patient = patientRef;
        
        return fhirAppointment;
    }

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(Exception error);
    }
}



