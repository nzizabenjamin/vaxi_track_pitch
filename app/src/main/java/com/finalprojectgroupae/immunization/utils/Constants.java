package com.finalprojectgroupae.immunization.utils;

/**
 * Application-wide constants for the Immunization Planner & Tracker.
 * 
 * Centralized configuration for:
 * - API endpoints
 * - Database settings
 * - Business rules
 * - Feature flags
 */
public final class Constants {

    private Constants() {
        // Utility class - no instantiation
    }

    // ==================== APPLICATION ====================
    
    public static final String APP_NAME = "Immunization Planner & Tracker";
    public static final String APP_VERSION = "2.0";
    public static final int DATABASE_VERSION = 4;

    // ==================== API CONFIGURATION ====================
    
    /** FHIR R4 Server Base URL */
    public static final String FHIR_BASE_URL = "https://hapi.fhir.org/baseR4/";
    
    /** API timeout in seconds */
    public static final int API_TIMEOUT_SECONDS = 30;
    
    /** Maximum retry attempts for API calls */
    public static final int MAX_API_RETRIES = 3;
    
    /** Retry delay in milliseconds */
    public static final long API_RETRY_DELAY_MS = 1000;

    // ==================== DATABASE ====================
    
    public static final String DATABASE_NAME = "immunization_db";
    
    // ==================== AUTHENTICATION ====================
    
    /** Session timeout in milliseconds (24 hours) */
    public static final long SESSION_TIMEOUT_MS = 24 * 60 * 60 * 1000;
    
    /** Minimum password length */
    public static final int MIN_PASSWORD_LENGTH = 3;
    
    /** Minimum username length */
    public static final int MIN_USERNAME_LENGTH = 3;

    // ==================== USER ROLES ====================
    
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_CHW = "chw";
    public static final String ROLE_PARENT = "parent";
    public static final String ROLE_HEALTH_OFFICER = "health_officer";

    // ==================== CHILD REGISTRATION ====================
    
    /** Maximum age for child registration (in years) */
    public static final int MAX_CHILD_AGE_YEARS = 18;
    
    /** Minimum age for child registration (in days) */
    public static final int MIN_CHILD_AGE_DAYS = 0;

    // ==================== IMMUNIZATION SCHEDULE (WHO) ====================
    
    /** Weeks for 6-week vaccines */
    public static final int WEEKS_6_VACCINES = 6;
    
    /** Weeks for 10-week vaccines */
    public static final int WEEKS_10_VACCINES = 10;
    
    /** Weeks for 14-week vaccines */
    public static final int WEEKS_14_VACCINES = 14;
    
    /** Months for 9-month vaccines */
    public static final int MONTHS_9_VACCINES = 9;
    
    /** Months for 15-month vaccines */
    public static final int MONTHS_15_VACCINES = 15;
    
    /** Months for 18-month vaccines */
    public static final int MONTHS_18_VACCINES = 18;

    // ==================== VACCINE STATUSES ====================
    
    public static final String STATUS_DUE = "due";
    public static final String STATUS_OVERDUE = "overdue";
    public static final String STATUS_COMPLETED = "completed";
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_SCHEDULED = "scheduled";

    // ==================== COMMUNICATION CHANNELS ====================
    
    public static final String CHANNEL_SMS = "SMS";
    public static final String CHANNEL_PUSH = "Push";
    public static final String CHANNEL_WHATSAPP = "WhatsApp";
    public static final String CHANNEL_USSD = "USSD";

    // ==================== CARE PLAN STATUSES ====================
    
    public static final String CARE_PLAN_ACTIVE = "active";
    public static final String CARE_PLAN_COMPLETED = "completed";
    public static final String CARE_PLAN_ON_HOLD = "on-hold";
    public static final String CARE_PLAN_REVOKED = "revoked";

    // ==================== PREFERENCES KEYS ====================
    
    public static final String PREF_THEME = "pref_theme";
    public static final String PREF_LANGUAGE = "pref_language";
    public static final String PREF_USER_SESSION = "user_session";
    public static final String PREF_LAST_SYNC = "last_sync";
    public static final String PREF_FIRST_LAUNCH = "first_launch";

    // ==================== INTENT EXTRAS ====================
    
    public static final String EXTRA_CHILD_ID = "child_id";
    public static final String EXTRA_USER_ID = "user_id";
    public static final String EXTRA_APPOINTMENT_ID = "appointment_id";
    public static final String EXTRA_FROM_NOTIFICATION = "from_notification";

    // ==================== REQUEST CODES ====================
    
    public static final int REQUEST_CODE_REGISTER_CHILD = 1001;
    public static final int REQUEST_CODE_EDIT_CHILD = 1002;
    public static final int REQUEST_CODE_RECORD_IMMUNIZATION = 1003;
    public static final int REQUEST_CODE_CAMERA = 1004;
    public static final int REQUEST_CODE_PERMISSIONS = 1005;

    // ==================== NOTIFICATION ====================
    
    public static final String NOTIFICATION_CHANNEL_ID = "immunization_reminders";
    public static final String NOTIFICATION_CHANNEL_NAME = "Immunization Reminders";
    
    // ==================== DATE FORMATS ====================
    
    public static final String DATE_FORMAT_STORAGE = "yyyy-MM-dd";
    public static final String DATE_FORMAT_DISPLAY = "MMM dd, yyyy";
    public static final String DATE_FORMAT_FHIR = "yyyy-MM-dd";
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    // ==================== FHIR SYSTEMS ====================
    
    public static final String FHIR_SYSTEM_CVX = "http://hl7.org/fhir/sid/cvx";
    public static final String FHIR_SYSTEM_PATIENT_ID = "http://immunization-app.rw/patient-id";
    public static final String FHIR_SYSTEM_CHILD_ID = "http://immunization-app.rw/child-id";
    public static final String FHIR_SYSTEM_USER_ID = "http://immunization-app.rw/user-id";
}

