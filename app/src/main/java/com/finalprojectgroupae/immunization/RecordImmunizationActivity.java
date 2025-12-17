package com.finalprojectgroupae.immunization;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.finalprojectgroupae.immunization.app.VaxiTrackApplication;
import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.data.database.entity.ImmunizationEntity;
import com.finalprojectgroupae.immunization.data.manager.VaxiTrackManager;
import com.finalprojectgroupae.immunization.data.model.Immunization;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.data.model.VaccineDose;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.repository.ImmunizationRepository;
import com.finalprojectgroupae.immunization.data.service.MedicalValidationService;
import com.finalprojectgroupae.immunization.databinding.ActivityRecordImmunizationBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Activity for CHW to record immunization/vaccination details.
 * Implements the "Record Immunization" use case.
 */
public class RecordImmunizationActivity extends AppCompatActivity {

    private ActivityRecordImmunizationBinding binding;
    private ImmunizationRepository immunizationRepository;
    private ChildRepository childRepository;
    private VaxiTrackManager vaxiTrackManager;
    private MedicalValidationService medicalValidationService;
    private AuthManager authManager;
    private String selectedChildId;
    private List<String> childNames;
    private List<String> childIds;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(this);
        super.onCreate(savedInstanceState);
        binding = ActivityRecordImmunizationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Record Immunization");
        }

        immunizationRepository = new ImmunizationRepository(this);
        childRepository = new ChildRepository(this);
        vaxiTrackManager = VaxiTrackApplication.getVaxiTrackManager();
        medicalValidationService = new MedicalValidationService();
        authManager = new AuthManager(this);

        // Get child ID from intent if available
        selectedChildId = getIntent().getStringExtra("childId");

        setupVaccineSpinner();
        loadChildren();
        setupListeners();
    }

    private void setupVaccineSpinner() {
        String[] vaccines = {
            "BCG",
            "OPV-0",
            "OPV-1",
            "OPV-2",
            "OPV-3",
            "Penta-1",
            "Penta-2",
            "Penta-3",
            "PCV-1",
            "PCV-2",
            "PCV-3",
            "Rota-1",
            "Rota-2",
            "Measles-1",
            "Measles-2",
            "Yellow Fever"
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, vaccines);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerVaccine.setAdapter(adapter);
    }

    private void loadChildren() {
        childNames = new ArrayList<>();
        childIds = new ArrayList<>();
        childRepository.getAllChildren(new ChildRepository.RepositoryCallback<List<com.finalprojectgroupae.immunization.data.database.entity.ChildEntity>>() {
            @Override
            public void onSuccess(List<com.finalprojectgroupae.immunization.data.database.entity.ChildEntity> children) {
                runOnUiThread(() -> {
                    for (com.finalprojectgroupae.immunization.data.database.entity.ChildEntity child : children) {
                        childNames.add(child.name);
                        childIds.add(child.id);
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(RecordImmunizationActivity.this,
                        android.R.layout.simple_spinner_item, childNames);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.spinnerChild.setAdapter(adapter);

                    // Select child if passed via intent
                    if (selectedChildId != null && childIds.contains(selectedChildId)) {
                        int index = childIds.indexOf(selectedChildId);
                        binding.spinnerChild.setSelection(index);
                    }
                });
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    Toast.makeText(RecordImmunizationActivity.this,
                        "Error loading children: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void setupListeners() {
        binding.checkboxAdverseEvent.setOnCheckedChangeListener((buttonView, isChecked) -> {
            binding.layoutAdverseEventDescription.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        });

        binding.btnRecord.setOnClickListener(v -> recordImmunization());
    }

    private void recordImmunization() {
        // Validate inputs
        if (binding.spinnerChild.getSelectedItemPosition() == -1) {
            Toast.makeText(this, "Please select a child", Toast.LENGTH_SHORT).show();
            return;
        }

        String vaccineName = (String) binding.spinnerVaccine.getSelectedItem();
        if (TextUtils.isEmpty(vaccineName)) {
            Toast.makeText(this, "Please select a vaccine", Toast.LENGTH_SHORT).show();
            return;
        }

        String lotNumber = binding.inputLotNumber.getText() != null ?
            binding.inputLotNumber.getText().toString().trim() : "";

        int selectedChildIndex = binding.spinnerChild.getSelectedItemPosition();
        String childId = childIds.get(selectedChildIndex);

        // Get CHW user ID for validation
        String chwUsername = authManager.getActiveUsername();
        if (chwUsername == null) {
            Toast.makeText(this, "Error: User not authenticated", Toast.LENGTH_SHORT).show();
            return;
        }

        // Try to find Patient record (unified model)
        Patient patient = null;
        try {
            List<Patient> patients = vaxiTrackManager.getAllPatients();
            for (Patient p : patients) {
                // Try to match by ID or name
                if (p.getPatientId().equals(childId)) {
                    patient = p;
                    break;
                }
            }
        } catch (Exception e) {
            // Patient not found in VaxiTrackRepository, will use ChildEntity
        }

        // Medical validation if Patient exists
        if (patient != null) {
            try {
                // Get vaccine dose information
                String vaccineCode = getVaccineCode(vaccineName);
                VaccineDose vaccineDose = findVaccineDoseByCode(vaccineCode);
                
                // Get scheduled doses
                List<ScheduledDose> scheduledDoses = vaxiTrackManager.getScheduledDoses(patient.getPatientId());
                ScheduledDose matchingScheduledDose = null;
                for (ScheduledDose sd : scheduledDoses) {
                    VaccineDose sdVaccineDose = vaxiTrackManager.getRepository().getVaccineDose(sd.getDoseId());
                    if (sdVaccineDose != null && sdVaccineDose.getVaccineDefId().equals(vaccineDose != null ? vaccineDose.getVaccineDefId() : "")) {
                        matchingScheduledDose = sd;
                        break;
                    }
                }
                
                // Get previous immunizations
                List<Immunization> previousImmunizations = vaxiTrackManager.getRepository().getImmunizationsByPatientId(patient.getPatientId());
                
                // Perform medical validation
                MedicalValidationService.ValidationResult validation = 
                    medicalValidationService.validateBeforeImmunization(
                        patient, vaccineDose, matchingScheduledDose, previousImmunizations, lotNumber
                    );
                
                if (validation.isError()) {
                    Toast.makeText(this, "Medical Validation Failed: " + validation.getMessage(), 
                        Toast.LENGTH_LONG).show();
                    return;
                }
                
                if (validation.isWarning()) {
                    // Show warning but allow proceeding
                    android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
                    builder.setTitle("Medical Warning");
                    builder.setMessage(validation.getMessage() + "\n\nDo you want to proceed?");
                    builder.setPositiveButton("Proceed", (dialog, which) -> {
                        proceedWithImmunization(childId, vaccineName, lotNumber, patient, matchingScheduledDose, chwUsername);
                    });
                    builder.setNegativeButton("Cancel", null);
                    builder.show();
                    return;
                }
            } catch (Exception e) {
                // If validation fails, proceed with warning
                android.util.Log.e("RecordImmunization", "Validation error: " + e.getMessage());
            }
        }

        // Proceed with immunization recording
        proceedWithImmunization(childId, vaccineName, lotNumber, patient, null, chwUsername);
    }
    
    private void proceedWithImmunization(String childId, String vaccineName, String lotNumber,
                                        Patient patient, ScheduledDose scheduledDose, String chwUsername) {
        String vaccineCode = getVaccineCode(vaccineName);
        
        // Create immunization entity for Room database
        ImmunizationEntity immunizationEntity = new ImmunizationEntity();
        immunizationEntity.childId = childId;
        immunizationEntity.vaccineName = vaccineName;
        immunizationEntity.vaccineCode = vaccineCode;
        immunizationEntity.administeredOn = System.currentTimeMillis();
        immunizationEntity.lotNumber = lotNumber;
        immunizationEntity.adverseEvent = binding.checkboxAdverseEvent.isChecked();
        
        if (immunizationEntity.adverseEvent) {
            String description = binding.inputAdverseEventDescription.getText() != null ?
                binding.inputAdverseEventDescription.getText().toString().trim() : "";
            immunizationEntity.adverseEventDescription = description;
        }

        // Save to Room database
        immunizationRepository.insertImmunization(immunizationEntity, new ImmunizationRepository.RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // Also save to VaxiTrackRepository if Patient exists (unified model)
                if (patient != null) {
                    try {
                        com.finalprojectgroupae.immunization.data.model.User chwUser = 
                            vaxiTrackManager.getUserService().getUserByUsername(chwUsername);
                        if (chwUser != null) {
                            String scheduledDoseId = scheduledDose != null ? scheduledDose.getScheduledDoseId() : null;
                            vaxiTrackManager.recordImmunization(
                                chwUser.getUserId(),
                                patient.getPatientId(),
                                scheduledDoseId,
                                vaccineCode,
                                lotNumber
                            );
                        }
                    } catch (Exception e) {
                        android.util.Log.e("RecordImmunization", "Error syncing to VaxiTrackRepository: " + e.getMessage());
                    }
                }
                
                runOnUiThread(() -> {
                    Toast.makeText(RecordImmunizationActivity.this,
                        "Immunization recorded successfully", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    Toast.makeText(RecordImmunizationActivity.this,
                        "Error recording immunization: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    private VaccineDose findVaccineDoseByCode(String vaccineCode) {
        try {
            List<VaccineDose> allDoses = vaxiTrackManager.getRepository().getAllVaccineDoses();
            for (VaccineDose dose : allDoses) {
                // This is simplified - in production, would match by vaccine code properly
                if (dose.getDoseId() != null) {
                    return dose;
                }
            }
        } catch (Exception e) {
            // Return null if not found
        }
        return null;
    }

    private String getVaccineCode(String vaccineName) {
        // Map vaccine names to CVX codes (simplified)
        switch (vaccineName) {
            case "BCG": return "19";
            case "OPV-0": return "02";
            case "OPV-1": return "02";
            case "OPV-2": return "02";
            case "OPV-3": return "02";
            case "Penta-1": return "110";
            case "Penta-2": return "110";
            case "Penta-3": return "110";
            case "PCV-1": return "133";
            case "PCV-2": return "133";
            case "PCV-3": return "133";
            case "Rota-1": return "116";
            case "Rota-2": return "116";
            case "Measles-1": return "05";
            case "Measles-2": return "05";
            case "Yellow Fever": return "17";
            default: return "00";
        }
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}

