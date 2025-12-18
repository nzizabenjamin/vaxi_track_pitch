package com.finalprojectgroupae.immunization;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.finalprojectgroupae.immunization.data.AuthManager;
import com.finalprojectgroupae.immunization.databinding.ActivitySignUpBinding;
import com.finalprojectgroupae.immunization.ui.components.PhoneInputHelper;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;

public class SignUpActivity extends AppCompatActivity {

    private ActivitySignUpBinding binding;
    private AuthManager authManager;
    private PhoneInputHelper phoneInputHelper;

    @Override
    protected void attachBaseContext(android.content.Context newBase) {
        super.attachBaseContext(com.finalprojectgroupae.immunization.utils.LanguageManager.applyLanguage(newBase));
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        com.finalprojectgroupae.immunization.utils.ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        binding = ActivitySignUpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);
        binding.toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        authManager = new AuthManager(this);

        // Setup phone input with country code
        setupPhoneInput();

        binding.roleToggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            ensureRoleSelected(group, checkedId, isChecked);
            updateUsernameFieldForRole();
        });
        binding.roleToggle.check(binding.roleParent.getId());
        updateUsernameFieldForRole();

        binding.btnCreateAccount.setOnClickListener(v -> attemptSignUp());
    }

    private void setupPhoneInput() {
        phoneInputHelper = new PhoneInputHelper(
            this,
            binding.countryCodeDropdown,
            binding.countryCodeLayout,
            binding.phoneNumberInput,
            binding.phoneNumberLayout
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }

    private void ensureRoleSelected(MaterialButtonToggleGroup group, int checkedId, boolean isChecked) {
        if (!isChecked && group.getCheckedButtonId() == MaterialButtonToggleGroup.NO_ID) {
            group.check(binding.roleParent.getId());
        }
    }

    /**
     * Updates the username field hint and input type based on selected role.
     * For Parent/Guardian: allows email or name
     * For CHW: uses username
     */
    private void updateUsernameFieldForRole() {
        String role = getSelectedRole();
        if (AuthManager.ROLE_PARENT.equals(role)) {
            binding.usernameLayout.setHint(getString(R.string.hint_email_or_name));
            // Allow both text and email format for flexibility
            binding.inputUsername.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        } else {
            binding.usernameLayout.setHint(getString(R.string.hint_username));
            binding.inputUsername.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        }
    }

    private void attemptSignUp() {
        clearErrors();

        String name = getInputText(binding.inputName);
        String username = getInputText(binding.inputUsername);
        String password = getInputText(binding.inputPassword);
        String confirmPassword = getInputText(binding.inputPasswordConfirm);
        String role = getSelectedRole();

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
        if (!TextUtils.equals(password, confirmPassword)) {
            binding.passwordConfirmLayout.setError(getString(R.string.error_password_mismatch));
            return;
        }

        // Validate phone number
        String phoneValidationError = phoneInputHelper.getValidationError();
        if (phoneValidationError != null) {
            phoneInputHelper.setError(phoneValidationError);
            return;
        }

        String fullPhoneNumber = phoneInputHelper.getFullPhoneNumber();

        boolean created = authManager.signUp(name, username, password, role);
        if (created) {
            // TODO: Save phone number to user profile
            Toast.makeText(this, R.string.msg_signup_success, Toast.LENGTH_SHORT).show();
            finish();
        } else {
            binding.usernameLayout.setError(getString(R.string.error_account_exists));
        }
    }

    private String getSelectedRole() {
        int checkedId = binding.roleToggle.getCheckedButtonId();
        if (checkedId == binding.roleChw.getId()) {
            return AuthManager.ROLE_CHW;
        }
        return AuthManager.ROLE_PARENT;
    }

    private String getInputText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private void clearErrors() {
        binding.nameLayout.setError(null);
        binding.usernameLayout.setError(null);
        binding.passwordLayout.setError(null);
        binding.passwordConfirmLayout.setError(null);
        if (phoneInputHelper != null) {
            phoneInputHelper.setError(null);
        }
    }
}


