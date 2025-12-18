package com.finalprojectgroupae.immunization.ui.components;

import android.content.Context;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;

import com.finalprojectgroupae.immunization.R;
import com.finalprojectgroupae.immunization.utils.CountryCode;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

/**
 * Helper class to manage phone number input with country code selection.
 * 
 * Features:
 * - Country code dropdown with flags
 * - Automatic digit limit based on selected country
 * - Real-time validation
 * - Helper text with expected format
 */
public class PhoneInputHelper {

    private final Context context;
    private final AutoCompleteTextView countryDropdown;
    private final TextInputLayout countryLayout;
    private final TextInputEditText phoneInput;
    private final TextInputLayout phoneLayout;
    
    private CountryCode selectedCountry;
    private final List<CountryCode> countries;
    private OnPhoneChangedListener listener;

    public interface OnPhoneChangedListener {
        void onPhoneChanged(String fullPhoneNumber, boolean isValid);
    }

    /**
     * Initialize with view references from included layout
     */
    public PhoneInputHelper(View rootView) {
        this.context = rootView.getContext();
        this.countryDropdown = rootView.findViewById(R.id.countryCodeDropdown);
        this.countryLayout = rootView.findViewById(R.id.countryCodeLayout);
        this.phoneInput = rootView.findViewById(R.id.phoneNumberInput);
        this.phoneLayout = rootView.findViewById(R.id.phoneNumberLayout);
        this.countries = CountryCode.getCountryList();
        this.selectedCountry = CountryCode.getDefault();
        
        setup();
    }

    /**
     * Initialize with individual view references
     */
    public PhoneInputHelper(Context context, 
                           AutoCompleteTextView countryDropdown,
                           TextInputLayout countryLayout,
                           TextInputEditText phoneInput,
                           TextInputLayout phoneLayout) {
        this.context = context;
        this.countryDropdown = countryDropdown;
        this.countryLayout = countryLayout;
        this.phoneInput = phoneInput;
        this.phoneLayout = phoneLayout;
        this.countries = CountryCode.getCountryList();
        this.selectedCountry = CountryCode.getDefault();
        
        setup();
    }

    private void setup() {
        setupCountryDropdown();
        setupPhoneInput();
        updatePhoneHint();
    }

    private void setupCountryDropdown() {
        // Create adapter with country display format
        String[] countryDisplayList = new String[countries.size()];
        for (int i = 0; i < countries.size(); i++) {
            countryDisplayList[i] = countries.get(i).getFullDisplay();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            context,
            android.R.layout.simple_dropdown_item_1line,
            countryDisplayList
        );

        countryDropdown.setAdapter(adapter);
        
        // Set default selection
        countryDropdown.setText(selectedCountry.getDisplayText(), false);

        // Handle country selection
        countryDropdown.setOnItemClickListener((parent, view, position, id) -> {
            selectedCountry = countries.get(position);
            countryDropdown.setText(selectedCountry.getDisplayText(), false);
            updatePhoneHint();
            validatePhone();
            
            // Clear and reset input to match new country's rules
            if (phoneInput.getText() != null) {
                String currentPhone = phoneInput.getText().toString();
                if (!currentPhone.isEmpty()) {
                    validatePhone();
                }
            }
        });
    }

