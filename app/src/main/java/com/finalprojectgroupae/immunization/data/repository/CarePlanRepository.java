package com.finalprojectgroupae.immunization.data.repository;

import android.content.Context;

import com.finalprojectgroupae.immunization.data.database.AppDatabase;
import com.finalprojectgroupae.immunization.data.database.dao.CarePlanDao;
import com.finalprojectgroupae.immunization.data.database.entity.CarePlanEntity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Repository for managing CarePlan data operations.
 */
public class CarePlanRepository {
    private final CarePlanDao carePlanDao;
    private final ExecutorService executor;

    public CarePlanRepository(Context context) {
        AppDatabase database = AppDatabase.getInstance(context);
        carePlanDao = database.carePlanDao();
        executor = Executors.newFixedThreadPool(2);
    }

    public void getAllCarePlans(RepositoryCallback<List<CarePlanEntity>> callback) {
        executor.execute(() -> {
            try {
                List<CarePlanEntity> carePlans = carePlanDao.getAllCarePlans();
                if (callback != null) {
                    callback.onSuccess(carePlans);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void getCarePlanById(String carePlanId, RepositoryCallback<CarePlanEntity> callback) {
        executor.execute(() -> {
            try {
                CarePlanEntity carePlan = carePlanDao.getCarePlanById(carePlanId);
                if (callback != null) {
                    callback.onSuccess(carePlan);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void getCarePlanByPatientId(String patientId, RepositoryCallback<CarePlanEntity> callback) {
        executor.execute(() -> {
            try {
                CarePlanEntity carePlan = carePlanDao.getCarePlanByPatientId(patientId);
                if (callback != null) {
                    callback.onSuccess(carePlan);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public void insertCarePlan(CarePlanEntity carePlan, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                carePlanDao.insertCarePlan(carePlan);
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

    public void updateCarePlan(CarePlanEntity carePlan, RepositoryCallback<Void> callback) {
        executor.execute(() -> {
            try {
                carePlan.updatedAt = System.currentTimeMillis();
                carePlan.synced = false;
                carePlanDao.updateCarePlan(carePlan);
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

    public void getCarePlansByStatus(String status, RepositoryCallback<List<CarePlanEntity>> callback) {
        executor.execute(() -> {
            try {
                List<CarePlanEntity> carePlans = carePlanDao.getCarePlansByStatus(status);
                if (callback != null) {
                    callback.onSuccess(carePlans);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    public interface RepositoryCallback<T> {
        void onSuccess(T result);
        void onError(Exception error);
    }
}

