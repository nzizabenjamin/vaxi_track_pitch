package com.finalprojectgroupae.immunization.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.finalprojectgroupae.immunization.app.VaxiTrackApplication;
import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.data.manager.VaxiTrackManager;
import com.finalprojectgroupae.immunization.data.model.Notification;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.databinding.FragmentRemindersBinding;
import com.finalprojectgroupae.immunization.ui.adapters.ReminderAdapter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class RemindersFragment extends Fragment {

    public static final String TAG = "RemindersFragment";

    private FragmentRemindersBinding binding;
    private ReminderAdapter adapter;
    private VaxiTrackManager vaxiTrackManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRemindersBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vaxiTrackManager = VaxiTrackApplication.getVaxiTrackManager();
        adapter = new ReminderAdapter();
        binding.recyclerReminders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerReminders.setAdapter(adapter);
        loadNotifications();
    }

    private void loadNotifications() {
        try {
            List<Notification> notifications = new ArrayList<>();
            AuthManager authManager = new AuthManager(requireContext());
            String role = authManager.getActiveRole();
            
            if (AuthManager.ROLE_PARENT.equals(role)) {
                // For parents, get notifications for their children
                String username = authManager.getActiveUsername();
                if (username != null) {
                    com.finalprojectgroupae.immunization.data.model.User user = 
                        vaxiTrackManager.getUserService().getUserByUsername(username);
                    if (user != null) {
                        com.finalprojectgroupae.immunization.data.model.Guardian guardian = 
                            vaxiTrackManager.getRepository().getGuardianByUserId(user.getUserId());
                        if (guardian != null) {
                            List<Patient> patients = vaxiTrackManager.getPatientsByGuardian(guardian.getGuardianId());
                            for (Patient patient : patients) {
                                List<ScheduledDose> doses = vaxiTrackManager.getScheduledDoses(patient.getPatientId());
                                for (ScheduledDose dose : doses) {
                                    List<Notification> doseNotifications = 
                                        vaxiTrackManager.getRepository().getNotificationsByScheduledDoseId(dose.getScheduledDoseId());
                                    notifications.addAll(doseNotifications);
                                }
                            }
                        }
                    }
                }
            } else {
                // For CHW/Admin, get all notifications
                List<Patient> patients = vaxiTrackManager.getAllPatients();
                for (Patient patient : patients) {
                    List<ScheduledDose> doses = vaxiTrackManager.getScheduledDoses(patient.getPatientId());
                    for (ScheduledDose dose : doses) {
                        List<Notification> doseNotifications = 
                            vaxiTrackManager.getRepository().getNotificationsByScheduledDoseId(dose.getScheduledDoseId());
                        notifications.addAll(doseNotifications);
                    }
                }
            }
            
            adapter.submitList(notifications);
        } catch (Exception e) {
            adapter.submitList(new ArrayList<>());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

