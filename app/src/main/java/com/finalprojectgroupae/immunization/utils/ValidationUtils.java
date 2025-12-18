package com.finalprojectgroupae.immunization.utils;

import android.text.TextUtils;
import android.util.Patterns;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Professional validation utilities for the Immunization Planner & Tracker.
 * 
 * Provides comprehensive input validation for:
 * - User credentials
 * - Child registration data
 * - Contact information
 * - Dates and ages
 * - Medical identifiers
 */
public final class ValidationUtils {

    private static final String TAG = "ValidationUtils";
    
    // Validation patterns
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]{3,50}$");
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s'-]{2,100}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?[0-9]{10,15}$");
    private static final Pattern VILLAGE_PATTERN = Pattern.compile("^[a-zA-Z0-9\\s'-]{2,100}$");
    
    // Date formats
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    private static final SimpleDateFormat DISPLAY_DATE_FORMAT = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());

    private ValidationUtils() {
        // Utility class - no instantiation
    }

    // ==================== USERNAME VALIDATION ====================

    /**
     * Validates a username
     * @return ValidationResult with success or error message
     */
    public static ValidationResult validateUsername(String username) {
        if (TextUtils.isEmpty(username)) {
            return ValidationResult.error("Username is required");
        }
        
        String trimmed = username.trim();
        
        if (trimmed.length() < 3) {
            return ValidationResult.error("Username must be at least 3 characters");
        }
        
        if (trimmed.length() > 50) {
            return ValidationResult.error("Username must be less than 50 characters");
        }
        
        if (!USERNAME_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.error("Username can only contain letters, numbers, dots, underscores, and hyphens");
        }
        
        return ValidationResult.success();
    }

    // ==================== PASSWORD VALIDATION ====================

    /**
     * Validates a password
     * @return ValidationResult with success or error message
     */
    public static ValidationResult validatePassword(String password) {
        if (TextUtils.isEmpty(password)) {
            return ValidationResult.error("Password is required");
        }
        
        if (password.length() < 3) {
            return ValidationResult.error("Password must be at least 3 characters");
        }
        
        if (password.length() > 100) {
            return ValidationResult.error("Password is too long");
        }
        
        return ValidationResult.success();
    }

    /**
     * Validates password strength (for production use)
     */
    public static ValidationResult validatePasswordStrength(String password) {
        ValidationResult basic = validatePassword(password);
        if (!basic.isValid()) {
            return basic;
        }
        
        boolean hasUpper = false, hasLower = false, hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            if (Character.isLowerCase(c)) hasLower = true;
            if (Character.isDigit(c)) hasDigit = true;
        }
        
        if (password.length() < 8) {
            return ValidationResult.warning("Password should be at least 8 characters for better security");
        }
        
        if (!hasUpper || !hasLower || !hasDigit) {
            return ValidationResult.warning("Password should contain uppercase, lowercase, and numbers");
        }
        
        return ValidationResult.success();
    }

    // ==================== NAME VALIDATION ====================

    /**
     * Validates a person's name (child or guardian)
     */
    public static ValidationResult validateName(String name) {
        if (TextUtils.isEmpty(name)) {
            return ValidationResult.error("Name is required");
        }
        
        String trimmed = name.trim();
        
        if (trimmed.length() < 2) {
            return ValidationResult.error("Name must be at least 2 characters");
        }
        
        if (trimmed.length() > 100) {
            return ValidationResult.error("Name is too long");
        }
        
        if (!NAME_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.error("Name contains invalid characters");
        }
        
        return ValidationResult.success();
    }

    // ==================== PHONE VALIDATION ====================

    /**
     * Validates a phone number
     */
    public static ValidationResult validatePhone(String phone) {
        if (TextUtils.isEmpty(phone)) {
            return ValidationResult.error("Phone number is required");
        }
        
        String cleaned = phone.replaceAll("[\\s-()]", "");
        
        if (!PHONE_PATTERN.matcher(cleaned).matches()) {
            return ValidationResult.error("Please enter a valid phone number");
        }
        
        return ValidationResult.success();
    }

    // ==================== EMAIL VALIDATION ====================

    /**
     * Validates an email address
     */
    public static ValidationResult validateEmail(String email) {
        if (TextUtils.isEmpty(email)) {
            return ValidationResult.success(); // Email is optional
        }
        
        String trimmed = email.trim();
        
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
            return ValidationResult.error("Please enter a valid email address");
        }
        
        return ValidationResult.success();
    }

    // ==================== DATE VALIDATION ====================

    /**
     * Validates a birth date (must be in the past, not too old)
     */
    public static ValidationResult validateBirthDate(Date birthDate) {
        if (birthDate == null) {
            return ValidationResult.error("Birth date is required");
        }
        
        Calendar today = Calendar.getInstance();
        Calendar birth = Calendar.getInstance();
        birth.setTime(birthDate);
        
        // Cannot be in the future
        if (birth.after(today)) {
            return ValidationResult.error("Birth date cannot be in the future");
        }
        
        // Cannot be more than 18 years ago (for child immunization)
        Calendar maxAge = Calendar.getInstance();
        maxAge.add(Calendar.YEAR, -18);
        if (birth.before(maxAge)) {
            return ValidationResult.error("Child must be under 18 years old");
        }
        
        return ValidationResult.success();
    }

    /**
     * Validates a birth date string
     */
    public static ValidationResult validateBirthDateString(String dateString) {
        if (TextUtils.isEmpty(dateString)) {
            return ValidationResult.error("Birth date is required");
        }
        
        try {
            Date date = DATE_FORMAT.parse(dateString);
            return validateBirthDate(date);
        } catch (ParseException e) {
            return ValidationResult.error("Invalid date format. Use yyyy-MM-dd");
        }
    }

    /**
     * Validates an appointment/schedule date (must be in the future)
     */
    public static ValidationResult validateFutureDate(Date date) {
        if (date == null) {
            return ValidationResult.error("Date is required");
        }
        
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        
        if (date.before(today.getTime())) {
            return ValidationResult.error("Date must be today or in the future");
        }
        
        // Cannot be more than 5 years in the future
        Calendar maxDate = Calendar.getInstance();
        maxDate.add(Calendar.YEAR, 5);
        if (date.after(maxDate.getTime())) {
            return ValidationResult.error("Date is too far in the future");
        }
        
        return ValidationResult.success();
    }

    // ==================== LOCATION VALIDATION ====================

    /**
     * Validates a village/location name
     */
    public static ValidationResult validateVillage(String village) {
        if (TextUtils.isEmpty(village)) {
            return ValidationResult.error("Village/Location is required");
        }
        
        String trimmed = village.trim();
        
        if (trimmed.length() < 2) {
            return ValidationResult.error("Village name is too short");
        }
        
        if (!VILLAGE_PATTERN.matcher(trimmed).matches()) {
            return ValidationResult.error("Village name contains invalid characters");
        }
        
        return ValidationResult.success();
    }

    // ==================== AGE CALCULATION ====================

    /**
     * Calculates age in months from birth date
     */
    public static int calculateAgeInMonths(Date birthDate) {
        if (birthDate == null) {
            return 0;
        }
        
        Calendar birth = Calendar.getInstance();
        birth.setTime(birthDate);
        Calendar today = Calendar.getInstance();
        
        int years = today.get(Calendar.YEAR) - birth.get(Calendar.YEAR);
        int months = today.get(Calendar.MONTH) - birth.get(Calendar.MONTH);
        
        int totalMonths = years * 12 + months;
        
        // Adjust if day of month hasn't passed yet
        if (today.get(Calendar.DAY_OF_MONTH) < birth.get(Calendar.DAY_OF_MONTH)) {
            totalMonths--;
        }
        
        return Math.max(0, totalMonths);
    }

    /**
     * Calculates age in weeks from birth date
     */
    public static int calculateAgeInWeeks(Date birthDate) {
        if (birthDate == null) {
            return 0;
        }
        
        long diffMillis = System.currentTimeMillis() - birthDate.getTime();
        long weeks = diffMillis / (7L * 24 * 60 * 60 * 1000);
        return (int) Math.max(0, weeks);
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Sanitizes input by trimming and normalizing whitespace
     */
    public static String sanitize(String input) {
        if (input == null) {
            return "";
        }
        return input.trim().replaceAll("\\s+", " ");
    }

    /**
     * Normalizes a username to lowercase
     */
    public static String normalizeUsername(String username) {
        return sanitize(username).toLowerCase(Locale.getDefault());
    }

    /**
     * Formats a date for display
     */
    public static String formatDateForDisplay(Date date) {
        if (date == null) {
            return "";
        }
        return DISPLAY_DATE_FORMAT.format(date);
    }

    /**
     * Formats a date for storage
     */
    public static String formatDateForStorage(Date date) {
        if (date == null) {
            return "";
        }
        return DATE_FORMAT.format(date);
    }

    /**
     * Parses a date string
     */
    public static Date parseDate(String dateString) {
        if (TextUtils.isEmpty(dateString)) {
            return null;
        }
        try {
            return DATE_FORMAT.parse(dateString);
        } catch (ParseException e) {
            return null;
        }
    }

    // ==================== VALIDATION RESULT ====================

    /**
     * Represents the result of a validation check
     */
    public static class ValidationResult {
        private final boolean valid;
        private final String message;
        private final boolean warning;

        private ValidationResult(boolean valid, String message, boolean warning) {
            this.valid = valid;
            this.message = message;
            this.warning = warning;
        }

        public static ValidationResult success() {
            return new ValidationResult(true, null, false);
        }

        public static ValidationResult error(String message) {
            return new ValidationResult(false, message, false);
        }

        public static ValidationResult warning(String message) {
            return new ValidationResult(true, message, true);
        }

        public boolean isValid() {
            return valid;
        }

        public boolean hasWarning() {
            return warning;
        }

        public String getMessage() {
            return message;
        }
    }
}

