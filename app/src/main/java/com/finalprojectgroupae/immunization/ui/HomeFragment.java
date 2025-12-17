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
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.databinding.FragmentHomeBinding;
import com.finalprojectgroupae.immunization.ui.adapters.ChildRosterAdapter;
import com.finalprojectgroupae.immunization.data.repository.CarePlanRepository;
import com.finalprojectgroupae.immunization.data.database.entity.CarePlanEntity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public class HomeFragment extends Fragment {

    public static final String TAG = "HomeFragment";

    private FragmentHomeBinding binding;
    private ChildRosterAdapter rosterAdapter;
    private VaxiTrackManager vaxiTrackManager;
    private ChildRepository childRepository;
    private CarePlanRepository carePlanRepository;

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
        childRepository = new ChildRepository(requireContext());
        carePlanRepository = new CarePlanRepository(requireContext());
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
            } else if (AuthManager.ROLE_CHW.equals(role)) {
                // For CHW, get patients they created
                String username = authManager.getActiveUsername();
                if (username != null) {
                    com.finalprojectgroupae.immunization.data.model.User user =
                            vaxiTrackManager.getUserService().getUserByUsername(username);
                    if (user != null) {
                        patients = vaxiTrackManager.getPatientsByCHW(user.getUserId());
                    }
                }
            } else if (AuthManager.ROLE_ADMIN.equals(role)) {
                // Admin sees all patients
                patients = vaxiTrackManager.getAllPatients();
            }
            
            // Convert Patient to Child for adapter (temporary compatibility)
            if (patients != null && !patients.isEmpty()) {
                rosterAdapter.submitList(convertPatientsToChildren(patients));
            } else {
                // Fallback: load children stored via Room ChildRepository (e.g., created from CarePlanActivity)
                List<com.finalprojectgroupae.immunization.data.model.Child> roomChildren = loadChildrenFromRoom();
                rosterAdapter.submitList(roomChildren);
            }

            // Debug visibility: log what we loaded
            android.util.Log.d(TAG, "Loaded patients for role=" + role + ": " + patients.size());
        } catch (Exception e) {
            // If error, show empty list
            rosterAdapter.submitList(new ArrayList<>());
            android.util.Log.e(TAG, "Failed to load patients", e);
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
            
            // Create Child object for compatibility (Child is immutable)
            int months = patient.getAgeInMonths();
            int statusColorRes = R.color.colorPrimary;

            com.finalprojectgroupae.immunization.data.model.Child child =
                    new com.finalprojectgroupae.immunization.data.model.Child(
                            patient.getPatientId(),
                            patient.getFirstName() + " " + patient.getLastName(),
                            caregiver,
                            "N/A", // Village not tracked on Patient
                            dueVaccine,
                            dueDate,
                            "Active",
                            months,
                            statusColorRes
                    );

            children.add(child);
        }
        
        return children;
    }

    /**
     * Loads children from the Room ChildRepository (used by CarePlanActivity),
     * maps them to the Child UI model for display compatibility.
     */
    private List<com.finalprojectgroupae.immunization.data.model.Child> loadChildrenFromRoom() {
        List<com.finalprojectgroupae.immunization.data.model.Child> children = new ArrayList<>();
        final CountDownLatch latch = new CountDownLatch(1);
        final List<ChildEntity> roomChildren = new ArrayList<>();

        childRepository.getAllChildren(new ChildRepository.RepositoryCallback<List<ChildEntity>>() {
            @Override
            public void onSuccess(List<ChildEntity> result) {
                if (result != null) {
                    roomChildren.addAll(result);
                }
                latch.countDown();
            }

            @Override
            public void onError(Exception error) {
                latch.countDown();
            }
        });

        try {
            latch.await(1, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) { }

        for (ChildEntity entity : roomChildren) {
            // Try to enrich due info from care plan if available
            String dueVaccine = entity.dueVaccine != null ? entity.dueVaccine : "No upcoming vaccines";
            String dueDate = entity.dueDate != null ? entity.dueDate : "N/A";

            CarePlanEntity plan = fetchCarePlanSync(entity.id);
            if (plan != null) {
                if (plan.nextDueVaccine != null) {
                    dueVaccine = plan.nextDueVaccine;
                }
                if (plan.nextDueDate > 0) {
                    java.text.SimpleDateFormat df = new java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault());
                    dueDate = df.format(new java.util.Date(plan.nextDueDate));
                }
            }

            com.finalprojectgroupae.immunization.data.model.Child child =
                    new com.finalprojectgroupae.immunization.data.model.Child(
                            entity.id,
                            entity.name,
                            entity.caregiver != null ? entity.caregiver : "Unknown",
                            entity.village != null ? entity.village : "N/A",
                            dueVaccine,
                            dueDate,
                            entity.status != null ? entity.status : "Active",
                            entity.months,
                            entity.statusColorRes != 0 ? entity.statusColorRes : R.color.colorPrimary
                    );
            children.add(child);
        }

        android.util.Log.d(TAG, "Loaded children from Room: " + children.size());
        return children;
    }

    private CarePlanEntity fetchCarePlanSync(String childId) {
        final CountDownLatch latch = new CountDownLatch(1);
        final CarePlanEntity[] holder = new CarePlanEntity[1];
        carePlanRepository.getCarePlanByPatientId(childId, new CarePlanRepository.RepositoryCallback<CarePlanEntity>() {
            @Override
            public void onSuccess(CarePlanEntity result) {
                holder[0] = result;
                latch.countDown();
            }

            @Override
            public void onError(Exception error) {
                latch.countDown();
            }
        });
        try {
            latch.await(1, TimeUnit.SECONDS);
        } catch (InterruptedException ignored) { }
        return holder[0];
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

