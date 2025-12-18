package com.finalprojectgroupae.immunization;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.finalprojectgroupae.immunization.data.ImmunizationScheduleManager;
import com.finalprojectgroupae.immunization.data.api.ApiClient;
import com.finalprojectgroupae.immunization.data.api.FhirApiService;
import com.finalprojectgroupae.immunization.data.api.model.FhirCarePlan;
import com.finalprojectgroupae.immunization.data.database.entity.CarePlanEntity;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.data.model.CarePlan;
import com.finalprojectgroupae.immunization.data.repository.CarePlanRepository;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.databinding.ActivityCarePlanBinding;
import com.finalprojectgroupae.immunization.ui.adapters.CarePlanAdapter;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity for CHW to create and view care plans based on WHO Immunization Guidelines.
 * 
 * WHO Recommended Schedule:
 * - Birth: BCG, Hepatitis B, OPV-0
 * - 6 weeks: Pentavalent-1, OPV-1, PCV-1, Rotavirus-1
 * - 10 weeks: Pentavalent-2, OPV-2, PCV-2, Rotavirus-2
 * - 14 weeks: Pentavalent-3, OPV-3, PCV-3, Rotavirus-3, IPV-1
 * - 9 months: Measles-1, Yellow Fever, Vitamin A
 * - 15-18 months: Measles-2, DTP Booster
 * 
 * Implements FHIR CarePlan resource for interoperability.
 */
public class CarePlanActivity extends AppCompatActivity {

    private ActivityCarePlanBinding binding;
    private CarePlanRepository carePlanRepository;
    private ChildRepository childRepository;
    private FhirApiService fhirApiService;
    private CarePlanAdapter adapter;
    private List<ChildEntity> childList;
    private List<String> childNames;
    private List<String> childIds;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
    private SimpleDateFormat fhirDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void attachBaseContext(android.content.Context newBase) {
        super.attachBaseContext(com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(newBase));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityCarePlanBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Care Plans");
        }

        carePlanRepository = new CarePlanRepository(this);
        childRepository = new ChildRepository(this);
        fhirApiService = ApiClient.getApiService();
        childList = new ArrayList<>();

