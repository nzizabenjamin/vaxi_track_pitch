package com.finalprojectgroupae.immunization.data.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * SQLite database helper for VaxiTrack
 * Manages all database tables for the immunization tracking system
 */
public class VaxiTrackDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "vaxitrack.db";
    private static final int DATABASE_VERSION = 1;

    // Table names
    public static final String TABLE_VACCINE_DEFINITION = "vaccine_definition";
    public static final String TABLE_VACCINE_DOSE = "vaccine_dose";
    public static final String TABLE_PATIENT = "patient";
    public static final String TABLE_CARE_PLAN = "care_plan";
    public static final String TABLE_SCHEDULED_DOSE = "scheduled_dose";
    public static final String TABLE_IMMUNIZATION = "immunization";
    public static final String TABLE_APPOINTMENT = "appointment";
    public static final String TABLE_NOTIFICATION = "notification";

    // VaccineDefinition table
    private static final String CREATE_TABLE_VACCINE_DEFINITION = "CREATE TABLE " + TABLE_VACCINE_DEFINITION + " (" +
            "vaccine_def_id TEXT PRIMARY KEY, " +
            "vaccine_name TEXT NOT NULL, " +
            "vaccine_code TEXT, " +
            "description TEXT, " +
            "manufacturer TEXT, " +
            "is_active INTEGER DEFAULT 1" +
            ")";

    // VaccineDose table
    private static final String CREATE_TABLE_VACCINE_DOSE = "CREATE TABLE " + TABLE_VACCINE_DOSE + " (" +
            "dose_id TEXT PRIMARY KEY, " +
            "vaccine_def_id TEXT NOT NULL, " +
            "dose_number INTEGER NOT NULL, " +
            "age_in_months INTEGER NOT NULL, " +
            "min_interval_days INTEGER DEFAULT 0, " +
            "reminder_days_before TEXT, " + // JSON array of integers
            "is_required INTEGER DEFAULT 1, " +
            "FOREIGN KEY(vaccine_def_id) REFERENCES " + TABLE_VACCINE_DEFINITION + "(vaccine_def_id)" +
            ")";

    // Patient table
    private static final String CREATE_TABLE_PATIENT = "CREATE TABLE " + TABLE_PATIENT + " (" +
            "patient_id TEXT PRIMARY KEY, " +
            "first_name TEXT NOT NULL, " +
            "last_name TEXT NOT NULL, " +
            "date_of_birth INTEGER NOT NULL, " + // Stored as timestamp
            "guardian_id TEXT" +
            ")";

    // CarePlan table
    private static final String CREATE_TABLE_CARE_PLAN = "CREATE TABLE " + TABLE_CARE_PLAN + " (" +
            "care_plan_id TEXT PRIMARY KEY, " +
            "patient_id TEXT NOT NULL, " +
            "status TEXT DEFAULT 'ACTIVE', " +
            "created_date INTEGER NOT NULL, " +
            "updated_date INTEGER NOT NULL, " +
            "FOREIGN KEY(patient_id) REFERENCES " + TABLE_PATIENT + "(patient_id)" +
            ")";

    // ScheduledDose table
    private static final String CREATE_TABLE_SCHEDULED_DOSE = "CREATE TABLE " + TABLE_SCHEDULED_DOSE + " (" +
            "scheduled_dose_id TEXT PRIMARY KEY, " +
            "care_plan_id TEXT NOT NULL, " +
            "dose_id TEXT NOT NULL, " +
            "patient_id TEXT NOT NULL, " +
            "scheduled_date INTEGER NOT NULL, " +
            "status TEXT DEFAULT 'SCHEDULED', " +
            "reminders_sent TEXT, " + // JSON array of timestamps
            "completed_date INTEGER, " +
            "FOREIGN KEY(care_plan_id) REFERENCES " + TABLE_CARE_PLAN + "(care_plan_id), " +
            "FOREIGN KEY(dose_id) REFERENCES " + TABLE_VACCINE_DOSE + "(dose_id), " +
            "FOREIGN KEY(patient_id) REFERENCES " + TABLE_PATIENT + "(patient_id)" +
            ")";

    // Immunization table
    private static final String CREATE_TABLE_IMMUNIZATION = "CREATE TABLE " + TABLE_IMMUNIZATION + " (" +
            "immunization_id TEXT PRIMARY KEY, " +
            "patient_id TEXT NOT NULL, " +
            "scheduled_dose_id TEXT, " +
            "vaccine_code TEXT NOT NULL, " +
            "administered_date INTEGER NOT NULL, " +
            "lot_number TEXT, " +
            "administered_by TEXT, " +
            "status TEXT DEFAULT 'completed', " +
            "FOREIGN KEY(patient_id) REFERENCES " + TABLE_PATIENT + "(patient_id), " +
            "FOREIGN KEY(scheduled_dose_id) REFERENCES " + TABLE_SCHEDULED_DOSE + "(scheduled_dose_id)" +
            ")";

    // Appointment table
    private static final String CREATE_TABLE_APPOINTMENT = "CREATE TABLE " + TABLE_APPOINTMENT + " (" +
            "appointment_id TEXT PRIMARY KEY, " +
            "patient_id TEXT NOT NULL, " +
            "scheduled_dose_id TEXT, " +
            "appointment_date INTEGER NOT NULL, " +
            "status TEXT DEFAULT 'SCHEDULED', " +
            "FOREIGN KEY(patient_id) REFERENCES " + TABLE_PATIENT + "(patient_id), " +
            "FOREIGN KEY(scheduled_dose_id) REFERENCES " + TABLE_SCHEDULED_DOSE + "(scheduled_dose_id)" +
            ")";

    // Notification table
    private static final String CREATE_TABLE_NOTIFICATION = "CREATE TABLE " + TABLE_NOTIFICATION + " (" +
            "notification_id TEXT PRIMARY KEY, " +
            "scheduled_dose_id TEXT NOT NULL, " +
            "recipient_id TEXT NOT NULL, " +
            "type TEXT NOT NULL, " +
            "message TEXT NOT NULL, " +
            "scheduled_date INTEGER NOT NULL, " +
            "sent_date INTEGER, " +
            "status TEXT DEFAULT 'PENDING', " +
            "FOREIGN KEY(scheduled_dose_id) REFERENCES " + TABLE_SCHEDULED_DOSE + "(scheduled_dose_id)" +
            ")";

    public VaxiTrackDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_VACCINE_DEFINITION);
        db.execSQL(CREATE_TABLE_VACCINE_DOSE);
        db.execSQL(CREATE_TABLE_PATIENT);
        db.execSQL(CREATE_TABLE_CARE_PLAN);
        db.execSQL(CREATE_TABLE_SCHEDULED_DOSE);
        db.execSQL(CREATE_TABLE_IMMUNIZATION);
        db.execSQL(CREATE_TABLE_APPOINTMENT);
        db.execSQL(CREATE_TABLE_NOTIFICATION);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop all tables and recreate on upgrade
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NOTIFICATION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_APPOINTMENT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_IMMUNIZATION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCHEDULED_DOSE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CARE_PLAN);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PATIENT);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VACCINE_DOSE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VACCINE_DEFINITION);
        onCreate(db);
    }
}

