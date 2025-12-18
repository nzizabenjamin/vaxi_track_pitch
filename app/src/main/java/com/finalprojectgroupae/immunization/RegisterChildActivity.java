package com.finalprojectgroupae.immunization;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.data.database.entity.UserEntity;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.repository.UserRepository;
import com.finalprojectgroupae.immunization.databinding.ActivityRegisterChildBinding;
import com.finalprojectgroupae.immunization.ui.components.PhoneInputHelper;
import com.finalprojectgroupae.immunization.utils.ValidationUtils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

/**
 * Activity for CHW to register a child with comprehensive validation and exception handling.
 * 
 * Features:
 * - Input validation using ValidationUtils
 * - Date constraints (no future dates)
 * - Guardian account creation
 * - FHIR sync
 * - Professional error handling
 * 
 * Implements the "Register Child" use case from the use case diagram.
 */
public class RegisterChildActivity extends AppCompatActivity {

    private static final String TAG = "RegisterChildActivity";

    private ActivityRegisterChildBinding binding;
    private ChildRepository childRepository;
    private UserRepository userRepository;
    private AuthManager authManager;
    private PhoneInputHelper phoneInputHelper;
    private Calendar selectedBirthDate;
    private SimpleDateFormat dateFormat;
    private SimpleDateFormat storageDateFormat;
    private boolean isSubmitting = false;

    @Override
    protected void attachBaseContext(android.content.Context newBase) {
        super.attachBaseContext(com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(newBase));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        try {
            com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
            super.onCreate(savedInstanceState);
            binding = ActivityRegisterChildBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());

            initializeToolbar();
            initializeRepositories();
            
            if (!checkUserPermissions()) {
                return;
            }

            initializeDatePicker();
            setupPhoneInput();
            setupListeners();
            
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate", e);
            Toast.makeText(this, "Failed to initialize: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initializeToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.register_child_title);
        }
    }

    private void initializeRepositories() {
        try {
            childRepository = new ChildRepository(this);
            userRepository = new UserRepository(this);
            authManager = new AuthManager(this);
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize repositories", e);
            throw new RuntimeException("Failed to initialize data access", e);
        }
    }

    private boolean checkUserPermissions() {
        try {
            String role = authManager.getActiveRole();
            if (!AuthManager.ROLE_CHW.equals(role) && !AuthManager.ROLE_ADMIN.equals(role)) {
                Toast.makeText(this, R.string.error_permission_denied, Toast.LENGTH_SHORT).show();
                finish();
                return false;
            }
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error checking permissions", e);
            Toast.makeText(this, "Permission check failed", Toast.LENGTH_SHORT).show();
            finish();
            return false;
        }
    }

    private void initializeDatePicker() {
        selectedBirthDate = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        storageDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        updateBirthDateDisplay();
    }

    private void setupPhoneInput() {
        phoneInputHelper = new PhoneInputHelper(
            this,
            binding.countryCodeDropdown,
            binding.countryCodeLayout,
            binding.inputGuardianPhone,
            binding.guardianPhoneLayout
        );
    }

    private void setupListeners() {
        binding.btnSelectBirthDate.setOnClickListener(v -> showBirthDatePicker());
        binding.btnRegister.setOnClickListener(v -> {
            if (!isSubmitting) {
                registerChild();
            }
        });
    }

    private void showBirthDatePicker() {
        try {
            DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    selectedBirthDate.set(Calendar.YEAR, year);
                    selectedBirthDate.set(Calendar.MONTH, month);
                    selectedBirthDate.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateBirthDateDisplay();
                },
                selectedBirthDate.get(Calendar.YEAR),
                selectedBirthDate.get(Calendar.MONTH),
                selectedBirthDate.get(Calendar.DAY_OF_MONTH));
            
            // CONSTRAINT: No future dates allowed
            dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
            
            // CONSTRAINT: Cannot be more than 18 years ago
            Calendar minDate = Calendar.getInstance();
            minDate.add(Calendar.YEAR, -18);
            dialog.getDatePicker().setMinDate(minDate.getTimeInMillis());
            
