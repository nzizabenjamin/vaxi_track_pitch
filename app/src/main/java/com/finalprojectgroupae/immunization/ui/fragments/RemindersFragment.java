package com.finalprojectgroupae.immunization.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.finalprojectgroupae.immunization.app.VaxiTrackApplication;
import com.finalprojectgroupae.immunization.data.manager.VaxiTrackManager;
import com.finalprojectgroupae.immunization.data.model.Notification;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.databinding.FragmentRemindersBinding;
import com.finalprojectgroupae.immunization.ui.adapters.ReminderAdapter;

import java.util.ArrayList;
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
        vaxiTrackManager = ((VaxiTrackApplication) requireActivity().getApplication()).getVaxiTrackManager();
        adapter = new ReminderAdapter();
        binding.recyclerReminders.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerReminders.setAdapter(adapter);
        
        // Fetch notifications from repository
        // For demo, we'll get notifications for all scheduled doses
        List<Notification> notifications = new ArrayList<>();
        String patientId = "P001"; // This should be dynamic based on selected patient
        
        // Get all scheduled doses for the patient
        List<ScheduledDose> scheduledDoses = vaxiTrackManager.getScheduledDoses(patientId);
        if (scheduledDoses != null) {
            for (ScheduledDose dose : scheduledDoses) {
                List<Notification> doseNotifications = vaxiTrackManager.getRepository()
                        .getNotificationsByScheduledDoseId(dose.getScheduledDoseId());
                if (doseNotifications != null) {
                    notifications.addAll(doseNotifications);
                }
            }
        }
        
        adapter.submitList(notifications);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

