package com.finalprojectgroupae.immunization;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.data.ChildDataSeeder;
import com.finalprojectgroupae.immunization.utils.LanguageManager;
import com.finalprojectgroupae.immunization.databinding.ActivityLoginBinding;
import com.google.android.material.button.MaterialButtonToggleGroup;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthManager authManager;
    private String preSelectedRole = null;

    @Override
    protected void attachBaseContext(Context newBase) {
        Context context = com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(newBase);
        if (context != null) {
            super.attachBaseContext(context);
        } else {
            super.attachBaseContext(newBase);
        }
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        try {
            authManager = new AuthManager(this);
            // Seed users and wait for completion before allowing login
            seedUsersAndPrepare();
            authManager.logout(); // force re-authentication on every fresh app launch
        } catch (Exception e) {
            android.util.Log.e("LoginActivity", "Error initializing AuthManager", e);
            Toast.makeText(this, "Error initializing app. Please restart.", Toast.LENGTH_LONG).show();
        }

        // Check if role was pre-selected from WelcomeActivity
        preSelectedRole = getIntent().getStringExtra(WelcomeActivity.EXTRA_SELECTED_ROLE);
        if (preSelectedRole != null) {
            // Hide role toggle since role is already selected
            binding.roleLabel.setVisibility(View.GONE);
            binding.roleToggle.setVisibility(View.GONE);
            
            // Update title based on role
            updateTitleForRole(preSelectedRole);
        } else {
            // Show role toggle for manual selection
            binding.roleToggle.addOnButtonCheckedListener(this::handleRoleToggleState);
            binding.roleToggle.check(binding.roleParent.getId());
        }

        binding.btnLogin.setOnClickListener(v -> attemptLogin());
        binding.btnForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(this, ForgotPasswordActivity.class);
            startActivity(intent);
        });
        
        // Language selection button
        binding.btnLanguage.setOnClickListener(v -> showLanguageDialog());
        updateLanguageButtonText();
        
        // Back button to return to Welcome page
        binding.btnBack.setOnClickListener(v -> navigateToWelcome());
        
        // Change Role button to return to Welcome page
        binding.btnChangeRole.setOnClickListener(v -> navigateToWelcome());
        
        // Handle abort on back button or cancel
        binding.inputPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });
        
        // Handle back button press using modern approach
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                navigateToWelcome();
            }
        });
    }

    private void updateTitleForRole(String role) {
        String roleTitle;
        switch (role) {
            case AuthManager.ROLE_ADMIN:
                roleTitle = "Administrator Login";
                break;
            case AuthManager.ROLE_CHW:
                roleTitle = "CHW Login";
                break;
            case AuthManager.ROLE_PARENT:
            default:
                roleTitle = "Parent/Guardian Login";
                break;
        }
        binding.loginTitle.setText(roleTitle);
        binding.loginSubtitle.setText("Enter your credentials to continue");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }

    private void handleRoleToggleState(MaterialButtonToggleGroup group, int checkedId, boolean isChecked) {
        if (!isChecked) {
            // Ensure at least one role stays selected.
            if (group.getCheckedButtonId() == View.NO_ID) {
                group.check(binding.roleParent.getId());
            }
        }
    }

    private void attemptLogin() {
        clearErrors();
        String username = binding.inputUsername.getText() != null ? binding.inputUsername.getText().toString().trim() : "";
        String password = binding.inputPassword.getText() != null ? binding.inputPassword.getText().toString() : "";
        String role = getSelectedRole();

        if (TextUtils.isEmpty(username)) {
            binding.usernameLayout.setError(getString(R.string.error_empty_username));
            return;
        }
        if (TextUtils.isEmpty(password)) {
            binding.passwordLayout.setError(getString(R.string.error_empty_password));
            return;
        }

        // Handle Invalid Password - extended use case
        if (password.length() < 3) {
            handleInvalidPassword("Password is too short");
            return;
        }

        boolean success = authManager.login(username, password, role);
        if (success) {
            Toast.makeText(this, R.string.msg_login_success, Toast.LENGTH_SHORT).show();
            navigateToDashboard();
        } else {
            handleInvalidPassword("Invalid username or password");
        }
    }

    /**
     * Handles invalid password scenario - extends Login use case.
     * Implements "Handle Invalid Password" use case.
     */
    private void handleInvalidPassword(String message) {
        binding.passwordLayout.setError(message);
        binding.inputPassword.setText("");
        binding.inputPassword.requestFocus();
        Toast.makeText(this, "Invalid credentials. Please try again.", Toast.LENGTH_SHORT).show();
    }

    /**
     * Handles abort scenario - extends Login use case.
     * Implements "Handle Abort" use case.
     */
    private void handleAbort() {
        clearErrors();
        binding.inputUsername.setText("");
        binding.inputPassword.setText("");
        binding.inputUsername.requestFocus();
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String getSelectedRole() {
        // Use pre-selected role from WelcomeActivity if available
        if (preSelectedRole != null) {
            return preSelectedRole;
        }
        
        // Otherwise use role toggle selection
        int checkedId = binding.roleToggle.getCheckedButtonId();
        if (checkedId == binding.roleAdmin.getId()) {
            return AuthManager.ROLE_ADMIN;
        } else if (checkedId == binding.roleChw.getId()) {
            return AuthManager.ROLE_CHW;
        }
        return AuthManager.ROLE_PARENT;
    }

    private void clearErrors() {
        binding.usernameLayout.setError(null);
        binding.passwordLayout.setError(null);
    }
    
    /**
     * Seeds users and children in background and shows a brief loading state
     */
    private void seedUsersAndPrepare() {
        binding.btnLogin.setEnabled(false);
        binding.btnLogin.setText("Preparing...");
        
        new Thread(() -> {
            try {
                // Give database time to initialize
                Thread.sleep(300);
                // Seed users first
                authManager.ensureSeedUsers();
                // Wait for users to be seeded
                Thread.sleep(500);
                // Then seed children for each parent
                ChildDataSeeder.seedChildren(LoginActivity.this);
                // Wait for seeding to complete
                Thread.sleep(500);
            } catch (InterruptedException e) {
                android.util.Log.e("LoginActivity", "Seed interrupted", e);
            }
            
            runOnUiThread(() -> {
                if (binding != null) {
                    binding.btnLogin.setEnabled(true);
                    binding.btnLogin.setText(getString(R.string.action_login));
                }
            });
        }).start();
    }
    
    /**
     * Updates the language button text to show current language
     */
    private void updateLanguageButtonText() {
        String currentLanguage = LanguageManager.getLanguage(this);
        String displayName = LanguageManager.getLanguageDisplayName(currentLanguage);
        binding.btnLanguage.setText(getString(R.string.settings_language) + ": " + displayName);
    }
    
    /**
     * Shows a dialog to select the app language
     */
    private void showLanguageDialog() {
        String currentLanguage = LanguageManager.getLanguage(this);
        String[] languages = {
            LanguageManager.LANGUAGE_ENGLISH,
            LanguageManager.LANGUAGE_KINYARWANDA,
            LanguageManager.LANGUAGE_FRENCH
        };
        String[] languageNames = {
            getString(R.string.language_english),
            getString(R.string.language_kinyarwanda),
            getString(R.string.language_french)
        };
        
        int selectedIndex = 0;
        for (int i = 0; i < languages.length; i++) {
            if (languages[i].equals(currentLanguage)) {
                selectedIndex = i;
                break;
            }
        }
        
        new AlertDialog.Builder(this)
            .setTitle(getString(R.string.settings_language))
            .setSingleChoiceItems(languageNames, selectedIndex, (dialog, which) -> {
                String selectedLanguage = languages[which];
                LanguageManager.setLanguage(this, selectedLanguage);
                dialog.dismiss();
                // Recreate activity to apply language immediately
                recreate();
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }
    
    /**
     * Navigate back to WelcomeActivity for role selection
     */
    private void navigateToWelcome() {
        Intent intent = new Intent(this, WelcomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}


