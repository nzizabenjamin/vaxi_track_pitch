package com.finalprojectgroupae.immunization;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.CalendarView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.finalprojectgroupae.immunization.app.VaxiTrackApplication;
import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
import com.finalprojectgroupae.immunization.data.database.entity.UserEntity;
import com.finalprojectgroupae.immunization.data.manager.VaxiTrackManager;
import com.finalprojectgroupae.immunization.data.repository.ChildRepository;
import com.finalprojectgroupae.immunization.data.repository.UserRepository;
import com.finalprojectgroupae.immunization.databinding.ActivityRegisterChildBinding;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

/**
 * Activity for CHW to register a child with all information including guardian details.
 * Implements the "Register Child" use case from the use case diagram.
 */
public class RegisterChildActivity extends AppCompatActivity {

    private ActivityRegisterChildBinding binding;
    private ChildRepository childRepository;
    private UserRepository userRepository;
    private AuthManager authManager;
    private VaxiTrackManager vaxiTrackManager;
    private Calendar selectedBirthDate;
    private SimpleDateFormat dateFormat;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(this);
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterChildBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Register Child");
        }

        childRepository = new ChildRepository(this);
        userRepository = new UserRepository(this);
        authManager = new AuthManager(this);
        vaxiTrackManager = VaxiTrackApplication.getVaxiTrackManager();
        selectedBirthDate = Calendar.getInstance();
        dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

        // Check if user is CHW or Admin
        String role = authManager.getActiveRole();
        if (!AuthManager.ROLE_CHW.equals(role) && !AuthManager.ROLE_ADMIN.equals(role)) {
            Toast.makeText(this, "Only CHW and System Admin can register children", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupListeners();
        updateBirthDateDisplay();
    }

    private void setupListeners() {
        binding.btnSelectBirthDate.setOnClickListener(v -> showBirthDatePicker());
        binding.btnRegister.setOnClickListener(v -> registerChild());
    }

    private void showBirthDatePicker() {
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
        dialog.show();
    }

    private void updateBirthDateDisplay() {
        binding.textSelectedBirthDate.setText(dateFormat.format(selectedBirthDate.getTime()));
    }

    private void registerChild() {
        // Validate child information
        String childName = binding.inputChildName.getText() != null ?
            binding.inputChildName.getText().toString().trim() : "";
        if (TextUtils.isEmpty(childName)) {
            binding.childNameLayout.setError("Child name is required");
            return;
        }

        String village = binding.inputVillage.getText() != null ?
            binding.inputVillage.getText().toString().trim() : "";
        if (TextUtils.isEmpty(village)) {
            binding.villageLayout.setError("Village is required");
            return;
        }

        // Validate guardian information
        String guardianName = binding.inputGuardianName.getText() != null ?
            binding.inputGuardianName.getText().toString().trim() : "";
        if (TextUtils.isEmpty(guardianName)) {
            binding.guardianNameLayout.setError("Guardian name is required");
            return;
        }

        String guardianPhone = binding.inputGuardianPhone.getText() != null ?
            binding.inputGuardianPhone.getText().toString().trim() : "";
        if (TextUtils.isEmpty(guardianPhone)) {
            binding.guardianPhoneLayout.setError("Guardian phone is required");
            return;
        }

        String guardianEmail = binding.inputGuardianEmail.getText() != null ?
            binding.inputGuardianEmail.getText().toString().trim() : "";
        String guardianAddress = binding.inputGuardianAddress.getText() != null ?
            binding.inputGuardianAddress.getText().toString().trim() : "";

        // Validate guardian username (created by CHW)
        String guardianUsername = binding.inputGuardianUsername.getText() != null ?
            binding.inputGuardianUsername.getText().toString().trim() : "";
        if (TextUtils.isEmpty(guardianUsername)) {
            binding.guardianUsernameLayout.setError(getString(R.string.error_guardian_username_required));
            return;
        }
        if (guardianUsername.length() < 3) {
            binding.guardianUsernameLayout.setError(getString(R.string.error_username_min_length));
            return;
        }

        // Validate guardian password (created by CHW)
        String guardianPassword = binding.inputGuardianPassword.getText() != null ?
            binding.inputGuardianPassword.getText().toString().trim() : "";
        if (TextUtils.isEmpty(guardianPassword)) {
            binding.guardianPasswordLayout.setError(getString(R.string.error_guardian_password_required));
            return;
        }
        if (guardianPassword.length() < 3) {
            binding.guardianPasswordLayout.setError(getString(R.string.error_password_min_length));
            return;
        }

        // Calculate age in months
        Calendar today = Calendar.getInstance();
        int ageInMonths = (today.get(Calendar.YEAR) - selectedBirthDate.get(Calendar.YEAR)) * 12
            + (today.get(Calendar.MONTH) - selectedBirthDate.get(Calendar.MONTH));

        // Create child entity
        String childId = UUID.randomUUID().toString();
        ChildEntity child = new ChildEntity(childId, childName, guardianName, village);
        child.birthDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            .format(selectedBirthDate.getTime());
        child.months = ageInMonths;
        child.status = "DUE";
        child.dueVaccine = determineInitialVaccine(ageInMonths);
        child.dueDate = "Due soon";
        child.locationCode = village; // Use village as location code for now

        // Store guardian information in caregiver field (format: "Name|Phone|Email|Address")
        String guardianInfo = guardianName + "|" + guardianPhone;
        if (!TextUtils.isEmpty(guardianEmail)) {
            guardianInfo += "|" + guardianEmail;
        }
        if (!TextUtils.isEmpty(guardianAddress)) {
            guardianInfo += "|" + guardianAddress;
        }
        child.caregiver = guardianInfo;

        // Create guardian/parent user account first
        // Use CHW-provided username (already validated above)
        createGuardianAccount(guardianUsername, guardianName, guardianPassword, childId, child, guardianEmail, guardianAddress);
    }

    private String determineInitialVaccine(int ageInMonths) {
        if (ageInMonths < 1) {
            return "BCG";
        } else if (ageInMonths < 2) {
            return "OPV-0";
        } else if (ageInMonths < 4) {
            return "Penta-1";
        } else if (ageInMonths < 6) {
            return "Penta-2";
        } else if (ageInMonths < 9) {
            return "Penta-3";
        } else {
            return "Measles-1";
        }
    }

    /**
     * Generates a username for the guardian based on email (if provided) or name and phone.
     * Priority: email > name + phone
     */
    private String generateGuardianUsername(String guardianName, String guardianPhone, String guardianEmail) {
        // If email is provided, use it as username (normalized to lowercase)
        if (!TextUtils.isEmpty(guardianEmail)) {
            return guardianEmail.toLowerCase().trim();
        }
        
        // Otherwise, create username from name (lowercase, replace spaces with dots) + last 4 digits of phone
        String namePart = guardianName.toLowerCase().replaceAll("\\s+", ".");
        String phonePart = guardianPhone.length() >= 4 ? 
            guardianPhone.substring(guardianPhone.length() - 4) : guardianPhone;
        return namePart + "." + phonePart;
    }

    /**
     * Creates a guardian/parent user account and then registers the child.
     */
    private void createGuardianAccount(String username, final String guardianName, final String password, 
                                      String childId, final ChildEntity child, final String guardianEmail, final String guardianAddress) {
        // Check if user already exists
        userRepository.getUserByUsername(username, new UserRepository.RepositoryCallback<UserEntity>() {
            @Override
            public void onSuccess(UserEntity existingUser) {
                if (existingUser != null) {
                    // User exists, just register the child
                    registerChildEntity(childId, child, username, password, guardianEmail, guardianAddress);
                } else {
                    // Create new user account
                    UserEntity guardianUser = new UserEntity(
                        username,
                        guardianName,
                        password,
                        AuthManager.ROLE_PARENT
                    );
                    userRepository.insertUser(guardianUser, new UserRepository.RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            // User created, now register child
                            registerChildEntity(childId, child, username, password, guardianEmail, guardianAddress);
                        }

                        @Override
                        public void onError(Exception error) {
                            runOnUiThread(() -> {
                                Toast.makeText(RegisterChildActivity.this,
                                    "Error creating guardian account: " + error.getMessage(), 
                                    Toast.LENGTH_SHORT).show();
                            });
                        }
                    });
                }
            }

            @Override
            public void onError(Exception error) {
                // User doesn't exist, create new one
                UserEntity guardianUser = new UserEntity(
                    username,
                    guardianName,
                    password,
                    AuthManager.ROLE_PARENT
                );
                userRepository.insertUser(guardianUser, new UserRepository.RepositoryCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        registerChildEntity(childId, child, username, password, guardianEmail, guardianAddress);
                    }

                    @Override
                    public void onError(Exception error) {
                        runOnUiThread(() -> {
                            Toast.makeText(RegisterChildActivity.this,
                                "Error creating guardian account: " + error.getMessage(), 
                                Toast.LENGTH_SHORT).show();
                        });
                    }
                });
            }
        });
    }

    /**
     * Registers the child entity after guardian account is created.
     * Also creates Patient and Guardian records in VaxiTrackRepository for business logic.
     */
    private void registerChildEntity(String childId, final ChildEntity child, final String guardianUsername, 
                                    final String guardianPassword, final String guardianEmail, final String guardianAddress) {
        childRepository.insertChild(child, new ChildRepository.RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                // Also create Patient and Guardian in VaxiTrackRepository for unified data model
                createPatientAndGuardianInVaxiTrack(childId, child, guardianUsername, guardianPassword, guardianEmail, guardianAddress);
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    Toast.makeText(RegisterChildActivity.this,
                        "Error registering child: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
    
    /**
     * Creates Patient and Guardian records in VaxiTrackRepository to unify data model.
     */
    private void createPatientAndGuardianInVaxiTrack(String childId, ChildEntity child, String guardianUsername, 
                                                    String guardianPassword, String guardianEmail, String guardianAddress) {
        try {
            // Get CHW user ID
            String chwUsername = authManager.getActiveUsername();
            if (chwUsername == null) {
                runOnUiThread(() -> {
                    Toast.makeText(RegisterChildActivity.this,
                        "Error: CHW user not found", Toast.LENGTH_SHORT).show();
                });
                return;
            }
            
            com.finalprojectgroupae.immunization.data.model.User chwUser = 
                vaxiTrackManager.getUserService().getUserByUsername(chwUsername);
            if (chwUser == null) {
                runOnUiThread(() -> {
                    Toast.makeText(RegisterChildActivity.this,
                        "Error: CHW user not found", Toast.LENGTH_SHORT).show();
                });
                return;
            }
            
            // Parse child name (assume format: "FirstName LastName" or just "Name")
            String[] nameParts = child.name.split("\\s+", 2);
            String firstName = nameParts.length > 0 ? nameParts[0] : child.name;
            String lastName = nameParts.length > 1 ? nameParts[1] : "";
            
            // Parse guardian info from caregiver field (format: "Name|Phone|Email|Address")
            String[] guardianParts = child.caregiver.split("\\|");
            String guardianFullName = guardianParts.length > 0 ? guardianParts[0] : "";
            String guardianPhone = guardianParts.length > 1 ? guardianParts[1] : "";
            
            // Parse guardian name
            String[] guardianNameParts = guardianFullName.split("\\s+", 2);
            String guardianFirstName = guardianNameParts.length > 0 ? guardianNameParts[0] : "";
            String guardianLastName = guardianNameParts.length > 1 ? guardianNameParts[1] : "";
            
            // Use passed email and address if available, otherwise fallback to parsed values
            if (guardianEmail == null || guardianEmail.isEmpty()) {
                guardianEmail = guardianParts.length > 2 ? guardianParts[2] : "";
            }
            if (guardianAddress == null || guardianAddress.isEmpty()) {
                guardianAddress = guardianParts.length > 3 ? guardianParts[3] : "";
            }
            
            // Parse birth date
            Date birthDate = null;
            if (child.birthDate != null && !child.birthDate.isEmpty()) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                    birthDate = sdf.parse(child.birthDate);
                } catch (Exception e) {
                    birthDate = new Date(); // Fallback to today
                }
            } else {
                birthDate = new Date(); // Fallback to today
            }
            
            // Get guardian password from UserEntity
            UserEntity guardianUserEntity = null;
            try {
                // We need to get the password - it's stored in UserEntity
                // For now, we'll create guardian with a default relationship
                // The guardian user account already exists in Room database
                String relationship = "Parent"; // Default relationship
                
                // Create Guardian using VaxiTrackManager
                // Note: This will also create a User in VaxiTrackRepository, but we already have one in Room
                // In production, you might want to sync or use a single source of truth
                com.finalprojectgroupae.immunization.data.model.Guardian guardian = 
                    vaxiTrackManager.createParent(
                        chwUser.getUserId(),
                        guardianUsername,
                        guardianPassword, // Password needed for User creation in VaxiTrackRepository
                        guardianFirstName,
                        guardianLastName,
                        guardianEmail,
                        guardianPhone,
                        guardianAddress,
                        relationship
                    );
                
                if (guardian != null) {
                    // Create Patient using VaxiTrackManager
                    com.finalprojectgroupae.immunization.data.model.CarePlan carePlan = 
                        vaxiTrackManager.registerPatient(
                            chwUser.getUserId(),
                            firstName,
                            lastName,
                            birthDate,
                            guardian.getGuardianId()
                        );
                    
                    // Success - both Patient and Guardian created
                    runOnUiThread(() -> {
                        Toast.makeText(RegisterChildActivity.this,
                            "Child and guardian account registered successfully!\n" +
                            "Guardian can login with username: " + guardianUsername,
                            Toast.LENGTH_LONG).show();
                        
                        // Generate schedule for the child (Room database)
                        com.finalprojectgroupae.immunization.service.ScheduleGenerationService scheduleService =
                            new com.finalprojectgroupae.immunization.service.ScheduleGenerationService(RegisterChildActivity.this);
                        scheduleService.generateScheduleForChild(childId);
                        
                        finish();
                    });
                } else {
                    runOnUiThread(() -> {
                        Toast.makeText(RegisterChildActivity.this,
                            "Error creating guardian record", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(RegisterChildActivity.this,
                        "Error creating patient/guardian: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        } catch (Exception e) {
            runOnUiThread(() -> {
                Toast.makeText(RegisterChildActivity.this,
                    "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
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

