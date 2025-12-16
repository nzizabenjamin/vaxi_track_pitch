package com.finalprojectgroupae.immunization.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.databinding.ActivityAdminManageChwBinding;

public class AdminManageCHWActivity extends AppCompatActivity {

    private ActivityAdminManageChwBinding binding;
    private AuthManager authManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminManageChwBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authManager = new AuthManager(this);

        // Check if user is Admin
        String role = authManager.getActiveRole();
        if (!AuthManager.ROLE_ADMIN.equals(role)) {
            Toast.makeText(this, "Only admins can create CHW accounts", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupToolbar();
        setupListeners();
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Create CHW Account");
        }
        binding.toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupListeners() {
        binding.btnCreateCHW.setOnClickListener(v -> attemptCreateCHW());
    }

    private void attemptCreateCHW() {
        clearErrors();

        String name = getInputText(binding.inputName);
        String username = getInputText(binding.inputUsername);
        String password = getInputText(binding.inputPassword);
        String confirmPassword = getInputText(binding.inputPasswordConfirm);

        if (TextUtils.isEmpty(name)) {
            binding.nameLayout.setError(getString(R.string.error_empty_name));
            return;
        }
        if (TextUtils.isEmpty(username)) {
            binding.usernameLayout.setError(getString(R.string.error_empty_username));
            return;
        }
        if (TextUtils.isEmpty(password)) {
            binding.passwordLayout.setError(getString(R.string.error_empty_password));
            return;
        }
        if (password.length() < 4) {
            binding.passwordLayout.setError("Password must be at least 4 characters");
            return;
        }
        if (!TextUtils.equals(password, confirmPassword)) {
            binding.passwordConfirmLayout.setError(getString(R.string.error_password_mismatch));
            return;
        }

        // Create CHW account
        boolean created = authManager.signUp(name, username, password, AuthManager.ROLE_CHW);
        if (created) {
            Toast.makeText(this, "CHW account created successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            binding.usernameLayout.setError("Username already exists");
        }
    }

    private String getInputText(com.google.android.material.textfield.TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private void clearErrors() {
        binding.nameLayout.setError(null);
        binding.usernameLayout.setError(null);
        binding.passwordLayout.setError(null);
        binding.passwordConfirmLayout.setError(null);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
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


