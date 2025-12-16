package com.finalprojectgroupae.immunization;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.finalprojectgroupae.immunization.data.repository.UserRepository;
import com.finalprojectgroupae.immunization.databinding.ActivityForgotPasswordBinding;

/**
 * Activity for users to reset their forgotten password.
 * Users can create a new password if they forgot their old one.
 */
public class ForgotPasswordActivity extends AppCompatActivity {

    private ActivityForgotPasswordBinding binding;
    private UserRepository userRepository;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(this);
        super.onCreate(savedInstanceState);
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Reset Password");
        }

        userRepository = new UserRepository(this);

        setupListeners();
    }

    private void setupListeners() {
        binding.btnResetPassword.setOnClickListener(v -> resetPassword());
    }

    private void resetPassword() {
        clearErrors();

        String username = binding.inputUsername.getText() != null ?
            binding.inputUsername.getText().toString().trim() : "";
        String newPassword = binding.inputNewPassword.getText() != null ?
            binding.inputNewPassword.getText().toString() : "";
        String confirmPassword = binding.inputConfirmPassword.getText() != null ?
            binding.inputConfirmPassword.getText().toString() : "";

        // Validate inputs
        if (TextUtils.isEmpty(username)) {
            binding.usernameLayout.setError("Username is required");
            return;
        }

        if (TextUtils.isEmpty(newPassword)) {
            binding.newPasswordLayout.setError("New password is required");
            return;
        }

        if (newPassword.length() < 3) {
            binding.newPasswordLayout.setError("Password must be at least 3 characters");
            return;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            binding.confirmPasswordLayout.setError("Please confirm your password");
            return;
        }

        if (!TextUtils.equals(newPassword, confirmPassword)) {
            binding.confirmPasswordLayout.setError("Passwords do not match");
            return;
        }

        // Check if user exists first
        userRepository.getUserByUsername(username, new UserRepository.RepositoryCallback<com.finalprojectgroupae.immunization.data.database.entity.UserEntity>() {
            @Override
            public void onSuccess(com.finalprojectgroupae.immunization.data.database.entity.UserEntity user) {
                if (user != null) {
                    // User exists, update password
                    userRepository.updatePassword(username, newPassword, new UserRepository.RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            runOnUiThread(() -> {
                                Toast.makeText(ForgotPasswordActivity.this,
                                    "Password reset successfully! You can now login with your new password.",
                                    Toast.LENGTH_LONG).show();
                                finish();
                            });
                        }

                        @Override
                        public void onError(Exception error) {
                            runOnUiThread(() -> {
                                Toast.makeText(ForgotPasswordActivity.this,
                                    "Error resetting password: " + error.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                            });
                        }
                    });
                } else {
                    runOnUiThread(() -> {
                        binding.usernameLayout.setError("Username not found");
                    });
                }
            }

            @Override
            public void onError(Exception error) {
                runOnUiThread(() -> {
                    binding.usernameLayout.setError("Username not found");
                });
            }
        });
    }

    private void clearErrors() {
        binding.usernameLayout.setError(null);
        binding.newPasswordLayout.setError(null);
        binding.confirmPasswordLayout.setError(null);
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

