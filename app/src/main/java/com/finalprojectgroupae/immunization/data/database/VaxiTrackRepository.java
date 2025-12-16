package com.finalprojectgroupae.immunization.data.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.finalprojectgroupae.immunization.data.model.Appointment;
import com.finalprojectgroupae.immunization.data.model.CarePlan;
import com.finalprojectgroupae.immunization.data.model.Guardian;
import com.finalprojectgroupae.immunization.data.model.Immunization;
import com.finalprojectgroupae.immunization.data.model.Notification;
import com.finalprojectgroupae.immunization.data.model.Patient;
import com.finalprojectgroupae.immunization.data.model.ScheduledDose;
import com.finalprojectgroupae.immunization.data.model.User;
import com.finalprojectgroupae.immunization.data.model.VaccineDefinition;
import com.finalprojectgroupae.immunization.data.model.VaccineDose;
import com.finalprojectgroupae.immunization.data.model.enums.DoseStatus;
import com.finalprojectgroupae.immunization.data.model.enums.NotificationStatus;
import com.finalprojectgroupae.immunization.data.model.enums.NotificationType;
import com.finalprojectgroupae.immunization.data.model.enums.UserRole;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Repository for VaxiTrack that handles all CRUD operations with the SQLite database.
 * Abstracts the data layer from the business logic.
 */
public class VaxiTrackRepository {
    private final VaxiTrackDatabaseHelper dbHelper;
    private final Gson gson;

    public VaxiTrackRepository(Context context) {
        dbHelper = new VaxiTrackDatabaseHelper(context);
        gson = new Gson();
    }

