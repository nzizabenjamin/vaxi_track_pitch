package com.finalprojectgroupae.immunization.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.app.VaxiTrackApplication;
import com.finalprojectgroupae.immunization.data.manager.VaxiTrackManager;
import com.finalprojectgroupae.immunization.data.model.CarePlan;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.data.model.VaccineDefinition;
import com.finalprojectgroupae.immunization.data.model.VaccineDose;
import com.finalprojectgroupae.immunization.data.model.enums.DoseStatus;
import com.finalprojectgroupae.immunization.databinding.FragmentChildDetailBinding;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChildDetailFragment extends Fragment {

    public static final String TAG = "ChildDetailFragment";

    private FragmentChildDetailBinding binding;
    private VaxiTrackManager vaxiTrackManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChildDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vaxiTrackManager = ((VaxiTrackApplication) requireActivity().getApplication()).getVaxiTrackManager();
        bindPatientDetails();
        populateImmunizationTimeline();
    }

    private void bindPatientDetails() {
        // For demo, assume we have a patient ID. In a real app, this would come from arguments.
        String patientId = "P001"; // Example patient ID
        Patient patient = vaxiTrackManager.getRepository().getPatient(patientId); // Get patient from repository

        if (patient == null) {
            // Handle case where patient is not found
            binding.textChildName.setText("Patient Not Found");
            return;
        }

        binding.textChildName.setText(patient.getFullName());
        binding.textCaregiver.setText(getString(R.string.label_caregiver) + ": " + patient.getGuardianId());
        binding.textVillage.setText("Age: " + patient.getAgeInMonths() + " months"); // Display age in months
        
        // Find next due vaccine
        List<ScheduledDose> pendingDoses = vaxiTrackManager.getPendingDoses(patientId);
        if (!pendingDoses.isEmpty()) {
            ScheduledDose nextDose = pendingDoses.get(0); // Assuming the first one is the next due
            VaccineDose vaccineDose = vaxiTrackManager.getRepository().getVaccineDose(nextDose.getDoseId());
            if (vaccineDose != null) {
                VaccineDefinition vaccineDef = vaxiTrackManager.getRepository().getVaccineDefinition(vaccineDose.getVaccineDefId());
                if (vaccineDef != null) {
                    binding.textNextVaccine.setText("Next vaccine • " + vaccineDef.getVaccineName() + " - Dose " + vaccineDose.getDoseNumber());
                }
            } else {
                binding.textNextVaccine.setText("Next vaccine • Unknown");
            }
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            binding.textNextDue.setText("Due date • " + sdf.format(nextDose.getScheduledDate()));
        } else {
            binding.textNextVaccine.setText("No upcoming vaccines");
            binding.textNextDue.setText("");
        }
    }

    private void populateImmunizationTimeline() {
        // For demo, assume a patient ID
        String patientId = "P001"; // Example patient ID
        CarePlan carePlan = vaxiTrackManager.getCarePlan(patientId);

        binding.containerTimeline.removeAllViews();
        if (carePlan != null && carePlan.getScheduledDoses() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            for (ScheduledDose dose : carePlan.getScheduledDoses()) {
                VaccineDose vaccineDose = vaxiTrackManager.getRepository().getVaccineDose(dose.getDoseId());
                String vaccineName = "Unknown Vaccine";
                if (vaccineDose != null) {
                    VaccineDefinition vaccineDef = vaxiTrackManager.getRepository().getVaccineDefinition(vaccineDose.getVaccineDefId());
                    if (vaccineDef != null) {
                        vaccineName = vaccineDef.getVaccineName() + " - Dose " + vaccineDose.getDoseNumber();
                    }
                }

                String statusText = dose.getStatus().toString();
                if (dose.getScheduledDate() != null) {
                    statusText += " (" + sdf.format(dose.getScheduledDate()) + ")";
                }

                TextView textView = (TextView) LayoutInflater.from(requireContext())
                        .inflate(R.layout.simple_timeline_row, binding.containerTimeline, false);
                textView.setText(String.format("%s • %s", vaccineName, statusText));
                
                // Set text color based on status (for visualization)
                int colorResId;
                if (dose.getStatus() == DoseStatus.COMPLETED) {
                    colorResId = R.color.green_700;
                } else if (dose.getStatus() == DoseStatus.OVERDUE) {
                    colorResId = R.color.amber_700;
                } else if (dose.getStatus() == DoseStatus.DUE) {
                    colorResId = R.color.red_700;
                } else {
                    colorResId = R.color.black;
                }
                textView.setTextColor(getResources().getColor(colorResId, null));

                binding.containerTimeline.addView(textView);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

