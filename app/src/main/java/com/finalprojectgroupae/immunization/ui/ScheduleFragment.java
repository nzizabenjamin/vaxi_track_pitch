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
import com.finalprojectgroupae.immunization.data.manager.VaxiTrackManager;
import com.finalprojectgroupae.immunization.data.model.Appointment;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.databinding.FragmentScheduleBinding;
import com.finalprojectgroupae.immunization.ui.adapters.AppointmentAdapter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ScheduleFragment extends Fragment {

    public static final String TAG = "ScheduleFragment";

    private FragmentScheduleBinding binding;
    private AppointmentAdapter adapter;
    private VaxiTrackManager vaxiTrackManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentScheduleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vaxiTrackManager = VaxiTrackApplication.getVaxiTrackManager();
        adapter = new AppointmentAdapter();
        binding.recyclerAppointments.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerAppointments.setAdapter(adapter);
        loadAppointments();
    }

    private void loadAppointments() {
        try {
            List<Appointment> appointments = new ArrayList<>();
            List<Patient> patients = vaxiTrackManager.getAllPatients();
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            
            Date now = new Date();
            for (Patient patient : patients) {
                List<com.finalprojectgroupae.immunization.data.model.ScheduledDose> doses = 
                    vaxiTrackManager.getScheduledDoses(patient.getPatientId());
                
                for (com.finalprojectgroupae.immunization.data.model.ScheduledDose dose : doses) {
                    if (dose.getScheduledDate() != null && dose.getScheduledDate().after(now)) {
                        // Create appointment from scheduled dose
                        Appointment appointment = new Appointment();
                        appointment.setAppointmentId(dose.getScheduledDoseId());
                        appointment.setPatientId(patient.getPatientId());
                        appointment.setScheduledDoseId(dose.getScheduledDoseId());
                        appointment.setAppointmentDate(dose.getScheduledDate());
                        appointment.setStatus("SCHEDULED");
                        
                        // Set legacy fields for adapter compatibility
                        appointment.setTitle(patient.getFirstName() + " " + patient.getLastName());
                        appointment.setLocation("Health Center");
                        appointment.setTime(timeFormat.format(dose.getScheduledDate()));
                        appointment.setMode("Scheduled");
                        appointment.setModeColorRes(android.R.color.holo_blue_dark);
                        
                        appointments.add(appointment);
                    }
                }
            }
            
            adapter.submitList(appointments);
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

