package com.finalprojectgroupae.immunization;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.finalprojectgroupae.immunization.data.ImmunizationScheduleManager;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.data.database.entity.ImmunizationEntity;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.repository.ImmunizationRepository;
import com.finalprojectgroupae.immunization.databinding.ActivityImmunizationTrackingBinding;
import com.finalprojectgroupae.immunization.ui.adapters.ImmunizationDoseAdapter;
import com.finalprojectgroupae.immunization.utils.Constants;
import com.finalprojectgroupae.immunization.utils.ValidationUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Activity for tracking immunization doses with checkboxes.
 * 
 * Features:
 * - Checkbox for each vaccine dose (given / not given)
 * - WHO immunization schedule display
 * - Progress tracking
 * - Filter by status (all, pending, completed, overdue)
 * - FHIR sync for immunization records
 */
public class ImmunizationTrackingActivity extends AppCompatActivity {

    private static final String TAG = "ImmunizationTracking";
    public static final String EXTRA_CHILD_ID = "child_id";

    private ActivityImmunizationTrackingBinding binding;
    private ChildRepository childRepository;
    private ImmunizationRepository immunizationRepository;
    
    private String childId;
    private ChildEntity currentChild;
    private Date childBirthDate;
    
    // Adapters for each section
    private ImmunizationDoseAdapter birthAdapter;
    private ImmunizationDoseAdapter weeks6Adapter;
    private ImmunizationDoseAdapter weeks10Adapter;
    private ImmunizationDoseAdapter weeks14Adapter;
    private ImmunizationDoseAdapter months9Adapter;
    private ImmunizationDoseAdapter months15Adapter;
    
    // All vaccines for tracking
    private List<ImmunizationScheduleManager.ScheduledVaccine> allVaccines = new ArrayList<>();
    private Set<String> completedVaccines = new HashSet<>();

    @Override
    protected void attachBaseContext(android.content.Context newBase) {
        super.attachBaseContext(com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(newBase));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        try {
            com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
            super.onCreate(savedInstanceState);
            binding = ActivityImmunizationTrackingBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            initializeToolbar();
            initializeRepositories();
            
            // Get child ID from intent
            childId = getIntent().getStringExtra(EXTRA_CHILD_ID);
            if (childId == null || childId.isEmpty()) {
                Toast.makeText(this, "No child selected", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            setupAdapters();
            setupFilterChips();
            setupSaveButton();
            loadChildData();
            
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate", e);
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initializeToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Immunization Tracking");
        }
    }

    private void initializeRepositories() {
        childRepository = new ChildRepository(this);
        immunizationRepository = new ImmunizationRepository(this);
    }

    private void setupAdapters() {
        ImmunizationDoseAdapter.OnDoseCheckedListener listener = (dose, isChecked) -> {
            updateProgress();
        };

        birthAdapter = new ImmunizationDoseAdapter(listener);
        weeks6Adapter = new ImmunizationDoseAdapter(listener);
        weeks10Adapter = new ImmunizationDoseAdapter(listener);
        weeks14Adapter = new ImmunizationDoseAdapter(listener);
        months9Adapter = new ImmunizationDoseAdapter(listener);
        months15Adapter = new ImmunizationDoseAdapter(listener);

        binding.recyclerBirthDoses.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerBirthDoses.setAdapter(birthAdapter);

        binding.recycler6WeeksDoses.setLayoutManager(new LinearLayoutManager(this));
        binding.recycler6WeeksDoses.setAdapter(weeks6Adapter);

        binding.recycler10WeeksDoses.setLayoutManager(new LinearLayoutManager(this));
        binding.recycler10WeeksDoses.setAdapter(weeks10Adapter);

        binding.recycler14WeeksDoses.setLayoutManager(new LinearLayoutManager(this));
        binding.recycler14WeeksDoses.setAdapter(weeks14Adapter);

        binding.recycler9MonthsDoses.setLayoutManager(new LinearLayoutManager(this));
        binding.recycler9MonthsDoses.setAdapter(months9Adapter);

        binding.recycler15MonthsDoses.setLayoutManager(new LinearLayoutManager(this));
        binding.recycler15MonthsDoses.setAdapter(months15Adapter);
    }

    private void setupFilterChips() {
        binding.filterChips.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            
            int checkedId = checkedIds.get(0);
            if (checkedId == R.id.chipAll) {
                showAllVaccines();
            } else if (checkedId == R.id.chipPending) {
                showPendingVaccines();
            } else if (checkedId == R.id.chipCompleted) {
                showCompletedVaccines();
            } else if (checkedId == R.id.chipOverdue) {
                showOverdueVaccines();
            }
        });
    }

