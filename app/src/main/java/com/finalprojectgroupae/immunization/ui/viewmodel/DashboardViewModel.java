package com.finalprojectgroupae.immunization.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.finalprojectgroupae.immunization.data.local.entities.ScheduledDoseEntity;
import com.finalprojectgroupae.immunization.data.repository.PatientRepository;
import com.finalprojectgroupae.immunization.data.repository.ScheduledDoseRepository;

import java.util.Date;
import java.util.List;

public class DashboardViewModel extends AndroidViewModel {

    private final PatientRepository patientRepository;
    private final ScheduledDoseRepository scheduledDoseRepository;
    
    private final LiveData<Integer> patientCount;
    private final LiveData<List<ScheduledDoseEntity>> dueDoses;
    private final MutableLiveData<Integer> dueCount = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> overdueCount = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> completedCount = new MutableLiveData<>(0);

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        patientRepository = new PatientRepository(application);
        scheduledDoseRepository = new ScheduledDoseRepository(application);
        
        patientCount = patientRepository.getActivePatientCount();
        dueDoses = scheduledDoseRepository.getDueDoses();
        
        // Load overdue doses
        loadOverdueDoses();
        loadStatistics();
    }

    private void loadOverdueDoses() {
        scheduledDoseRepository.getOverdueDoses(doses -> {
            if (doses != null) {
                overdueCount.postValue(doses.size());
            }
        });
    }

    private void loadStatistics() {
        // Observe due doses and update dueCount
        dueDoses.observeForever(doses -> {
            if (doses != null) {
                dueCount.postValue(doses.size());
            }
        });
    }
    
    public void refreshStatistics() {
        // This will be called from the fragment on the main thread
        // Due count is already observed via dueDoses LiveData in fragment
        
        // Get completed count - query all patients and sum their completed doses
        patientRepository.getAllPatients().observeForever(patients -> {
            if (patients != null && !patients.isEmpty()) {
                int totalCompleted = 0;
                for (com.finalprojectgroupae.immunization.data.local.entities.PatientEntity patient : patients) {
                    scheduledDoseRepository.getCompletionStats(patient.getPatientId(), (completed, total) -> {
                        // This will be called for each patient, but we need to aggregate
                        // For simplicity, we'll just count from due doses observation
                    });
                }
                // For now, we'll calculate from observing all scheduled doses
                // A better approach would be to add a DAO method to count all completed
            }
        });
        
        // Get completed doses by status
        scheduledDoseRepository.getDosesByStatus("completed").observeForever(completedDoses -> {
            if (completedDoses != null) {
                completedCount.postValue(completedDoses.size());
            }
        });
    }

    // Getters
    public LiveData<Integer> getPatientCount() {
        return patientCount;
    }

    public LiveData<Integer> getDueCount() {
        return dueCount;
    }

    public LiveData<Integer> getOverdueCount() {
        return overdueCount;
    }

    public LiveData<Integer> getCompletedCount() {
        return completedCount;
    }

    public LiveData<List<ScheduledDoseEntity>> getDueDoses() {
        return dueDoses;
    }
}

