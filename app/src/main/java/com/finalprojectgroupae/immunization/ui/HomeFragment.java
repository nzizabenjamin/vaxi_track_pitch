package com.finalprojectgroupae.immunization.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.finalprojectgroupae.immunization.MainActivity;
import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.app.VaxiTrackApplication;
import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.data.manager.VaxiTrackManager;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.databinding.FragmentHomeBinding;
import com.finalprojectgroupae.immunization.ui.adapters.ChildRosterAdapter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    public static final String TAG = "HomeFragment";

    private FragmentHomeBinding binding;
    private ChildRosterAdapter rosterAdapter;
    private VaxiTrackManager vaxiTrackManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        vaxiTrackManager = VaxiTrackApplication.getVaxiTrackManager();
        setupRecyclerView();
        populateHeroCard();
        setupListeners();
    }

    private void setupRecyclerView() {
        rosterAdapter = new ChildRosterAdapter();
        binding.recyclerChildren.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerChildren.setAdapter(rosterAdapter);
        loadPatients();
    }

    private void loadPatients() {
        try {
            AuthManager authManager = new AuthManager(requireContext());
            String role = authManager.getActiveRole();
            
            List<Patient> patients = new ArrayList<>();
            
            if (AuthManager.ROLE_PARENT.equals(role)) {
                // For parents, get their children via guardian
                // Get user ID from username, then guardian, then patients
                String username = authManager.getActiveUsername();
                if (username != null) {
                    com.finalprojectgroupae.immunization.data.model.User user = 
                        vaxiTrackManager.getUserService().getUserByUsername(username);
                    if (user != null) {
                        com.finalprojectgroupae.immunization.data.model.Guardian guardian = 
                            vaxiTrackManager.getRepository().getGuardianByUserId(user.getUserId());
                        if (guardian != null) {
                            patients = vaxiTrackManager.getPatientsByGuardian(guardian.getGuardianId());
                        }
                    }
                }
            } else if (AuthManager.ROLE_CHW.equals(role) || AuthManager.ROLE_ADMIN.equals(role)) {
                // For CHW/Admin, get all patients
                patients = vaxiTrackManager.getAllPatients();
            }
            
            // Convert Patient to Child for adapter (temporary compatibility)
            rosterAdapter.submitList(convertPatientsToChildren(patients));
        } catch (Exception e) {
            // If error, show empty list
            rosterAdapter.submitList(new ArrayList<>());
        }
    }

    private List<com.finalprojectgroupae.immunization.data.model.Child> convertPatientsToChildren(List<Patient> patients) {
        List<com.finalprojectgroupae.immunization.data.model.Child> children = new ArrayList<>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        
        for (Patient patient : patients) {
            // Get next due vaccine
            List<ScheduledDose> scheduledDoses = vaxiTrackManager.getScheduledDoses(patient.getPatientId());
            String dueVaccine = "No upcoming vaccines";
            String dueDate = "N/A";
            
            Date now = new Date();
            for (ScheduledDose dose : scheduledDoses) {
                if (dose.getScheduledDate().after(now) || dose.getScheduledDate().equals(now)) {
                    dueVaccine = "Vaccine due";
                    dueDate = dateFormat.format(dose.getScheduledDate());
                    break;
                }
            }
            
            // Get guardian info
            com.finalprojectgroupae.immunization.data.model.Guardian guardian = 
                vaxiTrackManager.getRepository().getGuardian(patient.getGuardianId());
            String caregiver = guardian != null ? 
                guardian.getFirstName() + " " + guardian.getLastName() : "Unknown";
            
            // Create Child object for compatibility
            com.finalprojectgroupae.immunization.data.model.Child child = 
                new com.finalprojectgroupae.immunization.data.model.Child();
            child.setId(patient.getPatientId());
            child.setName(patient.getFirstName() + " " + patient.getLastName());
            child.setDueVaccine(dueVaccine);
            child.setDueDate(dueDate);
            child.setCaregiver(caregiver);
            child.setVillage("N/A"); // Village not in Patient model
            child.setStatus("Active");
            
            children.add(child);
        }
        
        return children;
    }

    private void populateHeroCard() {
        try {
            List<Patient> patients = vaxiTrackManager.getAllPatients();
            if (patients != null && !patients.isEmpty()) {
                Patient featured = patients.get(0);
                List<ScheduledDose> doses = vaxiTrackManager.getScheduledDoses(featured.getPatientId());
                
                String vaccineInfo = "No upcoming vaccines";
                if (!doses.isEmpty()) {
                    vaccineInfo = "Vaccine scheduled";
                }
                
                binding.heroTitle.setText("Patient outreach");
                binding.heroSubtitle.setText(featured.getFirstName() + " " + featured.getLastName() + " • " + vaccineInfo);
            }
        } catch (Exception e) {
            // If error, leave hero card empty
        }
    }

    private void setupListeners() {
        binding.heroCta.setOnClickListener(view -> {
            if (requireActivity() instanceof MainActivity) {
                ((MainActivity) requireActivity()).navigateToTab(R.id.nav_schedule);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

