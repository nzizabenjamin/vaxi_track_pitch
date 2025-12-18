package com.finalprojectgroupae.immunization.data.database;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.finalprojectgroupae.immunization.data.database.dao.AppointmentDao;
import com.finalprojectgroupae.immunization.data.database.dao.AppointmentDao_Impl;
import com.finalprojectgroupae.immunization.data.database.dao.CarePlanDao;
import com.finalprojectgroupae.immunization.data.database.dao.CarePlanDao_Impl;
import com.finalprojectgroupae.immunization.data.database.dao.ChildDao;
import com.finalprojectgroupae.immunization.data.database.dao.ChildDao_Impl;
import com.finalprojectgroupae.immunization.data.database.dao.ImmunizationDao;
import com.finalprojectgroupae.immunization.data.database.dao.ImmunizationDao_Impl;
import com.finalprojectgroupae.immunization.data.database.dao.ReminderDao;
import com.finalprojectgroupae.immunization.data.database.dao.ReminderDao_Impl;
import com.finalprojectgroupae.immunization.data.database.dao.UserDao;
import com.finalprojectgroupae.immunization.data.database.dao.UserDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile UserDao _userDao;

  private volatile ChildDao _childDao;

  private volatile AppointmentDao _appointmentDao;

  private volatile ReminderDao _reminderDao;

  private volatile ImmunizationDao _immunizationDao;

  private volatile CarePlanDao _carePlanDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(5) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `users` (`username` TEXT NOT NULL, `name` TEXT, `password` TEXT, `role` TEXT, `createdAt` INTEGER NOT NULL, `lastLoginAt` INTEGER NOT NULL, PRIMARY KEY(`username`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `children` (`id` TEXT NOT NULL, `name` TEXT, `caregiver` TEXT, `guardianId` TEXT, `village` TEXT, `dueVaccine` TEXT, `dueDate` TEXT, `status` TEXT, `months` INTEGER NOT NULL, `statusColorRes` INTEGER NOT NULL, `birthDate` TEXT, `locationCode` TEXT, `fhirPatientId` TEXT, `photoPath` TEXT, `isImmunized` INTEGER NOT NULL, `lastImmunizationDate` TEXT, `nextImmunizationDate` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `synced` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `appointments` (`id` TEXT NOT NULL, `childId` TEXT, `title` TEXT, `location` TEXT, `dateTime` INTEGER NOT NULL, `mode` TEXT, `modeColorRes` INTEGER NOT NULL, `fhirAppointmentId` TEXT, `status` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `synced` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`childId`) REFERENCES `children`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_appointments_childId` ON `appointments` (`childId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `reminders` (`id` TEXT NOT NULL, `childId` TEXT, `channel` TEXT, `recipient` TEXT, `recipientId` TEXT, `message` TEXT, `status` TEXT, `channelColorRes` INTEGER NOT NULL, `scheduledAt` INTEGER NOT NULL, `sentAt` INTEGER NOT NULL, `fhirCommunicationId` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `synced` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`childId`) REFERENCES `children`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_reminders_childId` ON `reminders` (`childId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `immunizations` (`id` TEXT NOT NULL, `childId` TEXT, `vaccineCode` TEXT, `vaccineName` TEXT, `doseNumber` INTEGER NOT NULL, `administeredOn` INTEGER NOT NULL, `dateAdministered` TEXT, `status` TEXT, `lotNumber` TEXT, `adverseEvent` INTEGER NOT NULL, `adverseEventDescription` TEXT, `fhirImmunizationId` TEXT, `fhirImmunizationCode` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `synced` INTEGER NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`childId`) REFERENCES `children`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_immunizations_childId` ON `immunizations` (`childId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `care_plans` (`carePlanId` TEXT NOT NULL, `patientId` TEXT, `status` TEXT, `planDefinitionId` TEXT, `nextDueVaccine` TEXT, `nextDueDate` INTEGER NOT NULL, `notes` TEXT, `fhirCarePlanId` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `synced` INTEGER NOT NULL, PRIMARY KEY(`carePlanId`), FOREIGN KEY(`patientId`) REFERENCES `children`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_care_plans_patientId` ON `care_plans` (`patientId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'd21be74cf3639ecede4ca5c5a4405150')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `users`");
        db.execSQL("DROP TABLE IF EXISTS `children`");
        db.execSQL("DROP TABLE IF EXISTS `appointments`");
        db.execSQL("DROP TABLE IF EXISTS `reminders`");
        db.execSQL("DROP TABLE IF EXISTS `immunizations`");
        db.execSQL("DROP TABLE IF EXISTS `care_plans`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsUsers = new HashMap<String, TableInfo.Column>(6);
        _columnsUsers.put("username", new TableInfo.Column("username", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("name", new TableInfo.Column("name", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("password", new TableInfo.Column("password", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("role", new TableInfo.Column("role", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUsers.put("lastLoginAt", new TableInfo.Column("lastLoginAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysUsers = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesUsers = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoUsers = new TableInfo("users", _columnsUsers, _foreignKeysUsers, _indicesUsers);
        final TableInfo _existingUsers = TableInfo.read(db, "users");
        if (!_infoUsers.equals(_existingUsers)) {
          return new RoomOpenHelper.ValidationResult(false, "users(com.finalprojectgroupae.immunization.data.database.entity.UserEntity).\n"
                  + " Expected:\n" + _infoUsers + "\n"
                  + " Found:\n" + _existingUsers);
        }
        final HashMap<String, TableInfo.Column> _columnsChildren = new HashMap<String, TableInfo.Column>(20);
        _columnsChildren.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("name", new TableInfo.Column("name", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("caregiver", new TableInfo.Column("caregiver", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("guardianId", new TableInfo.Column("guardianId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("village", new TableInfo.Column("village", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("dueVaccine", new TableInfo.Column("dueVaccine", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("dueDate", new TableInfo.Column("dueDate", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("status", new TableInfo.Column("status", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("months", new TableInfo.Column("months", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("statusColorRes", new TableInfo.Column("statusColorRes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("birthDate", new TableInfo.Column("birthDate", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("locationCode", new TableInfo.Column("locationCode", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("fhirPatientId", new TableInfo.Column("fhirPatientId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("photoPath", new TableInfo.Column("photoPath", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("isImmunized", new TableInfo.Column("isImmunized", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("lastImmunizationDate", new TableInfo.Column("lastImmunizationDate", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("nextImmunizationDate", new TableInfo.Column("nextImmunizationDate", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChildren.put("synced", new TableInfo.Column("synced", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysChildren = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesChildren = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoChildren = new TableInfo("children", _columnsChildren, _foreignKeysChildren, _indicesChildren);
        final TableInfo _existingChildren = TableInfo.read(db, "children");
        if (!_infoChildren.equals(_existingChildren)) {
          return new RoomOpenHelper.ValidationResult(false, "children(com.finalprojectgroupae.immunization.data.database.entity.ChildEntity).\n"
                  + " Expected:\n" + _infoChildren + "\n"
                  + " Found:\n" + _existingChildren);
        }
        final HashMap<String, TableInfo.Column> _columnsAppointments = new HashMap<String, TableInfo.Column>(12);
        _columnsAppointments.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppointments.put("childId", new TableInfo.Column("childId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppointments.put("title", new TableInfo.Column("title", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppointments.put("location", new TableInfo.Column("location", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppointments.put("dateTime", new TableInfo.Column("dateTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppointments.put("mode", new TableInfo.Column("mode", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppointments.put("modeColorRes", new TableInfo.Column("modeColorRes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppointments.put("fhirAppointmentId", new TableInfo.Column("fhirAppointmentId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppointments.put("status", new TableInfo.Column("status", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppointments.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppointments.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppointments.put("synced", new TableInfo.Column("synced", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAppointments = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysAppointments.add(new TableInfo.ForeignKey("children", "CASCADE", "NO ACTION", Arrays.asList("childId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesAppointments = new HashSet<TableInfo.Index>(1);
        _indicesAppointments.add(new TableInfo.Index("index_appointments_childId", false, Arrays.asList("childId"), Arrays.asList("ASC")));
        final TableInfo _infoAppointments = new TableInfo("appointments", _columnsAppointments, _foreignKeysAppointments, _indicesAppointments);
        final TableInfo _existingAppointments = TableInfo.read(db, "appointments");
        if (!_infoAppointments.equals(_existingAppointments)) {
          return new RoomOpenHelper.ValidationResult(false, "appointments(com.finalprojectgroupae.immunization.data.database.entity.AppointmentEntity).\n"
                  + " Expected:\n" + _infoAppointments + "\n"
                  + " Found:\n" + _existingAppointments);
        }
        final HashMap<String, TableInfo.Column> _columnsReminders = new HashMap<String, TableInfo.Column>(14);
        _columnsReminders.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("childId", new TableInfo.Column("childId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("channel", new TableInfo.Column("channel", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("recipient", new TableInfo.Column("recipient", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("recipientId", new TableInfo.Column("recipientId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("message", new TableInfo.Column("message", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("status", new TableInfo.Column("status", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("channelColorRes", new TableInfo.Column("channelColorRes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("scheduledAt", new TableInfo.Column("scheduledAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("sentAt", new TableInfo.Column("sentAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("fhirCommunicationId", new TableInfo.Column("fhirCommunicationId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsReminders.put("synced", new TableInfo.Column("synced", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysReminders = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysReminders.add(new TableInfo.ForeignKey("children", "CASCADE", "NO ACTION", Arrays.asList("childId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesReminders = new HashSet<TableInfo.Index>(1);
        _indicesReminders.add(new TableInfo.Index("index_reminders_childId", false, Arrays.asList("childId"), Arrays.asList("ASC")));
        final TableInfo _infoReminders = new TableInfo("reminders", _columnsReminders, _foreignKeysReminders, _indicesReminders);
        final TableInfo _existingReminders = TableInfo.read(db, "reminders");
        if (!_infoReminders.equals(_existingReminders)) {
          return new RoomOpenHelper.ValidationResult(false, "reminders(com.finalprojectgroupae.immunization.data.database.entity.ReminderEntity).\n"
                  + " Expected:\n" + _infoReminders + "\n"
                  + " Found:\n" + _existingReminders);
        }
        final HashMap<String, TableInfo.Column> _columnsImmunizations = new HashMap<String, TableInfo.Column>(16);
        _columnsImmunizations.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsImmunizations.put("childId", new TableInfo.Column("childId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsImmunizations.put("vaccineCode", new TableInfo.Column("vaccineCode", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsImmunizations.put("vaccineName", new TableInfo.Column("vaccineName", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsImmunizations.put("doseNumber", new TableInfo.Column("doseNumber", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsImmunizations.put("administeredOn", new TableInfo.Column("administeredOn", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsImmunizations.put("dateAdministered", new TableInfo.Column("dateAdministered", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsImmunizations.put("status", new TableInfo.Column("status", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsImmunizations.put("lotNumber", new TableInfo.Column("lotNumber", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsImmunizations.put("adverseEvent", new TableInfo.Column("adverseEvent", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsImmunizations.put("adverseEventDescription", new TableInfo.Column("adverseEventDescription", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsImmunizations.put("fhirImmunizationId", new TableInfo.Column("fhirImmunizationId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsImmunizations.put("fhirImmunizationCode", new TableInfo.Column("fhirImmunizationCode", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsImmunizations.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsImmunizations.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsImmunizations.put("synced", new TableInfo.Column("synced", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysImmunizations = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysImmunizations.add(new TableInfo.ForeignKey("children", "CASCADE", "NO ACTION", Arrays.asList("childId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesImmunizations = new HashSet<TableInfo.Index>(1);
        _indicesImmunizations.add(new TableInfo.Index("index_immunizations_childId", false, Arrays.asList("childId"), Arrays.asList("ASC")));
        final TableInfo _infoImmunizations = new TableInfo("immunizations", _columnsImmunizations, _foreignKeysImmunizations, _indicesImmunizations);
        final TableInfo _existingImmunizations = TableInfo.read(db, "immunizations");
        if (!_infoImmunizations.equals(_existingImmunizations)) {
          return new RoomOpenHelper.ValidationResult(false, "immunizations(com.finalprojectgroupae.immunization.data.database.entity.ImmunizationEntity).\n"
                  + " Expected:\n" + _infoImmunizations + "\n"
                  + " Found:\n" + _existingImmunizations);
        }
        final HashMap<String, TableInfo.Column> _columnsCarePlans = new HashMap<String, TableInfo.Column>(11);
        _columnsCarePlans.put("carePlanId", new TableInfo.Column("carePlanId", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCarePlans.put("patientId", new TableInfo.Column("patientId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCarePlans.put("status", new TableInfo.Column("status", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCarePlans.put("planDefinitionId", new TableInfo.Column("planDefinitionId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCarePlans.put("nextDueVaccine", new TableInfo.Column("nextDueVaccine", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCarePlans.put("nextDueDate", new TableInfo.Column("nextDueDate", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCarePlans.put("notes", new TableInfo.Column("notes", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCarePlans.put("fhirCarePlanId", new TableInfo.Column("fhirCarePlanId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCarePlans.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCarePlans.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCarePlans.put("synced", new TableInfo.Column("synced", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCarePlans = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysCarePlans.add(new TableInfo.ForeignKey("children", "CASCADE", "NO ACTION", Arrays.asList("patientId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesCarePlans = new HashSet<TableInfo.Index>(1);
        _indicesCarePlans.add(new TableInfo.Index("index_care_plans_patientId", false, Arrays.asList("patientId"), Arrays.asList("ASC")));
        final TableInfo _infoCarePlans = new TableInfo("care_plans", _columnsCarePlans, _foreignKeysCarePlans, _indicesCarePlans);
        final TableInfo _existingCarePlans = TableInfo.read(db, "care_plans");
        if (!_infoCarePlans.equals(_existingCarePlans)) {
          return new RoomOpenHelper.ValidationResult(false, "care_plans(com.finalprojectgroupae.immunization.data.database.entity.CarePlanEntity).\n"
                  + " Expected:\n" + _infoCarePlans + "\n"
                  + " Found:\n" + _existingCarePlans);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "d21be74cf3639ecede4ca5c5a4405150", "1b8a87c36fbc208fd444e133355f245f");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "users","children","appointments","reminders","immunizations","care_plans");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `users`");
      _db.execSQL("DELETE FROM `children`");
      _db.execSQL("DELETE FROM `appointments`");
      _db.execSQL("DELETE FROM `reminders`");
      _db.execSQL("DELETE FROM `immunizations`");
      _db.execSQL("DELETE FROM `care_plans`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(UserDao.class, UserDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ChildDao.class, ChildDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(AppointmentDao.class, AppointmentDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ReminderDao.class, ReminderDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ImmunizationDao.class, ImmunizationDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CarePlanDao.class, CarePlanDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public UserDao userDao() {
    if (_userDao != null) {
      return _userDao;
    } else {
      synchronized(this) {
        if(_userDao == null) {
          _userDao = new UserDao_Impl(this);
        }
        return _userDao;
      }
    }
  }

  @Override
  public ChildDao childDao() {
    if (_childDao != null) {
      return _childDao;
    } else {
      synchronized(this) {
        if(_childDao == null) {
          _childDao = new ChildDao_Impl(this);
        }
        return _childDao;
      }
    }
  }

  @Override
  public AppointmentDao appointmentDao() {
    if (_appointmentDao != null) {
      return _appointmentDao;
    } else {
      synchronized(this) {
        if(_appointmentDao == null) {
          _appointmentDao = new AppointmentDao_Impl(this);
        }
        return _appointmentDao;
      }
    }
  }

  @Override
  public ReminderDao reminderDao() {
    if (_reminderDao != null) {
      return _reminderDao;
    } else {
      synchronized(this) {
        if(_reminderDao == null) {
          _reminderDao = new ReminderDao_Impl(this);
        }
        return _reminderDao;
      }
    }
  }

  @Override
  public ImmunizationDao immunizationDao() {
    if (_immunizationDao != null) {
      return _immunizationDao;
    } else {
      synchronized(this) {
        if(_immunizationDao == null) {
          _immunizationDao = new ImmunizationDao_Impl(this);
        }
        return _immunizationDao;
      }
    }
  }

  @Override
  public CarePlanDao carePlanDao() {
    if (_carePlanDao != null) {
      return _carePlanDao;
    } else {
      synchronized(this) {
        if(_carePlanDao == null) {
          _carePlanDao = new CarePlanDao_Impl(this);
        }
        return _carePlanDao;
      }
    }
  }
}
