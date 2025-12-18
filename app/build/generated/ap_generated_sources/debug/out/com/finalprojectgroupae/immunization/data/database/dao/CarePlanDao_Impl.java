package com.finalprojectgroupae.immunization.data.database.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.finalprojectgroupae.immunization.data.database.entity.CarePlanEntity;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CarePlanDao_Impl implements CarePlanDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CarePlanEntity> __insertionAdapterOfCarePlanEntity;

  private final EntityDeletionOrUpdateAdapter<CarePlanEntity> __deletionAdapterOfCarePlanEntity;

  private final EntityDeletionOrUpdateAdapter<CarePlanEntity> __updateAdapterOfCarePlanEntity;

  private final SharedSQLiteStatement __preparedStmtOfMarkCarePlanAsSynced;

  public CarePlanDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCarePlanEntity = new EntityInsertionAdapter<CarePlanEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `care_plans` (`carePlanId`,`patientId`,`status`,`planDefinitionId`,`nextDueVaccine`,`nextDueDate`,`notes`,`fhirCarePlanId`,`createdAt`,`updatedAt`,`synced`) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final CarePlanEntity entity) {
        if (entity.carePlanId == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.carePlanId);
        }
        if (entity.patientId == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.patientId);
        }
        if (entity.status == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.status);
        }
        if (entity.planDefinitionId == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.planDefinitionId);
        }
        if (entity.nextDueVaccine == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.nextDueVaccine);
        }
        statement.bindLong(6, entity.nextDueDate);
        if (entity.notes == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.notes);
        }
        if (entity.fhirCarePlanId == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.fhirCarePlanId);
        }
        statement.bindLong(9, entity.createdAt);
        statement.bindLong(10, entity.updatedAt);
        final int _tmp = entity.synced ? 1 : 0;
        statement.bindLong(11, _tmp);
      }
    };
    this.__deletionAdapterOfCarePlanEntity = new EntityDeletionOrUpdateAdapter<CarePlanEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `care_plans` WHERE `carePlanId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final CarePlanEntity entity) {
        if (entity.carePlanId == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.carePlanId);
        }
      }
    };
    this.__updateAdapterOfCarePlanEntity = new EntityDeletionOrUpdateAdapter<CarePlanEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `care_plans` SET `carePlanId` = ?,`patientId` = ?,`status` = ?,`planDefinitionId` = ?,`nextDueVaccine` = ?,`nextDueDate` = ?,`notes` = ?,`fhirCarePlanId` = ?,`createdAt` = ?,`updatedAt` = ?,`synced` = ? WHERE `carePlanId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final CarePlanEntity entity) {
        if (entity.carePlanId == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.carePlanId);
        }
        if (entity.patientId == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.patientId);
        }
        if (entity.status == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.status);
        }
        if (entity.planDefinitionId == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.planDefinitionId);
        }
        if (entity.nextDueVaccine == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.nextDueVaccine);
        }
        statement.bindLong(6, entity.nextDueDate);
        if (entity.notes == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.notes);
        }
        if (entity.fhirCarePlanId == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.fhirCarePlanId);
        }
        statement.bindLong(9, entity.createdAt);
        statement.bindLong(10, entity.updatedAt);
        final int _tmp = entity.synced ? 1 : 0;
        statement.bindLong(11, _tmp);
        if (entity.carePlanId == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.carePlanId);
        }
      }
    };
    this.__preparedStmtOfMarkCarePlanAsSynced = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE care_plans SET synced = 1, fhirCarePlanId = ? WHERE carePlanId = ?";
        return _query;
      }
    };
  }

  @Override
  public void insertCarePlan(final CarePlanEntity carePlan) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfCarePlanEntity.insert(carePlan);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void insertCarePlans(final List<CarePlanEntity> carePlans) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfCarePlanEntity.insert(carePlans);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteCarePlan(final CarePlanEntity carePlan) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfCarePlanEntity.handle(carePlan);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateCarePlan(final CarePlanEntity carePlan) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfCarePlanEntity.handle(carePlan);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void markCarePlanAsSynced(final String carePlanId, final String fhirId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfMarkCarePlanAsSynced.acquire();
    int _argIndex = 1;
    if (fhirId == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, fhirId);
    }
    _argIndex = 2;
    if (carePlanId == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, carePlanId);
    }
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfMarkCarePlanAsSynced.release(_stmt);
    }
  }

  @Override
  public List<CarePlanEntity> getAllCarePlans() {
    final String _sql = "SELECT * FROM care_plans";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfCarePlanId = CursorUtil.getColumnIndexOrThrow(_cursor, "carePlanId");
      final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfPlanDefinitionId = CursorUtil.getColumnIndexOrThrow(_cursor, "planDefinitionId");
      final int _cursorIndexOfNextDueVaccine = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueVaccine");
      final int _cursorIndexOfNextDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueDate");
      final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
      final int _cursorIndexOfFhirCarePlanId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirCarePlanId");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<CarePlanEntity> _result = new ArrayList<CarePlanEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final CarePlanEntity _item;
        _item = new CarePlanEntity();
        if (_cursor.isNull(_cursorIndexOfCarePlanId)) {
          _item.carePlanId = null;
        } else {
          _item.carePlanId = _cursor.getString(_cursorIndexOfCarePlanId);
        }
        if (_cursor.isNull(_cursorIndexOfPatientId)) {
          _item.patientId = null;
        } else {
          _item.patientId = _cursor.getString(_cursorIndexOfPatientId);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        if (_cursor.isNull(_cursorIndexOfPlanDefinitionId)) {
          _item.planDefinitionId = null;
        } else {
          _item.planDefinitionId = _cursor.getString(_cursorIndexOfPlanDefinitionId);
        }
        if (_cursor.isNull(_cursorIndexOfNextDueVaccine)) {
          _item.nextDueVaccine = null;
        } else {
          _item.nextDueVaccine = _cursor.getString(_cursorIndexOfNextDueVaccine);
        }
        _item.nextDueDate = _cursor.getLong(_cursorIndexOfNextDueDate);
        if (_cursor.isNull(_cursorIndexOfNotes)) {
          _item.notes = null;
        } else {
          _item.notes = _cursor.getString(_cursorIndexOfNotes);
        }
        if (_cursor.isNull(_cursorIndexOfFhirCarePlanId)) {
          _item.fhirCarePlanId = null;
        } else {
          _item.fhirCarePlanId = _cursor.getString(_cursorIndexOfFhirCarePlanId);
        }
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfSynced);
        _item.synced = _tmp != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public CarePlanEntity getCarePlanById(final String carePlanId) {
    final String _sql = "SELECT * FROM care_plans WHERE carePlanId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (carePlanId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, carePlanId);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfCarePlanId = CursorUtil.getColumnIndexOrThrow(_cursor, "carePlanId");
      final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfPlanDefinitionId = CursorUtil.getColumnIndexOrThrow(_cursor, "planDefinitionId");
      final int _cursorIndexOfNextDueVaccine = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueVaccine");
      final int _cursorIndexOfNextDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueDate");
      final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
      final int _cursorIndexOfFhirCarePlanId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirCarePlanId");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final CarePlanEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new CarePlanEntity();
        if (_cursor.isNull(_cursorIndexOfCarePlanId)) {
          _result.carePlanId = null;
        } else {
          _result.carePlanId = _cursor.getString(_cursorIndexOfCarePlanId);
        }
        if (_cursor.isNull(_cursorIndexOfPatientId)) {
          _result.patientId = null;
        } else {
          _result.patientId = _cursor.getString(_cursorIndexOfPatientId);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
        }
        if (_cursor.isNull(_cursorIndexOfPlanDefinitionId)) {
          _result.planDefinitionId = null;
        } else {
          _result.planDefinitionId = _cursor.getString(_cursorIndexOfPlanDefinitionId);
        }
        if (_cursor.isNull(_cursorIndexOfNextDueVaccine)) {
          _result.nextDueVaccine = null;
        } else {
          _result.nextDueVaccine = _cursor.getString(_cursorIndexOfNextDueVaccine);
        }
        _result.nextDueDate = _cursor.getLong(_cursorIndexOfNextDueDate);
        if (_cursor.isNull(_cursorIndexOfNotes)) {
          _result.notes = null;
        } else {
          _result.notes = _cursor.getString(_cursorIndexOfNotes);
        }
        if (_cursor.isNull(_cursorIndexOfFhirCarePlanId)) {
          _result.fhirCarePlanId = null;
        } else {
          _result.fhirCarePlanId = _cursor.getString(_cursorIndexOfFhirCarePlanId);
        }
        _result.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfSynced);
        _result.synced = _tmp != 0;
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public CarePlanEntity getCarePlanByPatientId(final String patientId) {
    final String _sql = "SELECT * FROM care_plans WHERE patientId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (patientId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, patientId);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfCarePlanId = CursorUtil.getColumnIndexOrThrow(_cursor, "carePlanId");
      final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfPlanDefinitionId = CursorUtil.getColumnIndexOrThrow(_cursor, "planDefinitionId");
      final int _cursorIndexOfNextDueVaccine = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueVaccine");
      final int _cursorIndexOfNextDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueDate");
      final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
      final int _cursorIndexOfFhirCarePlanId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirCarePlanId");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final CarePlanEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new CarePlanEntity();
        if (_cursor.isNull(_cursorIndexOfCarePlanId)) {
          _result.carePlanId = null;
        } else {
          _result.carePlanId = _cursor.getString(_cursorIndexOfCarePlanId);
        }
        if (_cursor.isNull(_cursorIndexOfPatientId)) {
          _result.patientId = null;
        } else {
          _result.patientId = _cursor.getString(_cursorIndexOfPatientId);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
        }
        if (_cursor.isNull(_cursorIndexOfPlanDefinitionId)) {
          _result.planDefinitionId = null;
        } else {
          _result.planDefinitionId = _cursor.getString(_cursorIndexOfPlanDefinitionId);
        }
        if (_cursor.isNull(_cursorIndexOfNextDueVaccine)) {
          _result.nextDueVaccine = null;
        } else {
          _result.nextDueVaccine = _cursor.getString(_cursorIndexOfNextDueVaccine);
        }
        _result.nextDueDate = _cursor.getLong(_cursorIndexOfNextDueDate);
        if (_cursor.isNull(_cursorIndexOfNotes)) {
          _result.notes = null;
        } else {
          _result.notes = _cursor.getString(_cursorIndexOfNotes);
        }
        if (_cursor.isNull(_cursorIndexOfFhirCarePlanId)) {
          _result.fhirCarePlanId = null;
        } else {
          _result.fhirCarePlanId = _cursor.getString(_cursorIndexOfFhirCarePlanId);
        }
        _result.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfSynced);
        _result.synced = _tmp != 0;
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<CarePlanEntity> getCarePlansByStatus(final String status) {
    final String _sql = "SELECT * FROM care_plans WHERE status = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (status == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, status);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfCarePlanId = CursorUtil.getColumnIndexOrThrow(_cursor, "carePlanId");
      final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfPlanDefinitionId = CursorUtil.getColumnIndexOrThrow(_cursor, "planDefinitionId");
      final int _cursorIndexOfNextDueVaccine = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueVaccine");
      final int _cursorIndexOfNextDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueDate");
      final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
      final int _cursorIndexOfFhirCarePlanId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirCarePlanId");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<CarePlanEntity> _result = new ArrayList<CarePlanEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final CarePlanEntity _item;
        _item = new CarePlanEntity();
        if (_cursor.isNull(_cursorIndexOfCarePlanId)) {
          _item.carePlanId = null;
        } else {
          _item.carePlanId = _cursor.getString(_cursorIndexOfCarePlanId);
        }
        if (_cursor.isNull(_cursorIndexOfPatientId)) {
          _item.patientId = null;
        } else {
          _item.patientId = _cursor.getString(_cursorIndexOfPatientId);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        if (_cursor.isNull(_cursorIndexOfPlanDefinitionId)) {
          _item.planDefinitionId = null;
        } else {
          _item.planDefinitionId = _cursor.getString(_cursorIndexOfPlanDefinitionId);
        }
        if (_cursor.isNull(_cursorIndexOfNextDueVaccine)) {
          _item.nextDueVaccine = null;
        } else {
          _item.nextDueVaccine = _cursor.getString(_cursorIndexOfNextDueVaccine);
        }
        _item.nextDueDate = _cursor.getLong(_cursorIndexOfNextDueDate);
        if (_cursor.isNull(_cursorIndexOfNotes)) {
          _item.notes = null;
        } else {
          _item.notes = _cursor.getString(_cursorIndexOfNotes);
        }
        if (_cursor.isNull(_cursorIndexOfFhirCarePlanId)) {
          _item.fhirCarePlanId = null;
        } else {
          _item.fhirCarePlanId = _cursor.getString(_cursorIndexOfFhirCarePlanId);
        }
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfSynced);
        _item.synced = _tmp != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<CarePlanEntity> getUnsyncedCarePlans() {
    final String _sql = "SELECT * FROM care_plans WHERE synced = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfCarePlanId = CursorUtil.getColumnIndexOrThrow(_cursor, "carePlanId");
      final int _cursorIndexOfPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "patientId");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfPlanDefinitionId = CursorUtil.getColumnIndexOrThrow(_cursor, "planDefinitionId");
      final int _cursorIndexOfNextDueVaccine = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueVaccine");
      final int _cursorIndexOfNextDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextDueDate");
      final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
      final int _cursorIndexOfFhirCarePlanId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirCarePlanId");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<CarePlanEntity> _result = new ArrayList<CarePlanEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final CarePlanEntity _item;
        _item = new CarePlanEntity();
        if (_cursor.isNull(_cursorIndexOfCarePlanId)) {
          _item.carePlanId = null;
        } else {
          _item.carePlanId = _cursor.getString(_cursorIndexOfCarePlanId);
        }
        if (_cursor.isNull(_cursorIndexOfPatientId)) {
          _item.patientId = null;
        } else {
          _item.patientId = _cursor.getString(_cursorIndexOfPatientId);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        if (_cursor.isNull(_cursorIndexOfPlanDefinitionId)) {
          _item.planDefinitionId = null;
        } else {
          _item.planDefinitionId = _cursor.getString(_cursorIndexOfPlanDefinitionId);
        }
        if (_cursor.isNull(_cursorIndexOfNextDueVaccine)) {
          _item.nextDueVaccine = null;
        } else {
          _item.nextDueVaccine = _cursor.getString(_cursorIndexOfNextDueVaccine);
        }
        _item.nextDueDate = _cursor.getLong(_cursorIndexOfNextDueDate);
        if (_cursor.isNull(_cursorIndexOfNotes)) {
          _item.notes = null;
        } else {
          _item.notes = _cursor.getString(_cursorIndexOfNotes);
        }
        if (_cursor.isNull(_cursorIndexOfFhirCarePlanId)) {
          _item.fhirCarePlanId = null;
        } else {
          _item.fhirCarePlanId = _cursor.getString(_cursorIndexOfFhirCarePlanId);
        }
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfSynced);
        _item.synced = _tmp != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
