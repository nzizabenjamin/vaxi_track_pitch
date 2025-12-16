package com.finalprojectgroupae.immunization.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.local.entities.PatientEntity;
import com.finalprojectgroupae.immunization.data.local.entities.ScheduledDoseEntity;
import com.finalprojectgroupae.immunization.data.repository.PatientRepository;
import com.finalprojectgroupae.immunization.data.repository.ScheduledDoseRepository;
import com.finalprojectgroupae.immunization.databinding.FragmentChildDetailBinding;
import com.finalprojectgroupae.immunization.ui.viewmodel.PatientDetailViewModel;
import com.finalprojectgroupae.immunization.utils.DateUtils;

import java.util.List;

public class ChildDetailFragment extends Fragment {

    public static final String TAG = "ChildDetailFragment";

    private FragmentChildDetailBinding binding;
    private PatientDetailViewModel viewModel;
    private PatientRepository patientRepository;
    private ScheduledDoseRepository scheduledDoseRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChildDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(PatientDetailViewModel.class);
        patientRepository = new PatientRepository(requireActivity().getApplication());
        scheduledDoseRepository = new ScheduledDoseRepository(requireActivity().getApplication());
        
        // Get first patient from database
        loadFirstPatient();
    }

    private void loadFirstPatient() {
        patientRepository.getAllPatients().observe(getViewLifecycleOwner(), patients -> {
            if (patients != null && !patients.isEmpty()) {
                PatientEntity firstPatient = patients.get(0);
                viewModel.setPatientId(firstPatient.getPatientId());
                bindPatientData(firstPatient);
                loadPatientSchedule(firstPatient.getPatientId());
            } else {
                // Show empty state
                binding.textChildName.setText("No children registered");
                binding.textCaregiver.setText("Register a child to see details");
            }
        });
    }

    private void bindPatientData(PatientEntity patient) {
        binding.textChildName.setText(patient.getFirstName() + " " + patient.getLastName());
        binding.textCaregiver.setText(getString(R.string.label_caregiver) + ": " + patient.getGuardianName());
        binding.textVillage.setText(getString(R.string.label_village) + ": " + patient.getVillage());
        
        // Get next due vaccine
        scheduledDoseRepository.getDueDoses().observe(getViewLifecycleOwner(), doses -> {
            if (doses != null && !doses.isEmpty()) {
                // Find first due dose for this patient
                for (ScheduledDoseEntity dose : doses) {
                    if (dose.getPatientId().equals(patient.getPatientId())) {
                        binding.textNextVaccine.setText("Next vaccine • Scheduled");
                        binding.textNextDue.setText("Due date • " + DateUtils.formatForDisplay(dose.getScheduledDate()));
                        break;
                    }
                }
            } else {
                binding.textNextVaccine.setText("Next vaccine • None scheduled");
                binding.textNextDue.setText("All vaccinations up to date");
            }
        });
    }

    private void loadPatientSchedule(String patientId) {
        scheduledDoseRepository.getScheduledDosesByPatient(patientId).observe(getViewLifecycleOwner(), doses -> {
            if (doses != null && !doses.isEmpty()) {
                populateTimeline(doses);
            }
        });
    }

    private void populateTimeline(List<ScheduledDoseEntity> scheduledDoses) {
        binding.containerTimeline.removeAllViews();
        
        for (ScheduledDoseEntity dose : scheduledDoses) {
            String status = dose.getStatus();
            String statusText = status.substring(0, 1).toUpperCase() + status.substring(1);
            String dateStr = DateUtils.formatForDisplay(dose.getScheduledDate());
            
            String timelineEntry = dateStr + " • " + statusText;
            
            TextView textView = (TextView) LayoutInflater.from(requireContext())
                    .inflate(R.layout.simple_timeline_row, binding.containerTimeline, false);
            textView.setText(timelineEntry);
            binding.containerTimeline.addView(textView);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