    //region User Operations
    public void addUser(User user) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("user_id", user.getUserId());
        values.put("username", user.getUsername());
        values.put("password", user.getPassword());
        values.put("first_name", user.getFirstName());
        values.put("last_name", user.getLastName());
        values.put("email", user.getEmail());
        values.put("phone_number", user.getPhoneNumber());
        values.put("role", user.getRole().toString());
        values.put("created_by", user.getCreatedBy());
        values.put("created_at", user.getCreatedAt().getTime());
        values.put("is_active", user.isActive() ? 1 : 0);
        db.insertWithOnConflict(VaxiTrackDatabaseHelper.TABLE_USER, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public User getUser(String userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_USER, null, "user_id = ?",
                new String[]{userId}, null, null, null);

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User();
            user.setUserId(cursor.getString(cursor.getColumnIndexOrThrow("user_id")));
            user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow("username")));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow("password")));
            user.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow("first_name")));
            user.setLastName(cursor.getString(cursor.getColumnIndexOrThrow("last_name")));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
            user.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow("phone_number")));
            user.setRole(UserRole.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("role"))));
            user.setCreatedBy(cursor.getString(cursor.getColumnIndexOrThrow("created_by")));
            user.setCreatedAt(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))));
            user.setActive(cursor.getInt(cursor.getColumnIndexOrThrow("is_active")) == 1);
        }
        if (cursor != null) cursor.close();
        db.close();
        return user;
    }

    public User getUserByUsername(String username) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_USER, null, "username = ?",
                new String[]{username}, null, null, null);

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User();
            user.setUserId(cursor.getString(cursor.getColumnIndexOrThrow("user_id")));
            user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow("username")));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow("password")));
            user.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow("first_name")));
            user.setLastName(cursor.getString(cursor.getColumnIndexOrThrow("last_name")));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
            user.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow("phone_number")));
            user.setRole(UserRole.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("role"))));
            user.setCreatedBy(cursor.getString(cursor.getColumnIndexOrThrow("created_by")));
            user.setCreatedAt(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))));
            user.setActive(cursor.getInt(cursor.getColumnIndexOrThrow("is_active")) == 1);
        }
        if (cursor != null) cursor.close();
        db.close();
        return user;
    }

    public List<User> getUsersByRole(UserRole role) {
        List<User> users = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_USER, null, "role = ?",
                new String[]{role.toString()}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                User user = new User();
                user.setUserId(cursor.getString(cursor.getColumnIndexOrThrow("user_id")));
                user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow("username")));
                user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow("password")));
                user.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow("first_name")));
                user.setLastName(cursor.getString(cursor.getColumnIndexOrThrow("last_name")));
                user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
                user.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow("phone_number")));
                user.setRole(UserRole.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("role"))));
                user.setCreatedBy(cursor.getString(cursor.getColumnIndexOrThrow("created_by")));
                user.setCreatedAt(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))));
                user.setActive(cursor.getInt(cursor.getColumnIndexOrThrow("is_active")) == 1);
                users.add(user);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        db.close();
        return users;
    }
    //endregion

    //region Guardian Operations
    public void addGuardian(Guardian guardian) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("guardian_id", guardian.getGuardianId());
        values.put("user_id", guardian.getUserId());
        values.put("first_name", guardian.getFirstName());
        values.put("last_name", guardian.getLastName());
        values.put("phone_number", guardian.getPhoneNumber());
        values.put("email", guardian.getEmail());
        values.put("address", guardian.getAddress());
        values.put("relationship", guardian.getRelationship());
        values.put("created_by", guardian.getCreatedBy());
        values.put("created_at", guardian.getCreatedAt().getTime());
        db.insertWithOnConflict(VaxiTrackDatabaseHelper.TABLE_GUARDIAN, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public Guardian getGuardian(String guardianId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_GUARDIAN, null, "guardian_id = ?",
                new String[]{guardianId}, null, null, null);

        Guardian guardian = null;
        if (cursor != null && cursor.moveToFirst()) {
            guardian = new Guardian();
            guardian.setGuardianId(cursor.getString(cursor.getColumnIndexOrThrow("guardian_id")));
            guardian.setUserId(cursor.getString(cursor.getColumnIndexOrThrow("user_id")));
            guardian.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow("first_name")));
            guardian.setLastName(cursor.getString(cursor.getColumnIndexOrThrow("last_name")));
            guardian.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow("phone_number")));
            guardian.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
            guardian.setAddress(cursor.getString(cursor.getColumnIndexOrThrow("address")));
            guardian.setRelationship(cursor.getString(cursor.getColumnIndexOrThrow("relationship")));
            guardian.setCreatedBy(cursor.getString(cursor.getColumnIndexOrThrow("created_by")));
            guardian.setCreatedAt(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))));
        }
        if (cursor != null) cursor.close();
        db.close();
        return guardian;
    }

    public Guardian getGuardianByUserId(String userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_GUARDIAN, null, "user_id = ?",
                new String[]{userId}, null, null, null);

        Guardian guardian = null;
        if (cursor != null && cursor.moveToFirst()) {
            guardian = new Guardian();
            guardian.setGuardianId(cursor.getString(cursor.getColumnIndexOrThrow("guardian_id")));
            guardian.setUserId(cursor.getString(cursor.getColumnIndexOrThrow("user_id")));
            guardian.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow("first_name")));
            guardian.setLastName(cursor.getString(cursor.getColumnIndexOrThrow("last_name")));
            guardian.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow("phone_number")));
            guardian.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
            guardian.setAddress(cursor.getString(cursor.getColumnIndexOrThrow("address")));
            guardian.setRelationship(cursor.getString(cursor.getColumnIndexOrThrow("relationship")));
            guardian.setCreatedBy(cursor.getString(cursor.getColumnIndexOrThrow("created_by")));
            guardian.setCreatedAt(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))));
        }
        if (cursor != null) cursor.close();
        db.close();
        return guardian;
    }

    public List<Guardian> getGuardiansByCreatedBy(String chwUserId) {
        List<Guardian> guardians = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_GUARDIAN, null, "created_by = ?",
                new String[]{chwUserId}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Guardian guardian = new Guardian();
                guardian.setGuardianId(cursor.getString(cursor.getColumnIndexOrThrow("guardian_id")));
                guardian.setUserId(cursor.getString(cursor.getColumnIndexOrThrow("user_id")));
                guardian.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow("first_name")));
                guardian.setLastName(cursor.getString(cursor.getColumnIndexOrThrow("last_name")));
                guardian.setPhoneNumber(cursor.getString(cursor.getColumnIndexOrThrow("phone_number")));
                guardian.setEmail(cursor.getString(cursor.getColumnIndexOrThrow("email")));
                guardian.setAddress(cursor.getString(cursor.getColumnIndexOrThrow("address")));
                guardian.setRelationship(cursor.getString(cursor.getColumnIndexOrThrow("relationship")));
                guardian.setCreatedBy(cursor.getString(cursor.getColumnIndexOrThrow("created_by")));
                guardian.setCreatedAt(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))));
                guardians.add(guardian);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        db.close();
        return guardians;
    }
    //endregion

    //region Patient Operations (updated with created_by)
    public void addPatient(Patient patient) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("patient_id", patient.getPatientId());
        values.put("first_name", patient.getFirstName());
        values.put("last_name", patient.getLastName());
        values.put("date_of_birth", patient.getDateOfBirth().getTime());
        values.put("guardian_id", patient.getGuardianId());
        values.put("created_by", patient.getCreatedBy());
        values.put("created_at", patient.getCreatedAt().getTime());
        db.insertWithOnConflict(VaxiTrackDatabaseHelper.TABLE_PATIENT, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public Patient getPatient(String patientId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_PATIENT, null, "patient_id = ?",
                new String[]{patientId}, null, null, null);

        Patient patient = null;
        if (cursor != null && cursor.moveToFirst()) {
            patient = new Patient();
            patient.setPatientId(cursor.getString(cursor.getColumnIndexOrThrow("patient_id")));
            patient.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow("first_name")));
            patient.setLastName(cursor.getString(cursor.getColumnIndexOrThrow("last_name")));
            patient.setDateOfBirth(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("date_of_birth"))));
            patient.setGuardianId(cursor.getString(cursor.getColumnIndexOrThrow("guardian_id")));
            patient.setCreatedBy(cursor.getString(cursor.getColumnIndexOrThrow("created_by")));
            patient.setCreatedAt(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))));
        }
        if (cursor != null) cursor.close();
        db.close();
        return patient;
    }

    public List<Patient> getAllPatients() {
        List<Patient> patients = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_PATIENT, null, null, null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Patient patient = new Patient();
                patient.setPatientId(cursor.getString(cursor.getColumnIndexOrThrow("patient_id")));
                patient.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow("first_name")));
                patient.setLastName(cursor.getString(cursor.getColumnIndexOrThrow("last_name")));
                patient.setDateOfBirth(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("date_of_birth"))));
                patient.setGuardianId(cursor.getString(cursor.getColumnIndexOrThrow("guardian_id")));
                patient.setCreatedBy(cursor.getString(cursor.getColumnIndexOrThrow("created_by")));
                patient.setCreatedAt(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))));
                patients.add(patient);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        db.close();
        return patients;
    }

    public List<Patient> getPatientsByGuardianId(String guardianId) {
        List<Patient> patients = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_PATIENT, null, "guardian_id = ?",
                new String[]{guardianId}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Patient patient = new Patient();
                patient.setPatientId(cursor.getString(cursor.getColumnIndexOrThrow("patient_id")));
                patient.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow("first_name")));
                patient.setLastName(cursor.getString(cursor.getColumnIndexOrThrow("last_name")));
                patient.setDateOfBirth(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("date_of_birth"))));
                patient.setGuardianId(cursor.getString(cursor.getColumnIndexOrThrow("guardian_id")));
                patient.setCreatedBy(cursor.getString(cursor.getColumnIndexOrThrow("created_by")));
                patient.setCreatedAt(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))));
                patients.add(patient);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        db.close();
        return patients;
    }

    public List<Patient> getPatientsByCreatedBy(String chwUserId) {
        List<Patient> patients = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_PATIENT, null, "created_by = ?",
                new String[]{chwUserId}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Patient patient = new Patient();
                patient.setPatientId(cursor.getString(cursor.getColumnIndexOrThrow("patient_id")));
                patient.setFirstName(cursor.getString(cursor.getColumnIndexOrThrow("first_name")));
                patient.setLastName(cursor.getString(cursor.getColumnIndexOrThrow("last_name")));
                patient.setDateOfBirth(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("date_of_birth"))));
                patient.setGuardianId(cursor.getString(cursor.getColumnIndexOrThrow("guardian_id")));
                patient.setCreatedBy(cursor.getString(cursor.getColumnIndexOrThrow("created_by")));
                patient.setCreatedAt(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("created_at"))));
                patients.add(patient);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        db.close();
        return patients;
    }
    //endregion

    //region VaccineDefinition Operations
    public void addVaccineDefinition(VaccineDefinition definition) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("vaccine_def_id", definition.getVaccineDefId());
        values.put("vaccine_name", definition.getVaccineName());
        values.put("vaccine_code", definition.getVaccineCode());
        values.put("description", definition.getDescription());
        values.put("manufacturer", definition.getManufacturer());
        values.put("is_active", definition.isActive() ? 1 : 0);
        db.insertWithOnConflict(VaxiTrackDatabaseHelper.TABLE_VACCINE_DEFINITION, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public VaccineDefinition getVaccineDefinition(String vaccineDefId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_VACCINE_DEFINITION, null, "vaccine_def_id = ?",
                new String[]{vaccineDefId}, null, null, null);

        VaccineDefinition definition = null;
        if (cursor != null && cursor.moveToFirst()) {
            definition = new VaccineDefinition();
            definition.setVaccineDefId(cursor.getString(cursor.getColumnIndexOrThrow("vaccine_def_id")));
            definition.setVaccineName(cursor.getString(cursor.getColumnIndexOrThrow("vaccine_name")));
            definition.setVaccineCode(cursor.getString(cursor.getColumnIndexOrThrow("vaccine_code")));
            definition.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
            definition.setManufacturer(cursor.getString(cursor.getColumnIndexOrThrow("manufacturer")));
            definition.setActive(cursor.getInt(cursor.getColumnIndexOrThrow("is_active")) == 1);
        }
        if (cursor != null) cursor.close();
        db.close();
        return definition;
    }

    public List<VaccineDefinition> getAllVaccineDefinitions() {
        List<VaccineDefinition> definitions = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_VACCINE_DEFINITION, null, null, null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                VaccineDefinition definition = new VaccineDefinition();
                definition.setVaccineDefId(cursor.getString(cursor.getColumnIndexOrThrow("vaccine_def_id")));
                definition.setVaccineName(cursor.getString(cursor.getColumnIndexOrThrow("vaccine_name")));
                definition.setVaccineCode(cursor.getString(cursor.getColumnIndexOrThrow("vaccine_code")));
                definition.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                definition.setManufacturer(cursor.getString(cursor.getColumnIndexOrThrow("manufacturer")));
                definition.setActive(cursor.getInt(cursor.getColumnIndexOrThrow("is_active")) == 1);
                definitions.add(definition);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        db.close();
        return definitions;
    }
    //endregion

    //region VaccineDose Operations
    public void addVaccineDose(VaccineDose dose) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("dose_id", dose.getDoseId());
        values.put("vaccine_def_id", dose.getVaccineDefId());
        values.put("dose_number", dose.getDoseNumber());
        values.put("age_in_months", dose.getAgeInMonths());
        values.put("min_interval_days", dose.getMinIntervalDays());
        values.put("reminder_days_before", gson.toJson(dose.getReminderDaysBefore()));
        values.put("is_required", dose.isRequired() ? 1 : 0);
        db.insertWithOnConflict(VaxiTrackDatabaseHelper.TABLE_VACCINE_DOSE, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public VaccineDose getVaccineDose(String doseId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_VACCINE_DOSE, null, "dose_id = ?",
                new String[]{doseId}, null, null, null);

        VaccineDose dose = null;
        if (cursor != null && cursor.moveToFirst()) {
            dose = new VaccineDose();
            dose.setDoseId(cursor.getString(cursor.getColumnIndexOrThrow("dose_id")));
            dose.setVaccineDefId(cursor.getString(cursor.getColumnIndexOrThrow("vaccine_def_id")));
            dose.setDoseNumber(cursor.getInt(cursor.getColumnIndexOrThrow("dose_number")));
            dose.setAgeInMonths(cursor.getInt(cursor.getColumnIndexOrThrow("age_in_months")));
            dose.setMinIntervalDays(cursor.getInt(cursor.getColumnIndexOrThrow("min_interval_days")));
            String reminderDaysBeforeJson = cursor.getString(cursor.getColumnIndexOrThrow("reminder_days_before"));
            Type type = new TypeToken<List<Integer>>() {}.getType();
            dose.setReminderDaysBefore(gson.fromJson(reminderDaysBeforeJson, type));
            dose.setRequired(cursor.getInt(cursor.getColumnIndexOrThrow("is_required")) == 1);
        }
        if (cursor != null) cursor.close();
        db.close();
        return dose;
    }

    public List<VaccineDose> getAllVaccineDoses() {
        List<VaccineDose> doses = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_VACCINE_DOSE, null, null, null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                VaccineDose dose = new VaccineDose();
                dose.setDoseId(cursor.getString(cursor.getColumnIndexOrThrow("dose_id")));
                dose.setVaccineDefId(cursor.getString(cursor.getColumnIndexOrThrow("vaccine_def_id")));
                dose.setDoseNumber(cursor.getInt(cursor.getColumnIndexOrThrow("dose_number")));
                dose.setAgeInMonths(cursor.getInt(cursor.getColumnIndexOrThrow("age_in_months")));
                dose.setMinIntervalDays(cursor.getInt(cursor.getColumnIndexOrThrow("min_interval_days")));
                String reminderDaysBeforeJson = cursor.getString(cursor.getColumnIndexOrThrow("reminder_days_before"));
                Type type = new TypeToken<List<Integer>>() {}.getType();
                dose.setReminderDaysBefore(gson.fromJson(reminderDaysBeforeJson, type));
                dose.setRequired(cursor.getInt(cursor.getColumnIndexOrThrow("is_required")) == 1);
                doses.add(dose);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        db.close();
        return doses;
    }
    //endregion

    //region CarePlan Operations
    public void addCarePlan(CarePlan carePlan) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("care_plan_id", carePlan.getCarePlanId());
        values.put("patient_id", carePlan.getPatientId());
        values.put("status", carePlan.getStatus());
        values.put("created_date", carePlan.getCreatedDate().getTime());
        values.put("updated_date", carePlan.getUpdatedDate().getTime());
        db.insertWithOnConflict(VaxiTrackDatabaseHelper.TABLE_CARE_PLAN, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public CarePlan getCarePlan(String carePlanId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_CARE_PLAN, null, "care_plan_id = ?",
                new String[]{carePlanId}, null, null, null);

        CarePlan carePlan = null;
        if (cursor != null && cursor.moveToFirst()) {
            carePlan = new CarePlan();
            carePlan.setCarePlanId(cursor.getString(cursor.getColumnIndexOrThrow("care_plan_id")));
            carePlan.setPatientId(cursor.getString(cursor.getColumnIndexOrThrow("patient_id")));
            carePlan.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
            carePlan.setCreatedDate(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("created_date"))));
            carePlan.setUpdatedDate(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("updated_date"))));
            carePlan.setScheduledDoses(getScheduledDosesForCarePlan(carePlanId));
        }
        if (cursor != null) cursor.close();
        db.close();
        return carePlan;
    }

    public CarePlan getCarePlanByPatientId(String patientId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_CARE_PLAN, null, "patient_id = ?",
                new String[]{patientId}, null, null, null);

        CarePlan carePlan = null;
        if (cursor != null && cursor.moveToFirst()) {
            carePlan = new CarePlan();
            carePlan.setCarePlanId(cursor.getString(cursor.getColumnIndexOrThrow("care_plan_id")));
            carePlan.setPatientId(cursor.getString(cursor.getColumnIndexOrThrow("patient_id")));
            carePlan.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
            carePlan.setCreatedDate(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("created_date"))));
            carePlan.setUpdatedDate(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("updated_date"))));
            carePlan.setScheduledDoses(getScheduledDosesForCarePlan(carePlan.getCarePlanId()));
        }
        if (cursor != null) cursor.close();
        db.close();
        return carePlan;
    }
    //endregion

    //region ScheduledDose Operations
    public void addScheduledDose(ScheduledDose dose) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("scheduled_dose_id", dose.getScheduledDoseId());
        values.put("care_plan_id", dose.getCarePlanId());
        values.put("dose_id", dose.getDoseId());
        values.put("patient_id", dose.getPatientId());
        values.put("scheduled_date", dose.getScheduledDate().getTime());
        values.put("status", dose.getStatus().toString());
        values.put("reminders_sent", gson.toJson(dateListToLongList(dose.getRemindersSent())));
        if (dose.getCompletedDate() != null) {
            values.put("completed_date", dose.getCompletedDate().getTime());
        }
        db.insertWithOnConflict(VaxiTrackDatabaseHelper.TABLE_SCHEDULED_DOSE, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public ScheduledDose getScheduledDose(String scheduledDoseId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_SCHEDULED_DOSE, null, "scheduled_dose_id = ?",
                new String[]{scheduledDoseId}, null, null, null);

        ScheduledDose dose = null;
        if (cursor != null && cursor.moveToFirst()) {
            dose = new ScheduledDose();
            dose.setScheduledDoseId(cursor.getString(cursor.getColumnIndexOrThrow("scheduled_dose_id")));
            dose.setCarePlanId(cursor.getString(cursor.getColumnIndexOrThrow("care_plan_id")));
            dose.setDoseId(cursor.getString(cursor.getColumnIndexOrThrow("dose_id")));
            dose.setPatientId(cursor.getString(cursor.getColumnIndexOrThrow("patient_id")));
            dose.setScheduledDate(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("scheduled_date"))));
            dose.setStatus(DoseStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("status"))));
            String remindersSentJson = cursor.getString(cursor.getColumnIndexOrThrow("reminders_sent"));
            Type type = new TypeToken<List<Long>>() {}.getType();
            dose.setRemindersSent(longListToDateList(gson.fromJson(remindersSentJson, type)));
            long completedDateMillis = cursor.getLong(cursor.getColumnIndexOrThrow("completed_date"));
            if (completedDateMillis > 0) {
                dose.setCompletedDate(new Date(completedDateMillis));
            }
        }
        if (cursor != null) cursor.close();
        db.close();
        return dose;
    }

    public List<ScheduledDose> getScheduledDosesForCarePlan(String carePlanId) {
        List<ScheduledDose> doses = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_SCHEDULED_DOSE, null, "care_plan_id = ?",
                new String[]{carePlanId}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                ScheduledDose dose = new ScheduledDose();
                dose.setScheduledDoseId(cursor.getString(cursor.getColumnIndexOrThrow("scheduled_dose_id")));
                dose.setCarePlanId(cursor.getString(cursor.getColumnIndexOrThrow("care_plan_id")));
                dose.setDoseId(cursor.getString(cursor.getColumnIndexOrThrow("dose_id")));
                dose.setPatientId(cursor.getString(cursor.getColumnIndexOrThrow("patient_id")));
                dose.setScheduledDate(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("scheduled_date"))));
                dose.setStatus(DoseStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("status"))));
                String remindersSentJson = cursor.getString(cursor.getColumnIndexOrThrow("reminders_sent"));
                Type type = new TypeToken<List<Long>>() {}.getType();
                dose.setRemindersSent(longListToDateList(gson.fromJson(remindersSentJson, type)));
                long completedDateMillis = cursor.getLong(cursor.getColumnIndexOrThrow("completed_date"));
                if (completedDateMillis > 0) {
                    dose.setCompletedDate(new Date(completedDateMillis));
                }
                doses.add(dose);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        db.close();
        return doses;
    }
    //endregion

    //region Immunization Operations
    public void addImmunization(Immunization immunization) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("immunization_id", immunization.getImmunizationId());
        values.put("patient_id", immunization.getPatientId());
        values.put("scheduled_dose_id", immunization.getScheduledDoseId());
        values.put("vaccine_code", immunization.getVaccineCode());
        values.put("administered_date", immunization.getAdministeredDate().getTime());
        values.put("lot_number", immunization.getLotNumber());
        values.put("administered_by", immunization.getAdministeredBy());
        values.put("status", immunization.getStatus());
        db.insertWithOnConflict(VaxiTrackDatabaseHelper.TABLE_IMMUNIZATION, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public List<Immunization> getImmunizationsByPatientId(String patientId) {
        List<Immunization> immunizations = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_IMMUNIZATION, null, "patient_id = ?",
                new String[]{patientId}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Immunization immunization = new Immunization();
                immunization.setImmunizationId(cursor.getString(cursor.getColumnIndexOrThrow("immunization_id")));
                immunization.setPatientId(cursor.getString(cursor.getColumnIndexOrThrow("patient_id")));
                immunization.setScheduledDoseId(cursor.getString(cursor.getColumnIndexOrThrow("scheduled_dose_id")));
                immunization.setVaccineCode(cursor.getString(cursor.getColumnIndexOrThrow("vaccine_code")));
                immunization.setAdministeredDate(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("administered_date"))));
                immunization.setLotNumber(cursor.getString(cursor.getColumnIndexOrThrow("lot_number")));
                immunization.setAdministeredBy(cursor.getString(cursor.getColumnIndexOrThrow("administered_by")));
                immunization.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
                immunizations.add(immunization);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        db.close();
        return immunizations;
    }
    //endregion

    //region Appointment Operations
    public void addAppointment(Appointment appointment) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("appointment_id", appointment.getAppointmentId());
        values.put("patient_id", appointment.getPatientId());
        values.put("scheduled_dose_id", appointment.getScheduledDoseId());
        values.put("appointment_date", appointment.getAppointmentDate().getTime());
        values.put("status", appointment.getStatus());
        db.insertWithOnConflict(VaxiTrackDatabaseHelper.TABLE_APPOINTMENT, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public List<Appointment> getAppointmentsByPatientId(String patientId) {
        List<Appointment> appointments = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_APPOINTMENT, null, "patient_id = ?",
                new String[]{patientId}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Appointment appointment = new Appointment();
                appointment.setAppointmentId(cursor.getString(cursor.getColumnIndexOrThrow("appointment_id")));
                appointment.setPatientId(cursor.getString(cursor.getColumnIndexOrThrow("patient_id")));
                appointment.setScheduledDoseId(cursor.getString(cursor.getColumnIndexOrThrow("scheduled_dose_id")));
                appointment.setAppointmentDate(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("appointment_date"))));
                appointment.setStatus(cursor.getString(cursor.getColumnIndexOrThrow("status")));
                appointments.add(appointment);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        db.close();
        return appointments;
    }
    //endregion

    //region Notification Operations
    public void addNotification(Notification notification) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("notification_id", notification.getNotificationId());
        values.put("scheduled_dose_id", notification.getScheduledDoseId());
        values.put("recipient_id", notification.getRecipientId());
        values.put("type", notification.getType().toString());
        values.put("message", notification.getMessage());
        values.put("scheduled_date", notification.getScheduledDate().getTime());
        if (notification.getSentDate() != null) {
            values.put("sent_date", notification.getSentDate().getTime());
        }
        values.put("status", notification.getStatus().toString());
        db.insertWithOnConflict(VaxiTrackDatabaseHelper.TABLE_NOTIFICATION, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
    }

    public List<Notification> getNotificationsByScheduledDoseId(String scheduledDoseId) {
        List<Notification> notifications = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(VaxiTrackDatabaseHelper.TABLE_NOTIFICATION, null, "scheduled_dose_id = ?",
                new String[]{scheduledDoseId}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Notification notification = new Notification();
                notification.setNotificationId(cursor.getString(cursor.getColumnIndexOrThrow("notification_id")));
                notification.setScheduledDoseId(cursor.getString(cursor.getColumnIndexOrThrow("scheduled_dose_id")));
                notification.setRecipientId(cursor.getString(cursor.getColumnIndexOrThrow("recipient_id")));
                notification.setType(NotificationType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("type"))));
                notification.setMessage(cursor.getString(cursor.getColumnIndexOrThrow("message")));
                notification.setScheduledDate(new Date(cursor.getLong(cursor.getColumnIndexOrThrow("scheduled_date"))));
                long sentDateMillis = cursor.getLong(cursor.getColumnIndexOrThrow("sent_date"));
                if (sentDateMillis > 0) {
                    notification.setSentDate(new Date(sentDateMillis));
                }
                notification.setStatus(NotificationStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow("status"))));
                notifications.add(notification);
            } while (cursor.moveToNext());
        }
        if (cursor != null) cursor.close();
        db.close();
        return notifications;
    }
    //endregion

    // Utility methods
    private List<Long> dateListToLongList(List<Date> dates) {
        List<Long> longs = new ArrayList<>();
        if (dates != null) {
            for (Date date : dates) {
                longs.add(date.getTime());
            }
        }
        return longs;
    }

    private List<Date> longListToDateList(List<Long> longs) {
        List<Date> dates = new ArrayList<>();
        if (longs != null) {
            for (Long l : longs) {
                dates.add(new Date(l));
            }
        }
        return dates;
    }
}