            dialog.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing date picker", e);
            Toast.makeText(this, "Error opening date picker", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateBirthDateDisplay() {
        try {
            binding.textSelectedBirthDate.setText(dateFormat.format(selectedBirthDate.getTime()));
        } catch (Exception e) {
            Log.e(TAG, "Error updating date display", e);
        }
    }

    private void registerChild() {
        // Clear previous errors
        clearErrors();
        
        try {
            // Validate all inputs
            if (!validateAllInputs()) {
                return;
            }

            // Get validated values
            String childName = getInputValue(binding.inputChildName);
            String village = getInputValue(binding.inputVillage);
            String guardianName = getInputValue(binding.inputGuardianName);
            String guardianPhone = phoneInputHelper.getFullPhoneNumber(); // Full number with country code
            String guardianEmail = getInputValue(binding.inputGuardianEmail);
            String guardianAddress = getInputValue(binding.inputGuardianAddress);
            String guardianUsername = getInputValue(binding.inputGuardianUsername);
            String guardianPassword = getInputValue(binding.inputGuardianPassword);

            // Validate birth date
            Date birthDate = selectedBirthDate.getTime();
            ValidationUtils.ValidationResult dateValidation = ValidationUtils.validateBirthDate(birthDate);
            if (!dateValidation.isValid()) {
                Toast.makeText(this, dateValidation.getMessage(), Toast.LENGTH_SHORT).show();
                return;
            }

            // Calculate age
            int ageInMonths = ValidationUtils.calculateAgeInMonths(birthDate);

            // Show loading state
            setLoadingState(true);

            // Create child entity
            String childId = UUID.randomUUID().toString();
            ChildEntity child = createChildEntity(childId, childName, guardianName, village, 
                birthDate, ageInMonths, guardianPhone, guardianEmail, guardianAddress);

            // Create guardian account and register child
            createGuardianAndRegisterChild(guardianUsername, guardianName, guardianPassword, childId, child);

        } catch (Exception e) {
            Log.e(TAG, "Error registering child", e);
            setLoadingState(false);
            Toast.makeText(this, "Registration failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private boolean validateAllInputs() {
        boolean isValid = true;

        // Validate child name
        String childName = getInputValue(binding.inputChildName);
        ValidationUtils.ValidationResult nameResult = ValidationUtils.validateName(childName);
        if (!nameResult.isValid()) {
            binding.childNameLayout.setError(nameResult.getMessage());
            isValid = false;
        }

        // Validate village
        String village = getInputValue(binding.inputVillage);
        ValidationUtils.ValidationResult villageResult = ValidationUtils.validateVillage(village);
        if (!villageResult.isValid()) {
            binding.villageLayout.setError(villageResult.getMessage());
            isValid = false;
        }

        // Validate guardian name
        String guardianName = getInputValue(binding.inputGuardianName);
        ValidationUtils.ValidationResult guardianNameResult = ValidationUtils.validateName(guardianName);
        if (!guardianNameResult.isValid()) {
            binding.guardianNameLayout.setError(guardianNameResult.getMessage());
            isValid = false;
        }

        // Validate guardian phone using PhoneInputHelper
        String phoneValidationError = phoneInputHelper.getValidationError();
        if (phoneValidationError != null) {
            phoneInputHelper.setError(phoneValidationError);
            isValid = false;
        }

        // Validate email (optional but must be valid if provided)
        String guardianEmail = getInputValue(binding.inputGuardianEmail);
        if (!guardianEmail.isEmpty()) {
            ValidationUtils.ValidationResult emailResult = ValidationUtils.validateEmail(guardianEmail);
            if (!emailResult.isValid()) {
                binding.guardianEmailLayout.setError(emailResult.getMessage());
                isValid = false;
            }
        }

        // Validate guardian username
        String guardianUsername = getInputValue(binding.inputGuardianUsername);
        ValidationUtils.ValidationResult usernameResult = ValidationUtils.validateUsername(guardianUsername);
        if (!usernameResult.isValid()) {
            binding.guardianUsernameLayout.setError(usernameResult.getMessage());
            isValid = false;
        }

        // Validate guardian password
        String guardianPassword = getInputValue(binding.inputGuardianPassword);
        ValidationUtils.ValidationResult passwordResult = ValidationUtils.validatePassword(guardianPassword);
        if (!passwordResult.isValid()) {
            binding.guardianPasswordLayout.setError(passwordResult.getMessage());
            isValid = false;
        }

        return isValid;
    }

    private void clearErrors() {
        binding.childNameLayout.setError(null);
        binding.villageLayout.setError(null);
        binding.guardianNameLayout.setError(null);
        if (phoneInputHelper != null) {
            phoneInputHelper.setError(null);
        }
        binding.guardianEmailLayout.setError(null);
        binding.guardianUsernameLayout.setError(null);
        binding.guardianPasswordLayout.setError(null);
    }

    private String getInputValue(com.google.android.material.textfield.TextInputEditText editText) {
        if (editText == null || editText.getText() == null) {
            return "";
        }
        return editText.getText().toString().trim();
    }

    private ChildEntity createChildEntity(String childId, String childName, String guardianName,
                                         String village, Date birthDate, int ageInMonths,
                                         String guardianPhone, String guardianEmail, String guardianAddress) {
        ChildEntity child = new ChildEntity(childId, childName, guardianName, village);
        child.birthDate = storageDateFormat.format(birthDate);
        child.months = ageInMonths;
        child.status = "pending";
        child.dueVaccine = determineInitialVaccine(ageInMonths);
        child.dueDate = "Due soon";
        child.locationCode = village;

        // Build caregiver info string
        StringBuilder caregiverInfo = new StringBuilder(guardianName);
        caregiverInfo.append("|").append(guardianPhone);
        if (!guardianEmail.isEmpty()) {
            caregiverInfo.append("|").append(guardianEmail);
        }
        if (!guardianAddress.isEmpty()) {
            caregiverInfo.append("|").append(guardianAddress);
        }
        child.caregiver = caregiverInfo.toString();

        return child;
    }

    private String determineInitialVaccine(int ageInMonths) {
        // WHO Schedule
        if (ageInMonths < 1) {
            return "BCG, HepB-BD, OPV-0";
        } else if (ageInMonths < 2) {
            return "Penta-1, OPV-1, PCV-1, Rota-1";
        } else if (ageInMonths < 3) {
            return "Penta-2, OPV-2, PCV-2, Rota-2";
        } else if (ageInMonths < 4) {
            return "Penta-3, OPV-3, PCV-3, Rota-3, IPV";
        } else if (ageInMonths < 9) {
            return "Measles-1, Yellow Fever";
        } else if (ageInMonths < 15) {
            return "Measles-2";
        } else {
            return "DTP Booster";
        }
    }

    private void createGuardianAndRegisterChild(String username, String guardianName, String password,
                                                String childId, ChildEntity child) {
        String normalizedUsername = ValidationUtils.normalizeUsername(username);

        userRepository.getUserByUsername(normalizedUsername, new UserRepository.RepositoryCallback<UserEntity>() {
            @Override
            public void onSuccess(UserEntity existingUser) {
                if (existingUser != null) {
                    // User exists, just register the child
                    registerChildEntity(childId, child, normalizedUsername);
                } else {
                    // Create new user account
                    createNewGuardianAccount(normalizedUsername, guardianName, password, childId, child);
                }
            }

            @Override
            public void onError(Exception error) {
                Log.e(TAG, "Error checking existing user", error);
                // Try to create anyway
                createNewGuardianAccount(normalizedUsername, guardianName, password, childId, child);
            }
        });
    }

    private void createNewGuardianAccount(String username, String guardianName, String password,
                                          String childId, ChildEntity child) {
        try {
            UserEntity guardianUser = new UserEntity(
                username,
                guardianName,
                password,
                AuthManager.ROLE_PARENT
            );

            userRepository.insertUser(guardianUser, new UserRepository.RepositoryCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    Log.i(TAG, "Guardian account created: " + username);
                    registerChildEntity(childId, child, username);
                }

                @Override
                public void onError(Exception error) {
                    Log.e(TAG, "Error creating guardian account", error);
                    runOnUiThread(() -> {
                        setLoadingState(false);
                        Toast.makeText(RegisterChildActivity.this,
                            "Error creating guardian account: " + error.getMessage(),
                            Toast.LENGTH_LONG).show();
                    });
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Exception creating guardian account", e);
            setLoadingState(false);
            Toast.makeText(this, "Failed to create account", Toast.LENGTH_SHORT).show();
        }
    }

    private void registerChildEntity(String childId, ChildEntity child, String guardianUsername) {
        try {
            // Link child to guardian
            child.guardianId = guardianUsername;

            childRepository.insertChild(child, new ChildRepository.RepositoryCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    Log.i(TAG, "Child registered successfully: " + child.name);
                    runOnUiThread(() -> {
                        setLoadingState(false);
                        showSuccessAndFinish(guardianUsername);
                    });

                    // Generate schedule for the child
                    generateImmunizationSchedule(childId);
                }

                @Override
                public void onError(Exception error) {
                    Log.e(TAG, "Error registering child", error);
                    runOnUiThread(() -> {
                        setLoadingState(false);
                        Toast.makeText(RegisterChildActivity.this,
                            "Error registering child: " + error.getMessage(),
                            Toast.LENGTH_LONG).show();
                    });
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Exception registering child", e);
            setLoadingState(false);
            Toast.makeText(this, "Registration failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void generateImmunizationSchedule(String childId) {
        try {
            com.finalprojectgroupae.immunization.service.ScheduleGenerationService scheduleService =
                new com.finalprojectgroupae.immunization.service.ScheduleGenerationService(this);
            scheduleService.generateScheduleForChild(childId);
            Log.d(TAG, "Immunization schedule generated for child: " + childId);
        } catch (Exception e) {
            Log.e(TAG, "Error generating schedule", e);
            // Non-fatal - child is still registered
        }
    }

    private void showSuccessAndFinish(String guardianUsername) {
        Toast.makeText(this,
            getString(R.string.child_registered_success) + "\n" +
            "Guardian login: " + guardianUsername,
            Toast.LENGTH_LONG).show();
        finish();
    }

    private void setLoadingState(boolean isLoading) {
        isSubmitting = isLoading;
        runOnUiThread(() -> {
            binding.btnRegister.setEnabled(!isLoading);
            binding.btnRegister.setText(isLoading ? R.string.registering : R.string.register_child);
        });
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
