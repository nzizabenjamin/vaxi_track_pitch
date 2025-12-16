package com.finalprojectgroupae.immunization.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.ViewImmunizationHistoryActivity;
import com.finalprojectgroupae.immunization.app.VaxiTrackApplication;
import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.data.manager.VaxiTrackManager;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.data.model.VaccineDose;
import com.finalprojectgroupae.immunization.data.model.VaccineDefinition;
import com.finalprojectgroupae.immunization.data.model.enums.DoseStatus;
import com.finalprojectgroupae.immunization.databinding.FragmentChildDetailBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChildDetailFragment extends Fragment {

    public static final String TAG = "ChildDetailFragment";

    private FragmentChildDetailBinding binding;
    private VaxiTrackManager vaxiTrackManager;
    private Patient featuredPatient;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChildDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vaxiTrackManager = VaxiTrackApplication.getVaxiTrackManager();
        loadPatientData();
        bindFeaturedChild();
        populateTimeline();
        setupViewHistoryButton();
    }
    
    private void loadPatientData() {
        try {
            List<Patient> patients = vaxiTrackManager.getAllPatients();
            if (patients != null && !patients.isEmpty()) {
                featuredPatient = patients.get(0);
            }
        } catch (Exception e) {
            featuredPatient = null;
        }
    }
    
    private void setupViewHistoryButton() {
        // Show "View Immunization History" button for parents
        String role = new AuthManager(requireContext()).getActiveRole();
        if (AuthManager.ROLE_PARENT.equals(role) && featuredPatient != null) {
            // Add a button or make the timeline clickable
            binding.containerTimeline.setOnClickListener(v -> {
                if (featuredPatient != null) {
                    Intent intent = new Intent(requireContext(), ViewImmunizationHistoryActivity.class);
                    intent.putExtra("childId", featuredPatient.getPatientId());
                    startActivity(intent);
                }
            });
        }
    }

    private void bindFeaturedChild() {
        if (featuredPatient == null) {
            return;
        }
        
        binding.textChildName.setText(featuredPatient.getFirstName() + " " + featuredPatient.getLastName());
        
        // Get guardian info
        com.finalprojectgroupae.immunization.data.model.Guardian guardian = 
            vaxiTrackManager.getRepository().getGuardian(featuredPatient.getGuardianId());
        String caregiver = guardian != null ? 
            guardian.getFirstName() + " " + guardian.getLastName() : "Unknown";
        binding.textCaregiver.setText(getString(R.string.label_caregiver) + ": " + caregiver);
        
        binding.textVillage.setText(getString(R.string.label_village) + ": N/A");
        
        // Get next due vaccine
        List<ScheduledDose> doses = vaxiTrackManager.getScheduledDoses(featuredPatient.getPatientId());
        String nextVaccine = "No upcoming vaccines";
        String nextDue = "N/A";
        Date now = new Date();
        
        for (ScheduledDose dose : doses) {
            if (dose.getScheduledDate() != null && 
                (dose.getScheduledDate().after(now) || dose.getScheduledDate().equals(now)) &&
                dose.getStatus() != DoseStatus.COMPLETED) {
                VaccineDose vaccineDose = vaxiTrackManager.getRepository().getVaccineDose(dose.getDoseId());
                if (vaccineDose != null) {
                    VaccineDefinition vaccineDef = vaxiTrackManager.getRepository().getVaccineDefinition(vaccineDose.getVaccineDefId());
                    nextVaccine = vaccineDef != null ? vaccineDef.getVaccineName() : "Vaccine";
                }
                SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                nextDue = dateFormat.format(dose.getScheduledDate());
                break;
            }
        }
        
        binding.textNextVaccine.setText("Next vaccine • " + nextVaccine);
        binding.textNextDue.setText("Due date • " + nextDue);
    }

    private void populateTimeline() {
        if (featuredPatient == null) {
            return;
        }
        
        binding.containerTimeline.removeAllViews();
        List<String> timeline = new ArrayList<>();
        
        try {
            List<ScheduledDose> doses = vaxiTrackManager.getScheduledDoses(featuredPatient.getPatientId());
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            
            for (ScheduledDose dose : doses) {
                VaccineDose vaccineDose = vaxiTrackManager.getRepository().getVaccineDose(dose.getDoseId());
                if (vaccineDose != null) {
                    VaccineDefinition vaccineDef = vaxiTrackManager.getRepository().getVaccineDefinition(vaccineDose.getVaccineDefId());
                    String vaccineName = vaccineDef != null ? vaccineDef.getVaccineName() : "Vaccine";
                    String dateStr = dose.getScheduledDate() != null ? dateFormat.format(dose.getScheduledDate()) : "N/A";
                    String status = dose.getStatus().toString();
                    
                    timeline.add(vaccineName + " - " + dateStr + " (" + status + ")");
                }
            }
        } catch (Exception e) {
            timeline.add("Error loading timeline");
        }
        
        for (String entry : timeline) {
            TextView textView = (TextView) LayoutInflater.from(requireContext())
                    .inflate(R.layout.simple_timeline_row, binding.containerTimeline, false);
            textView.setText(entry);
            binding.containerTimeline.addView(textView);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

