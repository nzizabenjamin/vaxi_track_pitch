package com.finalprojectgroupae.immunization;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.finalprojectgroupae.immunization.data.database.entity.ImmunizationEntity;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.repository.ImmunizationRepository;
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

        // Create immunization entity
        ImmunizationEntity immunization = new ImmunizationEntity();
        immunization.childId = childId;
        immunization.vaccineName = vaccineName;
        immunization.vaccineCode = getVaccineCode(vaccineName);
        immunization.administeredOn = System.currentTimeMillis();
        immunization.lotNumber = lotNumber;
        immunization.adverseEvent = binding.checkboxAdverseEvent.isChecked();
        
        if (immunization.adverseEvent) {
            String description = binding.inputAdverseEventDescription.getText() != null ?
                binding.inputAdverseEventDescription.getText().toString().trim() : "";
            immunization.adverseEventDescription = description;
        }

        // Save immunization
        immunizationRepository.insertImmunization(immunization, new ImmunizationRepository.RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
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