        setupStatusSpinner();
        setupRecyclerView();
        loadChildren();
        loadCarePlans();
        setupListeners();
    }

    private void setupStatusSpinner() {
        String[] statuses = {"active", "completed", "on-hold", "revoked"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, statuses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerStatus.setAdapter(adapter);
    }

    private void setupRecyclerView() {
        adapter = new CarePlanAdapter(new ArrayList<>());
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
    }

    private void loadChildren() {
        childNames = new ArrayList<>();
        childIds = new ArrayList<>();
        childRepository.getAllChildren(new ChildRepository.RepositoryCallback<List<ChildEntity>>() {
            @Override
            public void onSuccess(List<ChildEntity> children) {
                runOnUiThread(() -> {
                    childList.clear();
                    childList.addAll(children);
                    for (ChildEntity child : children) {
                        childNames.add(child.name);
                        childIds.add(child.id);
                    }
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(CarePlanActivity.this,
                        android.R.layout.simple_spinner_item, childNames);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.spinnerChild.setAdapter(adapter);
                });
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    Toast.makeText(CarePlanActivity.this, 
                        "Error loading children", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void loadCarePlans() {
        carePlanRepository.getAllCarePlans(new CarePlanRepository.RepositoryCallback<List<CarePlanEntity>>() {
            @Override
            public void onSuccess(List<CarePlanEntity> carePlans) {
                runOnUiThread(() -> {
                    List<CarePlan> items = new ArrayList<>();
                    
                    for (CarePlanEntity entity : carePlans) {
                        CarePlan carePlan = new CarePlan();
                        carePlan.setCarePlanId(entity.carePlanId);
                        carePlan.setPatientId(entity.patientId);
                        carePlan.setStatus(entity.status);
                        carePlan.setNextDueVaccine(entity.nextDueVaccine);
                        if (entity.nextDueDate > 0) {
                            carePlan.setNextDueDate(dateFormat.format(new Date(entity.nextDueDate)));
                        }
                        carePlan.setNotes(entity.notes);
                        
                        // Get patient name
                        for (int i = 0; i < childIds.size(); i++) {
                            if (childIds.get(i).equals(entity.patientId)) {
                                carePlan.setPatientName(childNames.get(i));
                                break;
                            }
                        }
                        
                        items.add(carePlan);
                    }
                    
                    adapter.updateItems(items);
                    
                    if (items.isEmpty()) {
                        binding.emptyState.setVisibility(View.VISIBLE);
                    } else {
                        binding.emptyState.setVisibility(View.GONE);
                    }
                });
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    Toast.makeText(CarePlanActivity.this,
                        "Error loading care plans", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void setupListeners() {
        binding.btnCreate.setOnClickListener(v -> createCarePlan());
        binding.btnViewSchedule.setOnClickListener(v -> showWHOSchedule());
        binding.btnAutoGenerate.setOnClickListener(v -> autoGenerateCarePlan());
        binding.btnTrackDoses.setOnClickListener(v -> openImmunizationTracking());
    }

    /**
     * Opens the Immunization Tracking activity with checkboxes for tracking doses
     */
    private void openImmunizationTracking() {
        if (binding.spinnerChild.getSelectedItemPosition() == -1 || childList.isEmpty()) {
            Toast.makeText(this, "Please select a child first", Toast.LENGTH_SHORT).show();
            return;
        }

        int childIndex = binding.spinnerChild.getSelectedItemPosition();
        if (childIndex >= childIds.size()) {
            Toast.makeText(this, "Invalid child selection", Toast.LENGTH_SHORT).show();
            return;
        }

        String childId = childIds.get(childIndex);
        android.content.Intent intent = new android.content.Intent(this, ImmunizationTrackingActivity.class);
        intent.putExtra(ImmunizationTrackingActivity.EXTRA_CHILD_ID, childId);
        startActivity(intent);
    }

    /**
     * Shows the WHO standard immunization schedule
     */
    private void showWHOSchedule() {
        StringBuilder schedule = new StringBuilder();
        schedule.append("WHO Recommended Immunization Schedule:\n\n");
        
        ImmunizationScheduleManager.ScheduledVaccine[] vaccines = 
            ImmunizationScheduleManager.getWHOSchedule();
        
        String currentAge = "";
        for (ImmunizationScheduleManager.ScheduledVaccine vaccine : vaccines) {
            String ageLabel;
            if (vaccine.ageInWeeks == 0) {
                ageLabel = "At Birth";
            } else if (vaccine.ageInMonths < 3) {
                ageLabel = vaccine.ageInWeeks + " weeks";
            } else {
                ageLabel = vaccine.ageInMonths + " months";
            }
            
            if (!ageLabel.equals(currentAge)) {
                if (!currentAge.isEmpty()) schedule.append("\n");
                schedule.append("📅 ").append(ageLabel).append(":\n");
                currentAge = ageLabel;
            }
            
            schedule.append("   • ").append(vaccine.vaccineName);
            if (!vaccine.doseNumber.equals("1") || vaccine.vaccineCode.contains("-")) {
                schedule.append(" (Dose ").append(vaccine.doseNumber).append(")");
            }
            schedule.append("\n");
        }
        
        new AlertDialog.Builder(this)
            .setTitle("WHO Immunization Schedule")
            .setMessage(schedule.toString())
            .setPositiveButton("OK", null)
            .show();
    }

    /**
     * Auto-generates a care plan based on WHO schedule for selected child
     */
    private void autoGenerateCarePlan() {
        if (binding.spinnerChild.getSelectedItemPosition() == -1 || childList.isEmpty()) {
            Toast.makeText(this, "Please select a child", Toast.LENGTH_SHORT).show();
            return;
        }

        int childIndex = binding.spinnerChild.getSelectedItemPosition();
        if (childIndex >= childList.size()) {
            Toast.makeText(this, "Invalid child selection", Toast.LENGTH_SHORT).show();
            return;
        }

        ChildEntity child = childList.get(childIndex);
        
        // Parse birth date
        Date birthDate;
        if (child.birthDate != null && !child.birthDate.isEmpty()) {
            try {
                birthDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(child.birthDate);
            } catch (Exception e) {
                // Default to 3 months ago if no birth date
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.MONTH, -3);
                birthDate = cal.getTime();
            }
        } else {
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MONTH, -3);
            birthDate = cal.getTime();
        }

        // Get completed vaccines (empty for new child)
        List<String> completedVaccines = new ArrayList<>();
        
        // Get next due vaccine
        ImmunizationScheduleManager.ScheduledVaccine nextVaccine = 
            ImmunizationScheduleManager.getNextDueVaccine(birthDate, completedVaccines);
        
        if (nextVaccine == null) {
            Toast.makeText(this, "All vaccines are up to date!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get all pending vaccines for display
        List<ImmunizationScheduleManager.ScheduledVaccine> pending = 
            ImmunizationScheduleManager.getPendingVaccines(birthDate, completedVaccines);
        
        // Build notes with full schedule
        StringBuilder notes = new StringBuilder();
        notes.append("WHO Schedule - Auto-generated\n");
        notes.append("Birth Date: ").append(dateFormat.format(birthDate)).append("\n\n");
        notes.append("Pending Vaccines:\n");
        
        int count = 0;
        for (ImmunizationScheduleManager.ScheduledVaccine vaccine : pending) {
            if (count < 5) { // Show first 5
                notes.append("• ").append(vaccine.vaccineName)
                     .append(" - Due: ").append(dateFormat.format(vaccine.dueDate))
                     .append(" [").append(vaccine.status.toUpperCase()).append("]\n");
            }
            count++;
        }
        if (count > 5) {
            notes.append("... and ").append(count - 5).append(" more vaccines\n");
        }

        // Set form values
        binding.inputNextDueVaccine.setText(nextVaccine.vaccineName + " (Dose " + nextVaccine.doseNumber + ")");
        binding.inputNotes.setText(notes.toString());
        
        // Set status based on vaccine status
        if (nextVaccine.status.equals("overdue")) {
            binding.spinnerStatus.setSelection(0); // active (urgent)
        } else {
            binding.spinnerStatus.setSelection(0); // active
        }

        Toast.makeText(this, "Schedule generated! Review and create the care plan.", Toast.LENGTH_LONG).show();
    }

    private void createCarePlan() {
        if (binding.spinnerChild.getSelectedItemPosition() == -1) {
            Toast.makeText(this, "Please select a child", Toast.LENGTH_SHORT).show();
            return;
        }

        String status = (String) binding.spinnerStatus.getSelectedItem();
        String nextDueVaccine = binding.inputNextDueVaccine.getText() != null ?
            binding.inputNextDueVaccine.getText().toString().trim() : "";
        String notes = binding.inputNotes.getText() != null ?
            binding.inputNotes.getText().toString().trim() : "";

        if (nextDueVaccine.isEmpty()) {
            Toast.makeText(this, "Please enter next due vaccine or use Auto-Generate", Toast.LENGTH_SHORT).show();
            return;
        }

        int childIndex = binding.spinnerChild.getSelectedItemPosition();
        String childId = childIds.get(childIndex);
        String childName = childNames.get(childIndex);

        // Check if care plan already exists
        carePlanRepository.getCarePlanByPatientId(childId, new CarePlanRepository.RepositoryCallback<CarePlanEntity>() {
            @Override
            public void onSuccess(CarePlanEntity existing) {
                if (existing != null) {
                    runOnUiThread(() -> {
                        new AlertDialog.Builder(CarePlanActivity.this)
                            .setTitle("Care Plan Exists")
                            .setMessage("A care plan already exists for this child. Do you want to update it?")
                            .setPositiveButton("Update", (dialog, which) -> {
                                updateCarePlan(existing, status, nextDueVaccine, notes);
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                    });
                } else {
                    createNewCarePlan(childId, childName, status, nextDueVaccine, notes);
                }
            }

            @Override
            public void onError(Exception error) {
                createNewCarePlan(childId, childName, status, nextDueVaccine, notes);
            }
        });
    }

    private void updateCarePlan(CarePlanEntity existing, String status, String nextDueVaccine, String notes) {
        existing.status = status;
        existing.nextDueVaccine = nextDueVaccine;
        existing.notes = notes;
        existing.nextDueDate = calculateNextDueDate();
        existing.synced = false;

        carePlanRepository.updateCarePlan(existing, new CarePlanRepository.RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // Sync to FHIR
                syncCarePlanToFhir(existing);
                
                runOnUiThread(() -> {
                    Toast.makeText(CarePlanActivity.this,
                        "Care plan updated successfully", Toast.LENGTH_SHORT).show();
                    loadCarePlans();
                    clearForm();
                });
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    Toast.makeText(CarePlanActivity.this,
                        "Error updating care plan: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void createNewCarePlan(String childId, String childName, String status, String nextDueVaccine, String notes) {
        CarePlanEntity carePlan = new CarePlanEntity();
        carePlan.patientId = childId;
        carePlan.status = status;
        carePlan.nextDueVaccine = nextDueVaccine;
        carePlan.nextDueDate = calculateNextDueDate();
        carePlan.notes = notes;
        carePlan.planDefinitionId = "who-immunization-schedule-v1";
        carePlan.synced = false;

        carePlanRepository.insertCarePlan(carePlan, new CarePlanRepository.RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // Create and sync FHIR CarePlan
                createFhirCarePlan(carePlan, childId, childName, nextDueVaccine);
                
                runOnUiThread(() -> {
                    Toast.makeText(CarePlanActivity.this,
                        "Care plan created and synced to FHIR", Toast.LENGTH_SHORT).show();
                    loadCarePlans();
                    clearForm();
                });
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    Toast.makeText(CarePlanActivity.this,
                        "Error creating care plan: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    /**
     * Creates a FHIR CarePlan resource and sends to server
     */
    private void createFhirCarePlan(CarePlanEntity localCarePlan, String childId, String childName, String vaccine) {
        // Create FHIR CarePlan based on WHO immunization schedule
        String startDate = fhirDateFormat.format(new Date());
        Calendar endCal = Calendar.getInstance();
        endCal.add(Calendar.YEAR, 5); // 5-year plan for childhood immunizations
        String endDate = fhirDateFormat.format(endCal.getTime());
        
        FhirCarePlan fhirCarePlan = FhirCarePlan.createImmunizationCarePlan(
            childId, childName, startDate, endDate);
        
        // Add activity for next due vaccine
        FhirCarePlan.Activity activity = FhirCarePlan.createImmunizationActivity(
            "CVX", vaccine, "1", 
            fhirDateFormat.format(new Date(localCarePlan.nextDueDate)),
            "scheduled");
        fhirCarePlan.activity = new ArrayList<>();
        fhirCarePlan.activity.add(activity);

        // Send to FHIR server
        fhirApiService.createCarePlan(fhirCarePlan).enqueue(new Callback<FhirCarePlan>() {
            @Override
            public void onResponse(Call<FhirCarePlan> call, Response<FhirCarePlan> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Update local record with FHIR ID
                    localCarePlan.fhirCarePlanId = response.body().id;
                    localCarePlan.synced = true;
                    carePlanRepository.updateCarePlan(localCarePlan, null);
                    
                    runOnUiThread(() -> {
                        Toast.makeText(CarePlanActivity.this,
                            "Synced to FHIR server", Toast.LENGTH_SHORT).show();
                    });
                }
            }

            @Override
            public void onFailure(Call<FhirCarePlan> call, Throwable t) {
                // Offline - will sync later
                android.util.Log.w("CarePlan", "FHIR sync failed, will retry: " + t.getMessage());
            }
        });
    }

    private void syncCarePlanToFhir(CarePlanEntity carePlan) {
        // Similar to createFhirCarePlan but uses PUT for update
        if (carePlan.fhirCarePlanId != null && !carePlan.fhirCarePlanId.isEmpty()) {
            // Update existing FHIR resource
            String childName = "";
            for (int i = 0; i < childIds.size(); i++) {
                if (childIds.get(i).equals(carePlan.patientId)) {
                    childName = childNames.get(i);
                    break;
                }
            }
            
            FhirCarePlan fhirCarePlan = FhirCarePlan.createImmunizationCarePlan(
                carePlan.patientId, childName,
                fhirDateFormat.format(new Date()),
                fhirDateFormat.format(new Date(System.currentTimeMillis() + 5L * 365 * 24 * 60 * 60 * 1000)));
            fhirCarePlan.id = carePlan.fhirCarePlanId;
            fhirCarePlan.status = carePlan.status;
            
            fhirApiService.updateCarePlan(carePlan.fhirCarePlanId, fhirCarePlan).enqueue(new Callback<FhirCarePlan>() {
                @Override
                public void onResponse(Call<FhirCarePlan> call, Response<FhirCarePlan> response) {
                    if (response.isSuccessful()) {
                        carePlan.synced = true;
                        carePlanRepository.updateCarePlan(carePlan, null);
                    }
                }

                @Override
                public void onFailure(Call<FhirCarePlan> call, Throwable t) {
                    android.util.Log.w("CarePlan", "FHIR update failed: " + t.getMessage());
                }
            });
        }
    }

    private long calculateNextDueDate() {
        // Default to 4 weeks from now
        return System.currentTimeMillis() + (28L * 24 * 60 * 60 * 1000);
    }

    private void clearForm() {
        binding.inputNextDueVaccine.setText("");
        binding.inputNotes.setText("");
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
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