    private void setupSaveButton() {
        binding.btnSave.setOnClickListener(v -> saveImmunizationRecord());
    }

    private void loadChildData() {
        childRepository.getChildById(childId, new ChildRepository.RepositoryCallback<ChildEntity>() {
            @Override
            public void onSuccess(ChildEntity child) {
                if (child == null) {
                    runOnUiThread(() -> {
                        Toast.makeText(ImmunizationTrackingActivity.this, 
                            "Child not found", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                    return;
                }

                currentChild = child;
                runOnUiThread(() -> {
                    displayChildInfo(child);
                    loadImmunizationSchedule(child);
                    loadExistingImmunizations();
                });
            }

            @Override
            public void onError(Exception error) {
                Log.e(TAG, "Error loading child", error);
                runOnUiThread(() -> {
                    Toast.makeText(ImmunizationTrackingActivity.this,
                        "Error loading child data", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }

    private void displayChildInfo(ChildEntity child) {
        binding.childName.setText(child.name != null ? child.name : "Unknown");
        
        // Calculate age
        if (child.birthDate != null) {
            childBirthDate = ValidationUtils.parseDate(child.birthDate);
            if (childBirthDate != null) {
                int ageMonths = ValidationUtils.calculateAgeInMonths(childBirthDate);
                int ageWeeks = ValidationUtils.calculateAgeInWeeks(childBirthDate);
                
                if (ageMonths < 3) {
                    binding.childAge.setText("Age: " + ageWeeks + " weeks");
                } else {
                    binding.childAge.setText("Age: " + ageMonths + " months");
                }
            } else {
                binding.childAge.setText("Birth date: " + child.birthDate);
            }
        } else {
            binding.childAge.setText("Age: Unknown");
        }
    }

    private void loadImmunizationSchedule(ChildEntity child) {
        try {
            // Use birth date or default
            if (childBirthDate == null) {
                // Default to 6 months ago
                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.add(java.util.Calendar.MONTH, -6);
                childBirthDate = cal.getTime();
            }

            // Get complete WHO schedule
            allVaccines = ImmunizationScheduleManager.generateSchedule(childBirthDate);

            // Group vaccines by age
            List<ImmunizationScheduleManager.ScheduledVaccine> birthVaccines = new ArrayList<>();
            List<ImmunizationScheduleManager.ScheduledVaccine> week6Vaccines = new ArrayList<>();
            List<ImmunizationScheduleManager.ScheduledVaccine> week10Vaccines = new ArrayList<>();
            List<ImmunizationScheduleManager.ScheduledVaccine> week14Vaccines = new ArrayList<>();
            List<ImmunizationScheduleManager.ScheduledVaccine> month9Vaccines = new ArrayList<>();
            List<ImmunizationScheduleManager.ScheduledVaccine> month15Vaccines = new ArrayList<>();

            for (ImmunizationScheduleManager.ScheduledVaccine vaccine : allVaccines) {
                if (vaccine.ageInWeeks == 0) {
                    birthVaccines.add(vaccine);
                } else if (vaccine.ageInWeeks == 6) {
                    week6Vaccines.add(vaccine);
                } else if (vaccine.ageInWeeks == 10) {
                    week10Vaccines.add(vaccine);
                } else if (vaccine.ageInWeeks == 14) {
                    week14Vaccines.add(vaccine);
                } else if (vaccine.ageInMonths == 9) {
                    month9Vaccines.add(vaccine);
                } else {
                    month15Vaccines.add(vaccine);
                }
            }

            // Set adapters
            birthAdapter.setDoses(birthVaccines);
            weeks6Adapter.setDoses(week6Vaccines);
            weeks10Adapter.setDoses(week10Vaccines);
            weeks14Adapter.setDoses(week14Vaccines);
            months9Adapter.setDoses(month9Vaccines);
            months15Adapter.setDoses(month15Vaccines);

            // Update section visibility
            binding.sectionBirth.setVisibility(birthVaccines.isEmpty() ? View.GONE : View.VISIBLE);
            binding.recyclerBirthDoses.setVisibility(birthVaccines.isEmpty() ? View.GONE : View.VISIBLE);

            updateProgress();
            
        } catch (Exception e) {
            Log.e(TAG, "Error loading schedule", e);
            Toast.makeText(this, "Error loading immunization schedule", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadExistingImmunizations() {
        immunizationRepository.getImmunizationsByChildId(childId, 
            new ImmunizationRepository.RepositoryCallback<List<ImmunizationEntity>>() {
                @Override
                public void onSuccess(List<ImmunizationEntity> immunizations) {
                    runOnUiThread(() -> {
                        if (immunizations != null) {
                            completedVaccines.clear();
                            for (ImmunizationEntity imm : immunizations) {
                                if ("completed".equals(imm.status)) {
                                    completedVaccines.add(imm.vaccineCode);
                                }
                            }
                            
                            // Update all adapters with completed vaccines
                            birthAdapter.setCompletedDoses(completedVaccines);
                            weeks6Adapter.setCompletedDoses(completedVaccines);
                            weeks10Adapter.setCompletedDoses(completedVaccines);
                            weeks14Adapter.setCompletedDoses(completedVaccines);
                            months9Adapter.setCompletedDoses(completedVaccines);
                            months15Adapter.setCompletedDoses(completedVaccines);
                            
                            updateProgress();
                        }
                    });
                }

                @Override
                public void onError(Exception error) {
                    Log.e(TAG, "Error loading existing immunizations", error);
                }
            });
    }

    private void updateProgress() {
        // Collect all completed doses from adapters
        Set<String> allCompleted = new HashSet<>();
        allCompleted.addAll(birthAdapter.getCompletedDoses());
        allCompleted.addAll(weeks6Adapter.getCompletedDoses());
        allCompleted.addAll(weeks10Adapter.getCompletedDoses());
        allCompleted.addAll(weeks14Adapter.getCompletedDoses());
        allCompleted.addAll(months9Adapter.getCompletedDoses());
        allCompleted.addAll(months15Adapter.getCompletedDoses());

        int total = allVaccines.size();
        int completed = allCompleted.size();
        int percentage = total > 0 ? (completed * 100) / total : 0;

        binding.progressBar.setProgress(percentage);
        binding.progressText.setText(percentage + "%");
        binding.progressLabel.setText(completed + " of " + total + " doses completed");
    }

    private void showAllVaccines() {
        if (childBirthDate != null) {
            loadImmunizationSchedule(currentChild);
        }
    }

    private void showPendingVaccines() {
        filterVaccinesByStatus(false, false);
    }

    private void showCompletedVaccines() {
        filterVaccinesByStatus(true, false);
    }

    private void showOverdueVaccines() {
        filterVaccinesByStatus(false, true);
    }

    private void filterVaccinesByStatus(boolean showCompleted, boolean showOverdueOnly) {
        Set<String> allCompletedDoses = new HashSet<>();
        allCompletedDoses.addAll(birthAdapter.getCompletedDoses());
        allCompletedDoses.addAll(weeks6Adapter.getCompletedDoses());
        allCompletedDoses.addAll(weeks10Adapter.getCompletedDoses());
        allCompletedDoses.addAll(weeks14Adapter.getCompletedDoses());
        allCompletedDoses.addAll(months9Adapter.getCompletedDoses());
        allCompletedDoses.addAll(months15Adapter.getCompletedDoses());

        List<ImmunizationScheduleManager.ScheduledVaccine> filtered = new ArrayList<>();
        
        for (ImmunizationScheduleManager.ScheduledVaccine vaccine : allVaccines) {
            String key = vaccine.vaccineCode + "-" + vaccine.doseNumber;
            boolean isCompleted = allCompletedDoses.contains(key);
            
            if (showCompleted && isCompleted) {
                filtered.add(vaccine);
            } else if (!showCompleted && !isCompleted) {
                if (showOverdueOnly) {
                    if ("overdue".equals(vaccine.status)) {
                        filtered.add(vaccine);
                    }
                } else {
                    filtered.add(vaccine);
                }
            }
        }

        // Display filtered in a single list (hide section headers)
        birthAdapter.setDoses(filtered);
        binding.sectionBirth.setText(showCompleted ? "✅ Given Vaccines" : 
            (showOverdueOnly ? "⚠️ Overdue Vaccines" : "⏳ Pending Vaccines"));
        
        // Hide other sections
        binding.section6Weeks.setVisibility(View.GONE);
        binding.recycler6WeeksDoses.setVisibility(View.GONE);
        binding.section10Weeks.setVisibility(View.GONE);
        binding.recycler10WeeksDoses.setVisibility(View.GONE);
        binding.section14Weeks.setVisibility(View.GONE);
        binding.recycler14WeeksDoses.setVisibility(View.GONE);
        binding.section9Months.setVisibility(View.GONE);
        binding.recycler9MonthsDoses.setVisibility(View.GONE);
        binding.section15Months.setVisibility(View.GONE);
        binding.recycler15MonthsDoses.setVisibility(View.GONE);
    }

    private void saveImmunizationRecord() {
        try {
            binding.btnSave.setEnabled(false);
            binding.btnSave.setText("Saving...");

            // Collect all completed doses
            Set<String> allCompleted = new HashSet<>();
            allCompleted.addAll(birthAdapter.getCompletedDoses());
            allCompleted.addAll(weeks6Adapter.getCompletedDoses());
            allCompleted.addAll(weeks10Adapter.getCompletedDoses());
            allCompleted.addAll(weeks14Adapter.getCompletedDoses());
            allCompleted.addAll(months9Adapter.getCompletedDoses());
            allCompleted.addAll(months15Adapter.getCompletedDoses());

            // Save each completed vaccine as an immunization record
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            String today = dateFormat.format(new Date());
            int savedCount = 0;

            for (String doseKey : allCompleted) {
                // Find the vaccine details
                for (ImmunizationScheduleManager.ScheduledVaccine vaccine : allVaccines) {
                    String key = vaccine.vaccineCode + "-" + vaccine.doseNumber;
                    if (key.equals(doseKey)) {
                        ImmunizationEntity immunization = new ImmunizationEntity();
                        immunization.id = UUID.randomUUID().toString();
                        immunization.childId = childId;
                        immunization.vaccineCode = doseKey;
                        immunization.vaccineName = vaccine.vaccineName;
                        immunization.doseNumber = Integer.parseInt(vaccine.doseNumber);
                        immunization.dateAdministered = today;
                        immunization.status = "completed";
                        immunization.fhirImmunizationCode = vaccine.fhirImmunizationCode;

                        immunizationRepository.insertImmunization(immunization, null);
                        savedCount++;
                        break;
                    }
                }
            }

            final int count = savedCount;
            runOnUiThread(() -> {
                binding.btnSave.setEnabled(true);
                binding.btnSave.setText("Save Immunization Record");
                Toast.makeText(this, 
                    "Saved " + count + " immunization records", Toast.LENGTH_SHORT).show();
                
                // Update child status
                updateChildImmunizationStatus(allCompleted.size());
            });

        } catch (Exception e) {
            Log.e(TAG, "Error saving immunization record", e);
            runOnUiThread(() -> {
                binding.btnSave.setEnabled(true);
                binding.btnSave.setText("Save Immunization Record");
                Toast.makeText(this, "Error saving: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        }
    }

    private void updateChildImmunizationStatus(int completedCount) {
        if (currentChild != null) {
            currentChild.isImmunized = completedCount >= allVaccines.size();
            if (completedCount > 0) {
                currentChild.status = completedCount >= allVaccines.size() ? "completed" : "in_progress";
            }
            childRepository.updateChild(currentChild, null);
        }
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

