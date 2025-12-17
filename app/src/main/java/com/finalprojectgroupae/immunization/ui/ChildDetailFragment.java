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
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.data.database.entity.CarePlanEntity;
import com.finalprojectgroupae.immunization.data.manager.VaxiTrackManager;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.data.model.VaccineDose;
import com.finalprojectgroupae.immunization.data.model.VaccineDefinition;
import com.finalprojectgroupae.immunization.data.model.enums.DoseStatus;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.repository.CarePlanRepository;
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
    private ChildRepository childRepository;
    private CarePlanRepository carePlanRepository;
    private Patient featuredPatient;
    private ChildEntity featuredChild;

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
        childRepository = new ChildRepository(requireContext());
        carePlanRepository = new CarePlanRepository(requireContext());
        loadPatientData();
        bindFeaturedChild();
        populateTimeline();
        setupViewHistoryButton();
    }
    
    private void loadPatientData() {
        try {
            // Try to load from VaxiTrackManager (Patient model)
            List<Patient> patients = vaxiTrackManager.getAllPatients();
            if (patients != null && !patients.isEmpty()) {
                featuredPatient = patients.get(0);
                featuredChild = null;
            } else {
                // Fallback to Room database (ChildEntity)
                featuredPatient = null;
                childRepository.getAllChildren(new ChildRepository.RepositoryCallback<List<ChildEntity>>() {
                    @Override
                    public void onSuccess(List<ChildEntity> children) {
                        if (children != null && !children.isEmpty()) {
                            featuredChild = children.get(0);
                            // Update UI on main thread
                            requireActivity().runOnUiThread(() -> {
                                bindFeaturedChild();
                                populateTimeline();
                            });
                        }
                    }

                    @Override
                    public void onError(Exception error) {
                        featuredChild = null;
                    }
                });
            }
        } catch (Exception e) {
            featuredPatient = null;
            featuredChild = null;
        }
    }
    
    private void setupViewHistoryButton() {
        // Show "View Immunization History" button for parents
        String role = new AuthManager(requireContext()).getActiveRole();
        if (AuthManager.ROLE_PARENT.equals(role) && (featuredPatient != null || featuredChild != null)) {
            // Add a button or make the timeline clickable
            binding.containerTimeline.setOnClickListener(v -> {
                String childId = null;
                if (featuredPatient != null) {
                    childId = featuredPatient.getPatientId();
                } else if (featuredChild != null) {
                    childId = featuredChild.id;
                }
                
                if (childId != null) {
                    Intent intent = new Intent(requireContext(), ViewImmunizationHistoryActivity.class);
                    intent.putExtra("childId", childId);
                    startActivity(intent);
                }
            });
        }
    }

    private void bindFeaturedChild() {
        if (featuredPatient != null) {
            // Load from Patient model (VaxiTrackRepository)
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
        } else if (featuredChild != null) {
            // Load from ChildEntity (Room database)
            binding.textChildName.setText(featuredChild.name != null ? featuredChild.name : "Unknown");
            
            // Parse caregiver info (format: "Name|Phone|Email|Address")
            String caregiver = "Unknown";
            if (featuredChild.caregiver != null && !featuredChild.caregiver.isEmpty()) {
                String[] parts = featuredChild.caregiver.split("\\|");
                caregiver = parts.length > 0 ? parts[0] : "Unknown";
            }
            binding.textCaregiver.setText(getString(R.string.label_caregiver) + ": " + caregiver);
            
            binding.textVillage.setText(getString(R.string.label_village) + ": " + 
                (featuredChild.village != null ? featuredChild.village : "N/A"));
            
            // Get next due vaccine from care plan
            String nextVaccine = featuredChild.dueVaccine != null ? featuredChild.dueVaccine : "No upcoming vaccines";
            String nextDue = featuredChild.dueDate != null ? featuredChild.dueDate : "N/A";
            
            // Try to get more accurate info from care plan
            carePlanRepository.getCarePlanByPatientId(featuredChild.id, new CarePlanRepository.RepositoryCallback<CarePlanEntity>() {
                @Override
                public void onSuccess(CarePlanEntity carePlan) {
                    if (carePlan != null && carePlan.nextDueVaccine != null) {
                        nextVaccine = carePlan.nextDueVaccine;
                        if (carePlan.nextDueDate > 0) {
                            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                            nextDue = dateFormat.format(new Date(carePlan.nextDueDate));
                        }
                        requireActivity().runOnUiThread(() -> {
                            binding.textNextVaccine.setText("Next vaccine • " + nextVaccine);
                            binding.textNextDue.setText("Due date • " + nextDue);
                        });
                    }
                }

                @Override
                public void onError(Exception error) {
                    // Use default values from ChildEntity
                }
            });
            
            binding.textNextVaccine.setText("Next vaccine • " + nextVaccine);
            binding.textNextDue.setText("Due date • " + nextDue);
        } else {
            // No data available
            binding.textChildName.setText("No child data available");
            binding.textCaregiver.setText(getString(R.string.label_caregiver) + ": N/A");
            binding.textVillage.setText(getString(R.string.label_village) + ": N/A");
            binding.textNextVaccine.setText("Next vaccine • N/A");
            binding.textNextDue.setText("Due date • N/A");
        }
    }

    private void populateTimeline() {
        binding.containerTimeline.removeAllViews();
        List<String> timeline = new ArrayList<>();
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        
        if (featuredPatient != null) {
            // Load timeline from Patient model (ScheduledDose)
            try {
                List<ScheduledDose> doses = vaxiTrackManager.getScheduledDoses(featuredPatient.getPatientId());
                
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
        } else if (featuredChild != null) {
            // Load timeline from ChildEntity (show basic info from care plan)
            try {
                carePlanRepository.getCarePlanByPatientId(featuredChild.id, new CarePlanRepository.RepositoryCallback<CarePlanEntity>() {
                    @Override
                    public void onSuccess(CarePlanEntity carePlan) {
                        if (carePlan != null && carePlan.nextDueVaccine != null) {
                            String vaccineName = carePlan.nextDueVaccine;
                            String dateStr = "N/A";
                            if (carePlan.nextDueDate > 0) {
                                dateStr = dateFormat.format(new Date(carePlan.nextDueDate));
                            }
                            String status = carePlan.status != null ? carePlan.status : "scheduled";
                            
                            timeline.add(vaccineName + " - " + dateStr + " (" + status + ")");
                            
                            requireActivity().runOnUiThread(() -> {
                                for (String entry : timeline) {
                                    TextView textView = (TextView) LayoutInflater.from(requireContext())
                                            .inflate(R.layout.simple_timeline_row, binding.containerTimeline, false);
                                    textView.setText(entry);
                                    binding.containerTimeline.addView(textView);
                                }
                            });
                        } else {
                            // No care plan, show basic info from ChildEntity
                            if (featuredChild.dueVaccine != null) {
                                timeline.add(featuredChild.dueVaccine + " - " + 
                                    (featuredChild.dueDate != null ? featuredChild.dueDate : "N/A") + 
                                    " (" + (featuredChild.status != null ? featuredChild.status : "scheduled") + ")");
                            }
                        }
                    }

                    @Override
                    public void onError(Exception error) {
                        // Fallback to ChildEntity data
                        if (featuredChild.dueVaccine != null) {
                            timeline.add(featuredChild.dueVaccine + " - " + 
                                (featuredChild.dueDate != null ? featuredChild.dueDate : "N/A") + 
                                " (" + (featuredChild.status != null ? featuredChild.status : "scheduled") + ")");
                        }
                    }
                });
            } catch (Exception e) {
                timeline.add("Error loading timeline");
            }
        }
        
        // Render timeline entries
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

