package com.finalprojectgroupae.immunization;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.finalprojectgroupae.immunization.data.database.entity.CarePlanEntity;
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

/**
 * Activity for CHW to create and view care plans.
 * Implements the "Create and View Care Plans" use case.
 */
public class CarePlanActivity extends AppCompatActivity {

    private ActivityCarePlanBinding binding;
    private CarePlanRepository carePlanRepository;
    private ChildRepository childRepository;
    private CarePlanAdapter adapter;
    private List<String> childNames;
    private List<String> childIds;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(this);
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

        setupStatusSpinner();
        setupRecyclerView();
        loadChildren();
        loadCarePlans();
        setupListeners();
    }

    private void setupStatusSpinner() {
        String[] statuses = {"active", "completed", "cancelled"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, statuses);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.spinnerStatus.setAdapter(adapter);
    }

    private void setupRecyclerView() {
        adapter = new CarePlanAdapter(new ArrayList<>(), this::showCarePlanDetails);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setAdapter(adapter);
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
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(CarePlanActivity.this,
                        android.R.layout.simple_spinner_item, childNames);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    binding.spinnerChild.setAdapter(adapter);
                });
            }

            @Override
            public void onError(Exception error) {
                // Handle error
            }
        });
    }

    private void loadCarePlans() {
        carePlanRepository.getAllCarePlans(new CarePlanRepository.RepositoryCallback<List<CarePlanEntity>>() {
            @Override
            public void onSuccess(List<CarePlanEntity> carePlans) {
                runOnUiThread(() -> {
                    List<CarePlan> items = new ArrayList<>();
                    SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                    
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
    }

    private void showCarePlanDetails(CarePlan summary) {
        // Fetch the full care plan entity by ID and present all fields
        carePlanRepository.getCarePlanById(summary.getCarePlanId(), new CarePlanRepository.RepositoryCallback<CarePlanEntity>() {
            @Override
            public void onSuccess(CarePlanEntity entity) {
                runOnUiThread(() -> {
                    if (entity == null) {
                        Toast.makeText(CarePlanActivity.this, "Care plan not found", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    SimpleDateFormat dateTimeFormat = new SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault());
                    String createdAt = entity.createdAt > 0 ? dateTimeFormat.format(new Date(entity.createdAt)) : "N/A";
                    String updatedAt = entity.updatedAt > 0 ? dateTimeFormat.format(new Date(entity.updatedAt)) : "N/A";
                    String nextDueDate = entity.nextDueDate > 0 ? dateTimeFormat.format(new Date(entity.nextDueDate)) : "N/A";

                    String message = "Patient: " + (summary.getPatientName() != null ? summary.getPatientName() : entity.patientId) + "\n"
                            + "Status: " + safe(entity.status) + "\n"
                            + "Plan ID: " + safe(entity.carePlanId) + "\n"
                            + "Plan Definition: " + safe(entity.planDefinitionId) + "\n"
                            + "Next Vaccine: " + safe(entity.nextDueVaccine) + "\n"
                            + "Next Due: " + nextDueDate + "\n"
                            + "Notes: " + safe(entity.notes) + "\n"
                            + "FHIR ID: " + safe(entity.fhirCarePlanId) + "\n"
                            + "Created: " + createdAt + "\n"
                            + "Updated: " + updatedAt;

                    new AlertDialog.Builder(CarePlanActivity.this)
                            .setTitle("Care Plan Details")
                            .setMessage(message)
                            .setPositiveButton(android.R.string.ok, null)
                            .show();
                });
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> Toast.makeText(CarePlanActivity.this,
                        "Error loading care plan details", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private String safe(String value) {
        return TextUtils.isEmpty(value) ? "N/A" : value;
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

        int childIndex = binding.spinnerChild.getSelectedItemPosition();
        String childId = childIds.get(childIndex);

        // Check if care plan already exists
        carePlanRepository.getCarePlanByPatientId(childId, new CarePlanRepository.RepositoryCallback<CarePlanEntity>() {
            @Override
            public void onSuccess(CarePlanEntity existing) {
                if (existing != null) {
                    runOnUiThread(() -> {
                        Toast.makeText(CarePlanActivity.this,
                            "Care plan already exists for this child. Please update it instead.", Toast.LENGTH_SHORT).show();
                    });
                } else {
                    createNewCarePlan(childId, status, nextDueVaccine, notes);
                }
            }

            @Override
            public void onError(Exception error) {
                // No existing care plan, create new one
                createNewCarePlan(childId, status, nextDueVaccine, notes);
            }
        });
    }

    private void createNewCarePlan(String childId, String status, String nextDueVaccine, String notes) {
        CarePlanEntity carePlan = new CarePlanEntity();
        carePlan.patientId = childId;
        carePlan.status = status;
        carePlan.nextDueVaccine = nextDueVaccine;
        carePlan.nextDueDate = Calendar.getInstance().getTimeInMillis() + (30L * 24 * 60 * 60 * 1000); // 30 days from now
        carePlan.notes = notes;
        carePlan.planDefinitionId = "immunization-plan-v1";

        carePlanRepository.insertCarePlan(carePlan, new CarePlanRepository.RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                runOnUiThread(() -> {
                    Toast.makeText(CarePlanActivity.this,
                        "Care plan created successfully", Toast.LENGTH_SHORT).show();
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