    private void setupPhoneInput() {
        phoneInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                validatePhone();
            }
        });

        // Initial max length
        updateMaxLength();
    }

    private void updatePhoneHint() {
        if (phoneLayout != null && selectedCountry != null) {
            String hint = "Enter " + selectedCountry.minDigits;
            if (selectedCountry.minDigits != selectedCountry.maxDigits) {
                hint += "-" + selectedCountry.maxDigits;
            }
            hint += " digits";
            phoneLayout.setHelperText(hint);
            phoneLayout.setCounterMaxLength(selectedCountry.maxDigits);
            updateMaxLength();
        }
    }

    private void updateMaxLength() {
        if (phoneInput != null && selectedCountry != null) {
            // Allow some extra characters for formatting (spaces, dashes)
            int maxLen = selectedCountry.maxDigits + 3;
            phoneInput.setFilters(new InputFilter[] { new InputFilter.LengthFilter(maxLen) });
        }
    }

    private void validatePhone() {
        if (phoneInput == null || phoneInput.getText() == null) return;
        
        String phone = phoneInput.getText().toString();
        String cleanPhone = phone.replaceAll("[^0-9]", "");
        
        boolean isValid = false;
        String error = null;

        if (cleanPhone.isEmpty()) {
            // Empty is not an error until they start typing
            error = null;
        } else if (cleanPhone.length() < selectedCountry.minDigits) {
            error = "Phone number too short (min " + selectedCountry.minDigits + " digits)";
        } else if (cleanPhone.length() > selectedCountry.maxDigits) {
            error = "Phone number too long (max " + selectedCountry.maxDigits + " digits)";
        } else {
            isValid = true;
        }

        phoneLayout.setError(error);

        if (listener != null) {
            String fullNumber = isValid ? selectedCountry.getFullPhoneNumber(phone) : null;
            listener.onPhoneChanged(fullNumber, isValid);
        }
    }

    /**
     * Set listener for phone number changes
     */
    public void setOnPhoneChangedListener(OnPhoneChangedListener listener) {
        this.listener = listener;
    }

    /**
     * Get the full phone number with country code
     * @return Full phone number or null if invalid
     */
    public String getFullPhoneNumber() {
        if (phoneInput == null || phoneInput.getText() == null) return null;
        String phone = phoneInput.getText().toString();
        if (selectedCountry.isValidPhoneNumber(phone)) {
            return selectedCountry.getFullPhoneNumber(phone);
        }
        return null;
    }

    /**
     * Get just the phone number without country code
     */
    public String getPhoneNumber() {
        if (phoneInput == null || phoneInput.getText() == null) return "";
        return phoneInput.getText().toString().replaceAll("[^0-9]", "");
    }

    /**
     * Get the selected country code
     */
    public CountryCode getSelectedCountry() {
        return selectedCountry;
    }

    /**
     * Get the dial code (e.g., "+250")
     */
    public String getDialCode() {
        return selectedCountry != null ? selectedCountry.dialCode : "";
    }

    /**
     * Check if current phone number is valid
     */
    public boolean isValid() {
        if (phoneInput == null || phoneInput.getText() == null) return false;
        return selectedCountry.isValidPhoneNumber(phoneInput.getText().toString());
    }

    /**
     * Set the phone number (will parse and set country if included)
     */
    public void setPhoneNumber(String fullPhoneNumber) {
        if (fullPhoneNumber == null || fullPhoneNumber.isEmpty()) return;

        // Try to detect country code
        for (CountryCode country : countries) {
            if (fullPhoneNumber.startsWith(country.dialCode)) {
                selectedCountry = country;
                countryDropdown.setText(selectedCountry.getDisplayText(), false);
                String localNumber = fullPhoneNumber.substring(country.dialCode.length());
                phoneInput.setText(localNumber);
                updatePhoneHint();
                return;
            }
        }

        // If no country code found, just set the number
        phoneInput.setText(fullPhoneNumber);
    }

    /**
     * Set country by code (e.g., "RW", "UG")
     */
    public void setCountry(String countryCode) {
        CountryCode country = CountryCode.findByCode(countryCode);
        if (country != null) {
            selectedCountry = country;
            countryDropdown.setText(selectedCountry.getDisplayText(), false);
            updatePhoneHint();
            validatePhone();
        }
    }

    /**
     * Clear all input
     */
    public void clear() {
        if (phoneInput != null) {
            phoneInput.setText("");
        }
        phoneLayout.setError(null);
    }

    /**
     * Set error message on phone input
     */
    public void setError(String error) {
        if (phoneLayout != null) {
            phoneLayout.setError(error);
        }
    }

    /**
     * Get validation error message or null if valid
     */
    public String getValidationError() {
        if (phoneInput == null || phoneInput.getText() == null) {
            return "Phone number is required";
        }
        
        String phone = phoneInput.getText().toString();
        String cleanPhone = phone.replaceAll("[^0-9]", "");

        if (cleanPhone.isEmpty()) {
            return "Phone number is required";
        } else if (cleanPhone.length() < selectedCountry.minDigits) {
            return "Phone number must be at least " + selectedCountry.minDigits + " digits for " + selectedCountry.name;
        } else if (cleanPhone.length() > selectedCountry.maxDigits) {
            return "Phone number must be at most " + selectedCountry.maxDigits + " digits for " + selectedCountry.name;
        }
        
        return null;
    }
}

