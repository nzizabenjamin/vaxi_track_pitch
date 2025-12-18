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
import com.finalprojectgroupae.immunization.data.database.entity.ChildEntity;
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
public final class ChildDao_Impl implements ChildDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ChildEntity> __insertionAdapterOfChildEntity;

  private final EntityDeletionOrUpdateAdapter<ChildEntity> __deletionAdapterOfChildEntity;

  private final EntityDeletionOrUpdateAdapter<ChildEntity> __updateAdapterOfChildEntity;

  private final SharedSQLiteStatement __preparedStmtOfMarkChildAsSynced;

  private final SharedSQLiteStatement __preparedStmtOfDeleteChildById;

  public ChildDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfChildEntity = new EntityInsertionAdapter<ChildEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `children` (`id`,`name`,`caregiver`,`guardianId`,`village`,`dueVaccine`,`dueDate`,`status`,`months`,`statusColorRes`,`birthDate`,`locationCode`,`fhirPatientId`,`photoPath`,`isImmunized`,`lastImmunizationDate`,`nextImmunizationDate`,`createdAt`,`updatedAt`,`synced`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ChildEntity entity) {
        if (entity.id == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.id);
        }
        if (entity.name == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.name);
        }
        if (entity.caregiver == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.caregiver);
        }
        if (entity.guardianId == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.guardianId);
        }
        if (entity.village == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.village);
        }
        if (entity.dueVaccine == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.dueVaccine);
        }
        if (entity.dueDate == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.dueDate);
        }
        if (entity.status == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.status);
        }
        statement.bindLong(9, entity.months);
        statement.bindLong(10, entity.statusColorRes);
        if (entity.birthDate == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.birthDate);
        }
        if (entity.locationCode == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.locationCode);
        }
        if (entity.fhirPatientId == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.fhirPatientId);
        }
        if (entity.photoPath == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.photoPath);
        }
        final int _tmp = entity.isImmunized ? 1 : 0;
        statement.bindLong(15, _tmp);
        if (entity.lastImmunizationDate == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.lastImmunizationDate);
        }
        if (entity.nextImmunizationDate == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, entity.nextImmunizationDate);
        }
        statement.bindLong(18, entity.createdAt);
        statement.bindLong(19, entity.updatedAt);
        final int _tmp_1 = entity.synced ? 1 : 0;
        statement.bindLong(20, _tmp_1);
      }
    };
    this.__deletionAdapterOfChildEntity = new EntityDeletionOrUpdateAdapter<ChildEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `children` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ChildEntity entity) {
        if (entity.id == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.id);
        }
      }
    };
    this.__updateAdapterOfChildEntity = new EntityDeletionOrUpdateAdapter<ChildEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `children` SET `id` = ?,`name` = ?,`caregiver` = ?,`guardianId` = ?,`village` = ?,`dueVaccine` = ?,`dueDate` = ?,`status` = ?,`months` = ?,`statusColorRes` = ?,`birthDate` = ?,`locationCode` = ?,`fhirPatientId` = ?,`photoPath` = ?,`isImmunized` = ?,`lastImmunizationDate` = ?,`nextImmunizationDate` = ?,`createdAt` = ?,`updatedAt` = ?,`synced` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ChildEntity entity) {
        if (entity.id == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.id);
        }
        if (entity.name == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.name);
        }
        if (entity.caregiver == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.caregiver);
        }
        if (entity.guardianId == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.guardianId);
        }
        if (entity.village == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.village);
        }
        if (entity.dueVaccine == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.dueVaccine);
        }
        if (entity.dueDate == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.dueDate);
        }
        if (entity.status == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.status);
        }
        statement.bindLong(9, entity.months);
        statement.bindLong(10, entity.statusColorRes);
        if (entity.birthDate == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.birthDate);
        }
        if (entity.locationCode == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.locationCode);
        }
        if (entity.fhirPatientId == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.fhirPatientId);
        }
        if (entity.photoPath == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.photoPath);
        }
        final int _tmp = entity.isImmunized ? 1 : 0;
        statement.bindLong(15, _tmp);
        if (entity.lastImmunizationDate == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.lastImmunizationDate);
        }
        if (entity.nextImmunizationDate == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, entity.nextImmunizationDate);
        }
        statement.bindLong(18, entity.createdAt);
        statement.bindLong(19, entity.updatedAt);
        final int _tmp_1 = entity.synced ? 1 : 0;
        statement.bindLong(20, _tmp_1);
        if (entity.id == null) {
          statement.bindNull(21);
        } else {
          statement.bindString(21, entity.id);
        }
      }
    };
    this.__preparedStmtOfMarkChildAsSynced = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE children SET synced = 1, fhirPatientId = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteChildById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM children WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public void insertChild(final ChildEntity child) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfChildEntity.insert(child);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void insertChildren(final List<ChildEntity> children) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfChildEntity.insert(children);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteChild(final ChildEntity child) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfChildEntity.handle(child);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateChild(final ChildEntity child) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfChildEntity.handle(child);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void markChildAsSynced(final String childId, final String fhirId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfMarkChildAsSynced.acquire();
    int _argIndex = 1;
    if (fhirId == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, fhirId);
    }
    _argIndex = 2;
    if (childId == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, childId);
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
      __preparedStmtOfMarkChildAsSynced.release(_stmt);
    }
  }

  @Override
  public void deleteChildById(final String id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteChildById.acquire();
    int _argIndex = 1;
    if (id == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, id);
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
      __preparedStmtOfDeleteChildById.release(_stmt);
    }
  }

  @Override
  public List<ChildEntity> getAllChildren() {
    final String _sql = "SELECT * FROM children ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfCaregiver = CursorUtil.getColumnIndexOrThrow(_cursor, "caregiver");
      final int _cursorIndexOfGuardianId = CursorUtil.getColumnIndexOrThrow(_cursor, "guardianId");
      final int _cursorIndexOfVillage = CursorUtil.getColumnIndexOrThrow(_cursor, "village");
      final int _cursorIndexOfDueVaccine = CursorUtil.getColumnIndexOrThrow(_cursor, "dueVaccine");
      final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfMonths = CursorUtil.getColumnIndexOrThrow(_cursor, "months");
      final int _cursorIndexOfStatusColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "statusColorRes");
      final int _cursorIndexOfBirthDate = CursorUtil.getColumnIndexOrThrow(_cursor, "birthDate");
      final int _cursorIndexOfLocationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "locationCode");
      final int _cursorIndexOfFhirPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirPatientId");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfIsImmunized = CursorUtil.getColumnIndexOrThrow(_cursor, "isImmunized");
      final int _cursorIndexOfLastImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "lastImmunizationDate");
      final int _cursorIndexOfNextImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextImmunizationDate");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<ChildEntity> _result = new ArrayList<ChildEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ChildEntity _item;
        final String _tmpId;
        if (_cursor.isNull(_cursorIndexOfId)) {
          _tmpId = null;
        } else {
          _tmpId = _cursor.getString(_cursorIndexOfId);
        }
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        final String _tmpCaregiver;
        if (_cursor.isNull(_cursorIndexOfCaregiver)) {
          _tmpCaregiver = null;
        } else {
          _tmpCaregiver = _cursor.getString(_cursorIndexOfCaregiver);
        }
        final String _tmpVillage;
        if (_cursor.isNull(_cursorIndexOfVillage)) {
          _tmpVillage = null;
        } else {
          _tmpVillage = _cursor.getString(_cursorIndexOfVillage);
        }
        _item = new ChildEntity(_tmpId,_tmpName,_tmpCaregiver,_tmpVillage);
        if (_cursor.isNull(_cursorIndexOfGuardianId)) {
          _item.guardianId = null;
        } else {
          _item.guardianId = _cursor.getString(_cursorIndexOfGuardianId);
        }
        if (_cursor.isNull(_cursorIndexOfDueVaccine)) {
          _item.dueVaccine = null;
        } else {
          _item.dueVaccine = _cursor.getString(_cursorIndexOfDueVaccine);
        }
        if (_cursor.isNull(_cursorIndexOfDueDate)) {
          _item.dueDate = null;
        } else {
          _item.dueDate = _cursor.getString(_cursorIndexOfDueDate);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.months = _cursor.getInt(_cursorIndexOfMonths);
        _item.statusColorRes = _cursor.getInt(_cursorIndexOfStatusColorRes);
        if (_cursor.isNull(_cursorIndexOfBirthDate)) {
          _item.birthDate = null;
        } else {
          _item.birthDate = _cursor.getString(_cursorIndexOfBirthDate);
        }
        if (_cursor.isNull(_cursorIndexOfLocationCode)) {
          _item.locationCode = null;
        } else {
          _item.locationCode = _cursor.getString(_cursorIndexOfLocationCode);
        }
        if (_cursor.isNull(_cursorIndexOfFhirPatientId)) {
          _item.fhirPatientId = null;
        } else {
          _item.fhirPatientId = _cursor.getString(_cursorIndexOfFhirPatientId);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _item.photoPath = null;
        } else {
          _item.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsImmunized);
        _item.isImmunized = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfLastImmunizationDate)) {
          _item.lastImmunizationDate = null;
        } else {
          _item.lastImmunizationDate = _cursor.getString(_cursorIndexOfLastImmunizationDate);
        }
        if (_cursor.isNull(_cursorIndexOfNextImmunizationDate)) {
          _item.nextImmunizationDate = null;
        } else {
          _item.nextImmunizationDate = _cursor.getString(_cursorIndexOfNextImmunizationDate);
        }
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfSynced);
        _item.synced = _tmp_1 != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<ChildEntity> getAllChildrenByDueDate() {
    final String _sql = "SELECT * FROM children ORDER BY dueDate ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfCaregiver = CursorUtil.getColumnIndexOrThrow(_cursor, "caregiver");
      final int _cursorIndexOfGuardianId = CursorUtil.getColumnIndexOrThrow(_cursor, "guardianId");
      final int _cursorIndexOfVillage = CursorUtil.getColumnIndexOrThrow(_cursor, "village");
      final int _cursorIndexOfDueVaccine = CursorUtil.getColumnIndexOrThrow(_cursor, "dueVaccine");
      final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfMonths = CursorUtil.getColumnIndexOrThrow(_cursor, "months");
      final int _cursorIndexOfStatusColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "statusColorRes");
      final int _cursorIndexOfBirthDate = CursorUtil.getColumnIndexOrThrow(_cursor, "birthDate");
      final int _cursorIndexOfLocationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "locationCode");
      final int _cursorIndexOfFhirPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirPatientId");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfIsImmunized = CursorUtil.getColumnIndexOrThrow(_cursor, "isImmunized");
      final int _cursorIndexOfLastImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "lastImmunizationDate");
      final int _cursorIndexOfNextImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextImmunizationDate");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<ChildEntity> _result = new ArrayList<ChildEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ChildEntity _item;
        final String _tmpId;
        if (_cursor.isNull(_cursorIndexOfId)) {
          _tmpId = null;
        } else {
          _tmpId = _cursor.getString(_cursorIndexOfId);
        }
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        final String _tmpCaregiver;
        if (_cursor.isNull(_cursorIndexOfCaregiver)) {
          _tmpCaregiver = null;
        } else {
          _tmpCaregiver = _cursor.getString(_cursorIndexOfCaregiver);
        }
        final String _tmpVillage;
        if (_cursor.isNull(_cursorIndexOfVillage)) {
          _tmpVillage = null;
        } else {
          _tmpVillage = _cursor.getString(_cursorIndexOfVillage);
        }
        _item = new ChildEntity(_tmpId,_tmpName,_tmpCaregiver,_tmpVillage);
        if (_cursor.isNull(_cursorIndexOfGuardianId)) {
          _item.guardianId = null;
        } else {
          _item.guardianId = _cursor.getString(_cursorIndexOfGuardianId);
        }
        if (_cursor.isNull(_cursorIndexOfDueVaccine)) {
          _item.dueVaccine = null;
        } else {
          _item.dueVaccine = _cursor.getString(_cursorIndexOfDueVaccine);
        }
        if (_cursor.isNull(_cursorIndexOfDueDate)) {
          _item.dueDate = null;
        } else {
          _item.dueDate = _cursor.getString(_cursorIndexOfDueDate);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.months = _cursor.getInt(_cursorIndexOfMonths);
        _item.statusColorRes = _cursor.getInt(_cursorIndexOfStatusColorRes);
        if (_cursor.isNull(_cursorIndexOfBirthDate)) {
          _item.birthDate = null;
        } else {
          _item.birthDate = _cursor.getString(_cursorIndexOfBirthDate);
        }
        if (_cursor.isNull(_cursorIndexOfLocationCode)) {
          _item.locationCode = null;
        } else {
          _item.locationCode = _cursor.getString(_cursorIndexOfLocationCode);
        }
        if (_cursor.isNull(_cursorIndexOfFhirPatientId)) {
          _item.fhirPatientId = null;
        } else {
          _item.fhirPatientId = _cursor.getString(_cursorIndexOfFhirPatientId);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _item.photoPath = null;
        } else {
          _item.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsImmunized);
        _item.isImmunized = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfLastImmunizationDate)) {
          _item.lastImmunizationDate = null;
        } else {
          _item.lastImmunizationDate = _cursor.getString(_cursorIndexOfLastImmunizationDate);
        }
        if (_cursor.isNull(_cursorIndexOfNextImmunizationDate)) {
          _item.nextImmunizationDate = null;
        } else {
          _item.nextImmunizationDate = _cursor.getString(_cursorIndexOfNextImmunizationDate);
        }
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfSynced);
        _item.synced = _tmp_1 != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<ChildEntity> searchChildren(final String query) {
    final String _sql = "SELECT * FROM children WHERE name LIKE '%' || ? || '%' OR village LIKE '%' || ? || '%' OR caregiver LIKE '%' || ? || '%' ORDER BY createdAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    _argIndex = 2;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    _argIndex = 3;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfCaregiver = CursorUtil.getColumnIndexOrThrow(_cursor, "caregiver");
      final int _cursorIndexOfGuardianId = CursorUtil.getColumnIndexOrThrow(_cursor, "guardianId");
      final int _cursorIndexOfVillage = CursorUtil.getColumnIndexOrThrow(_cursor, "village");
      final int _cursorIndexOfDueVaccine = CursorUtil.getColumnIndexOrThrow(_cursor, "dueVaccine");
      final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfMonths = CursorUtil.getColumnIndexOrThrow(_cursor, "months");
      final int _cursorIndexOfStatusColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "statusColorRes");
      final int _cursorIndexOfBirthDate = CursorUtil.getColumnIndexOrThrow(_cursor, "birthDate");
      final int _cursorIndexOfLocationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "locationCode");
      final int _cursorIndexOfFhirPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirPatientId");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfIsImmunized = CursorUtil.getColumnIndexOrThrow(_cursor, "isImmunized");
      final int _cursorIndexOfLastImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "lastImmunizationDate");
      final int _cursorIndexOfNextImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextImmunizationDate");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<ChildEntity> _result = new ArrayList<ChildEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ChildEntity _item;
        final String _tmpId;
        if (_cursor.isNull(_cursorIndexOfId)) {
          _tmpId = null;
        } else {
          _tmpId = _cursor.getString(_cursorIndexOfId);
        }
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        final String _tmpCaregiver;
        if (_cursor.isNull(_cursorIndexOfCaregiver)) {
          _tmpCaregiver = null;
        } else {
          _tmpCaregiver = _cursor.getString(_cursorIndexOfCaregiver);
        }
        final String _tmpVillage;
        if (_cursor.isNull(_cursorIndexOfVillage)) {
          _tmpVillage = null;
        } else {
          _tmpVillage = _cursor.getString(_cursorIndexOfVillage);
        }
        _item = new ChildEntity(_tmpId,_tmpName,_tmpCaregiver,_tmpVillage);
        if (_cursor.isNull(_cursorIndexOfGuardianId)) {
          _item.guardianId = null;
        } else {
          _item.guardianId = _cursor.getString(_cursorIndexOfGuardianId);
        }
        if (_cursor.isNull(_cursorIndexOfDueVaccine)) {
          _item.dueVaccine = null;
        } else {
          _item.dueVaccine = _cursor.getString(_cursorIndexOfDueVaccine);
        }
        if (_cursor.isNull(_cursorIndexOfDueDate)) {
          _item.dueDate = null;
        } else {
          _item.dueDate = _cursor.getString(_cursorIndexOfDueDate);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.months = _cursor.getInt(_cursorIndexOfMonths);
        _item.statusColorRes = _cursor.getInt(_cursorIndexOfStatusColorRes);
        if (_cursor.isNull(_cursorIndexOfBirthDate)) {
          _item.birthDate = null;
        } else {
          _item.birthDate = _cursor.getString(_cursorIndexOfBirthDate);
        }
        if (_cursor.isNull(_cursorIndexOfLocationCode)) {
          _item.locationCode = null;
        } else {
          _item.locationCode = _cursor.getString(_cursorIndexOfLocationCode);
        }
        if (_cursor.isNull(_cursorIndexOfFhirPatientId)) {
          _item.fhirPatientId = null;
        } else {
          _item.fhirPatientId = _cursor.getString(_cursorIndexOfFhirPatientId);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _item.photoPath = null;
        } else {
          _item.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsImmunized);
        _item.isImmunized = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfLastImmunizationDate)) {
          _item.lastImmunizationDate = null;
        } else {
          _item.lastImmunizationDate = _cursor.getString(_cursorIndexOfLastImmunizationDate);
        }
        if (_cursor.isNull(_cursorIndexOfNextImmunizationDate)) {
          _item.nextImmunizationDate = null;
        } else {
          _item.nextImmunizationDate = _cursor.getString(_cursorIndexOfNextImmunizationDate);
        }
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfSynced);
        _item.synced = _tmp_1 != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public ChildEntity getChildById(final String id) {
    final String _sql = "SELECT * FROM children WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (id == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, id);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfCaregiver = CursorUtil.getColumnIndexOrThrow(_cursor, "caregiver");
      final int _cursorIndexOfGuardianId = CursorUtil.getColumnIndexOrThrow(_cursor, "guardianId");
      final int _cursorIndexOfVillage = CursorUtil.getColumnIndexOrThrow(_cursor, "village");
      final int _cursorIndexOfDueVaccine = CursorUtil.getColumnIndexOrThrow(_cursor, "dueVaccine");
      final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfMonths = CursorUtil.getColumnIndexOrThrow(_cursor, "months");
      final int _cursorIndexOfStatusColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "statusColorRes");
      final int _cursorIndexOfBirthDate = CursorUtil.getColumnIndexOrThrow(_cursor, "birthDate");
      final int _cursorIndexOfLocationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "locationCode");
      final int _cursorIndexOfFhirPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirPatientId");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfIsImmunized = CursorUtil.getColumnIndexOrThrow(_cursor, "isImmunized");
      final int _cursorIndexOfLastImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "lastImmunizationDate");
      final int _cursorIndexOfNextImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextImmunizationDate");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final ChildEntity _result;
      if (_cursor.moveToFirst()) {
        final String _tmpId;
        if (_cursor.isNull(_cursorIndexOfId)) {
          _tmpId = null;
        } else {
          _tmpId = _cursor.getString(_cursorIndexOfId);
        }
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        final String _tmpCaregiver;
        if (_cursor.isNull(_cursorIndexOfCaregiver)) {
          _tmpCaregiver = null;
        } else {
          _tmpCaregiver = _cursor.getString(_cursorIndexOfCaregiver);
        }
        final String _tmpVillage;
        if (_cursor.isNull(_cursorIndexOfVillage)) {
          _tmpVillage = null;
        } else {
          _tmpVillage = _cursor.getString(_cursorIndexOfVillage);
        }
        _result = new ChildEntity(_tmpId,_tmpName,_tmpCaregiver,_tmpVillage);
        if (_cursor.isNull(_cursorIndexOfGuardianId)) {
          _result.guardianId = null;
        } else {
          _result.guardianId = _cursor.getString(_cursorIndexOfGuardianId);
        }
        if (_cursor.isNull(_cursorIndexOfDueVaccine)) {
          _result.dueVaccine = null;
        } else {
          _result.dueVaccine = _cursor.getString(_cursorIndexOfDueVaccine);
        }
        if (_cursor.isNull(_cursorIndexOfDueDate)) {
          _result.dueDate = null;
        } else {
          _result.dueDate = _cursor.getString(_cursorIndexOfDueDate);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _result.months = _cursor.getInt(_cursorIndexOfMonths);
        _result.statusColorRes = _cursor.getInt(_cursorIndexOfStatusColorRes);
        if (_cursor.isNull(_cursorIndexOfBirthDate)) {
          _result.birthDate = null;
        } else {
          _result.birthDate = _cursor.getString(_cursorIndexOfBirthDate);
        }
        if (_cursor.isNull(_cursorIndexOfLocationCode)) {
          _result.locationCode = null;
        } else {
          _result.locationCode = _cursor.getString(_cursorIndexOfLocationCode);
        }
        if (_cursor.isNull(_cursorIndexOfFhirPatientId)) {
          _result.fhirPatientId = null;
        } else {
          _result.fhirPatientId = _cursor.getString(_cursorIndexOfFhirPatientId);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _result.photoPath = null;
        } else {
          _result.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsImmunized);
        _result.isImmunized = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfLastImmunizationDate)) {
          _result.lastImmunizationDate = null;
        } else {
          _result.lastImmunizationDate = _cursor.getString(_cursorIndexOfLastImmunizationDate);
        }
        if (_cursor.isNull(_cursorIndexOfNextImmunizationDate)) {
          _result.nextImmunizationDate = null;
        } else {
          _result.nextImmunizationDate = _cursor.getString(_cursorIndexOfNextImmunizationDate);
        }
        _result.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfSynced);
        _result.synced = _tmp_1 != 0;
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
  public List<ChildEntity> getChildrenByStatus(final String status) {
    final String _sql = "SELECT * FROM children WHERE status = ? ORDER BY dueDate ASC";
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
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfCaregiver = CursorUtil.getColumnIndexOrThrow(_cursor, "caregiver");
      final int _cursorIndexOfGuardianId = CursorUtil.getColumnIndexOrThrow(_cursor, "guardianId");
      final int _cursorIndexOfVillage = CursorUtil.getColumnIndexOrThrow(_cursor, "village");
      final int _cursorIndexOfDueVaccine = CursorUtil.getColumnIndexOrThrow(_cursor, "dueVaccine");
      final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfMonths = CursorUtil.getColumnIndexOrThrow(_cursor, "months");
      final int _cursorIndexOfStatusColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "statusColorRes");
      final int _cursorIndexOfBirthDate = CursorUtil.getColumnIndexOrThrow(_cursor, "birthDate");
      final int _cursorIndexOfLocationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "locationCode");
      final int _cursorIndexOfFhirPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirPatientId");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfIsImmunized = CursorUtil.getColumnIndexOrThrow(_cursor, "isImmunized");
      final int _cursorIndexOfLastImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "lastImmunizationDate");
      final int _cursorIndexOfNextImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextImmunizationDate");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<ChildEntity> _result = new ArrayList<ChildEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ChildEntity _item;
        final String _tmpId;
        if (_cursor.isNull(_cursorIndexOfId)) {
          _tmpId = null;
        } else {
          _tmpId = _cursor.getString(_cursorIndexOfId);
        }
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        final String _tmpCaregiver;
        if (_cursor.isNull(_cursorIndexOfCaregiver)) {
          _tmpCaregiver = null;
        } else {
          _tmpCaregiver = _cursor.getString(_cursorIndexOfCaregiver);
        }
        final String _tmpVillage;
        if (_cursor.isNull(_cursorIndexOfVillage)) {
          _tmpVillage = null;
        } else {
          _tmpVillage = _cursor.getString(_cursorIndexOfVillage);
        }
        _item = new ChildEntity(_tmpId,_tmpName,_tmpCaregiver,_tmpVillage);
        if (_cursor.isNull(_cursorIndexOfGuardianId)) {
          _item.guardianId = null;
        } else {
          _item.guardianId = _cursor.getString(_cursorIndexOfGuardianId);
        }
        if (_cursor.isNull(_cursorIndexOfDueVaccine)) {
          _item.dueVaccine = null;
        } else {
          _item.dueVaccine = _cursor.getString(_cursorIndexOfDueVaccine);
        }
        if (_cursor.isNull(_cursorIndexOfDueDate)) {
          _item.dueDate = null;
        } else {
          _item.dueDate = _cursor.getString(_cursorIndexOfDueDate);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.months = _cursor.getInt(_cursorIndexOfMonths);
        _item.statusColorRes = _cursor.getInt(_cursorIndexOfStatusColorRes);
        if (_cursor.isNull(_cursorIndexOfBirthDate)) {
          _item.birthDate = null;
        } else {
          _item.birthDate = _cursor.getString(_cursorIndexOfBirthDate);
        }
        if (_cursor.isNull(_cursorIndexOfLocationCode)) {
          _item.locationCode = null;
        } else {
          _item.locationCode = _cursor.getString(_cursorIndexOfLocationCode);
        }
        if (_cursor.isNull(_cursorIndexOfFhirPatientId)) {
          _item.fhirPatientId = null;
        } else {
          _item.fhirPatientId = _cursor.getString(_cursorIndexOfFhirPatientId);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _item.photoPath = null;
        } else {
          _item.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsImmunized);
        _item.isImmunized = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfLastImmunizationDate)) {
          _item.lastImmunizationDate = null;
        } else {
          _item.lastImmunizationDate = _cursor.getString(_cursorIndexOfLastImmunizationDate);
        }
        if (_cursor.isNull(_cursorIndexOfNextImmunizationDate)) {
          _item.nextImmunizationDate = null;
        } else {
          _item.nextImmunizationDate = _cursor.getString(_cursorIndexOfNextImmunizationDate);
        }
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfSynced);
        _item.synced = _tmp_1 != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<ChildEntity> getChildrenByVillage(final String village) {
    final String _sql = "SELECT * FROM children WHERE village = ? ORDER BY dueDate ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (village == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, village);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfCaregiver = CursorUtil.getColumnIndexOrThrow(_cursor, "caregiver");
      final int _cursorIndexOfGuardianId = CursorUtil.getColumnIndexOrThrow(_cursor, "guardianId");
      final int _cursorIndexOfVillage = CursorUtil.getColumnIndexOrThrow(_cursor, "village");
      final int _cursorIndexOfDueVaccine = CursorUtil.getColumnIndexOrThrow(_cursor, "dueVaccine");
      final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfMonths = CursorUtil.getColumnIndexOrThrow(_cursor, "months");
      final int _cursorIndexOfStatusColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "statusColorRes");
      final int _cursorIndexOfBirthDate = CursorUtil.getColumnIndexOrThrow(_cursor, "birthDate");
      final int _cursorIndexOfLocationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "locationCode");
      final int _cursorIndexOfFhirPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirPatientId");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfIsImmunized = CursorUtil.getColumnIndexOrThrow(_cursor, "isImmunized");
      final int _cursorIndexOfLastImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "lastImmunizationDate");
      final int _cursorIndexOfNextImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextImmunizationDate");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<ChildEntity> _result = new ArrayList<ChildEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ChildEntity _item;
        final String _tmpId;
        if (_cursor.isNull(_cursorIndexOfId)) {
          _tmpId = null;
        } else {
          _tmpId = _cursor.getString(_cursorIndexOfId);
        }
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        final String _tmpCaregiver;
        if (_cursor.isNull(_cursorIndexOfCaregiver)) {
          _tmpCaregiver = null;
        } else {
          _tmpCaregiver = _cursor.getString(_cursorIndexOfCaregiver);
        }
        final String _tmpVillage;
        if (_cursor.isNull(_cursorIndexOfVillage)) {
          _tmpVillage = null;
        } else {
          _tmpVillage = _cursor.getString(_cursorIndexOfVillage);
        }
        _item = new ChildEntity(_tmpId,_tmpName,_tmpCaregiver,_tmpVillage);
        if (_cursor.isNull(_cursorIndexOfGuardianId)) {
          _item.guardianId = null;
        } else {
          _item.guardianId = _cursor.getString(_cursorIndexOfGuardianId);
        }
        if (_cursor.isNull(_cursorIndexOfDueVaccine)) {
          _item.dueVaccine = null;
        } else {
          _item.dueVaccine = _cursor.getString(_cursorIndexOfDueVaccine);
        }
        if (_cursor.isNull(_cursorIndexOfDueDate)) {
          _item.dueDate = null;
        } else {
          _item.dueDate = _cursor.getString(_cursorIndexOfDueDate);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.months = _cursor.getInt(_cursorIndexOfMonths);
        _item.statusColorRes = _cursor.getInt(_cursorIndexOfStatusColorRes);
        if (_cursor.isNull(_cursorIndexOfBirthDate)) {
          _item.birthDate = null;
        } else {
          _item.birthDate = _cursor.getString(_cursorIndexOfBirthDate);
        }
        if (_cursor.isNull(_cursorIndexOfLocationCode)) {
          _item.locationCode = null;
        } else {
          _item.locationCode = _cursor.getString(_cursorIndexOfLocationCode);
        }
        if (_cursor.isNull(_cursorIndexOfFhirPatientId)) {
          _item.fhirPatientId = null;
        } else {
          _item.fhirPatientId = _cursor.getString(_cursorIndexOfFhirPatientId);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _item.photoPath = null;
        } else {
          _item.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsImmunized);
        _item.isImmunized = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfLastImmunizationDate)) {
          _item.lastImmunizationDate = null;
        } else {
          _item.lastImmunizationDate = _cursor.getString(_cursorIndexOfLastImmunizationDate);
        }
        if (_cursor.isNull(_cursorIndexOfNextImmunizationDate)) {
          _item.nextImmunizationDate = null;
        } else {
          _item.nextImmunizationDate = _cursor.getString(_cursorIndexOfNextImmunizationDate);
        }
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfSynced);
        _item.synced = _tmp_1 != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<ChildEntity> getUnsyncedChildren() {
    final String _sql = "SELECT * FROM children WHERE synced = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfCaregiver = CursorUtil.getColumnIndexOrThrow(_cursor, "caregiver");
      final int _cursorIndexOfGuardianId = CursorUtil.getColumnIndexOrThrow(_cursor, "guardianId");
      final int _cursorIndexOfVillage = CursorUtil.getColumnIndexOrThrow(_cursor, "village");
      final int _cursorIndexOfDueVaccine = CursorUtil.getColumnIndexOrThrow(_cursor, "dueVaccine");
      final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfMonths = CursorUtil.getColumnIndexOrThrow(_cursor, "months");
      final int _cursorIndexOfStatusColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "statusColorRes");
      final int _cursorIndexOfBirthDate = CursorUtil.getColumnIndexOrThrow(_cursor, "birthDate");
      final int _cursorIndexOfLocationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "locationCode");
      final int _cursorIndexOfFhirPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirPatientId");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfIsImmunized = CursorUtil.getColumnIndexOrThrow(_cursor, "isImmunized");
      final int _cursorIndexOfLastImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "lastImmunizationDate");
      final int _cursorIndexOfNextImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextImmunizationDate");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<ChildEntity> _result = new ArrayList<ChildEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ChildEntity _item;
        final String _tmpId;
        if (_cursor.isNull(_cursorIndexOfId)) {
          _tmpId = null;
        } else {
          _tmpId = _cursor.getString(_cursorIndexOfId);
        }
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        final String _tmpCaregiver;
        if (_cursor.isNull(_cursorIndexOfCaregiver)) {
          _tmpCaregiver = null;
        } else {
          _tmpCaregiver = _cursor.getString(_cursorIndexOfCaregiver);
        }
        final String _tmpVillage;
        if (_cursor.isNull(_cursorIndexOfVillage)) {
          _tmpVillage = null;
        } else {
          _tmpVillage = _cursor.getString(_cursorIndexOfVillage);
        }
        _item = new ChildEntity(_tmpId,_tmpName,_tmpCaregiver,_tmpVillage);
        if (_cursor.isNull(_cursorIndexOfGuardianId)) {
          _item.guardianId = null;
        } else {
          _item.guardianId = _cursor.getString(_cursorIndexOfGuardianId);
        }
        if (_cursor.isNull(_cursorIndexOfDueVaccine)) {
          _item.dueVaccine = null;
        } else {
          _item.dueVaccine = _cursor.getString(_cursorIndexOfDueVaccine);
        }
        if (_cursor.isNull(_cursorIndexOfDueDate)) {
          _item.dueDate = null;
        } else {
          _item.dueDate = _cursor.getString(_cursorIndexOfDueDate);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.months = _cursor.getInt(_cursorIndexOfMonths);
        _item.statusColorRes = _cursor.getInt(_cursorIndexOfStatusColorRes);
        if (_cursor.isNull(_cursorIndexOfBirthDate)) {
          _item.birthDate = null;
        } else {
          _item.birthDate = _cursor.getString(_cursorIndexOfBirthDate);
        }
        if (_cursor.isNull(_cursorIndexOfLocationCode)) {
          _item.locationCode = null;
        } else {
          _item.locationCode = _cursor.getString(_cursorIndexOfLocationCode);
        }
        if (_cursor.isNull(_cursorIndexOfFhirPatientId)) {
          _item.fhirPatientId = null;
        } else {
          _item.fhirPatientId = _cursor.getString(_cursorIndexOfFhirPatientId);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _item.photoPath = null;
        } else {
          _item.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsImmunized);
        _item.isImmunized = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfLastImmunizationDate)) {
          _item.lastImmunizationDate = null;
        } else {
          _item.lastImmunizationDate = _cursor.getString(_cursorIndexOfLastImmunizationDate);
        }
        if (_cursor.isNull(_cursorIndexOfNextImmunizationDate)) {
          _item.nextImmunizationDate = null;
        } else {
          _item.nextImmunizationDate = _cursor.getString(_cursorIndexOfNextImmunizationDate);
        }
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfSynced);
        _item.synced = _tmp_1 != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<ChildEntity> getChildrenByGuardianId(final String guardianId) {
    final String _sql = "SELECT * FROM children WHERE guardianId = ? ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (guardianId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, guardianId);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfCaregiver = CursorUtil.getColumnIndexOrThrow(_cursor, "caregiver");
      final int _cursorIndexOfGuardianId = CursorUtil.getColumnIndexOrThrow(_cursor, "guardianId");
      final int _cursorIndexOfVillage = CursorUtil.getColumnIndexOrThrow(_cursor, "village");
      final int _cursorIndexOfDueVaccine = CursorUtil.getColumnIndexOrThrow(_cursor, "dueVaccine");
      final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfMonths = CursorUtil.getColumnIndexOrThrow(_cursor, "months");
      final int _cursorIndexOfStatusColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "statusColorRes");
      final int _cursorIndexOfBirthDate = CursorUtil.getColumnIndexOrThrow(_cursor, "birthDate");
      final int _cursorIndexOfLocationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "locationCode");
      final int _cursorIndexOfFhirPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirPatientId");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfIsImmunized = CursorUtil.getColumnIndexOrThrow(_cursor, "isImmunized");
      final int _cursorIndexOfLastImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "lastImmunizationDate");
      final int _cursorIndexOfNextImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextImmunizationDate");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<ChildEntity> _result = new ArrayList<ChildEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ChildEntity _item;
        final String _tmpId;
        if (_cursor.isNull(_cursorIndexOfId)) {
          _tmpId = null;
        } else {
          _tmpId = _cursor.getString(_cursorIndexOfId);
        }
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        final String _tmpCaregiver;
        if (_cursor.isNull(_cursorIndexOfCaregiver)) {
          _tmpCaregiver = null;
        } else {
          _tmpCaregiver = _cursor.getString(_cursorIndexOfCaregiver);
        }
        final String _tmpVillage;
        if (_cursor.isNull(_cursorIndexOfVillage)) {
          _tmpVillage = null;
        } else {
          _tmpVillage = _cursor.getString(_cursorIndexOfVillage);
        }
        _item = new ChildEntity(_tmpId,_tmpName,_tmpCaregiver,_tmpVillage);
        if (_cursor.isNull(_cursorIndexOfGuardianId)) {
          _item.guardianId = null;
        } else {
          _item.guardianId = _cursor.getString(_cursorIndexOfGuardianId);
        }
        if (_cursor.isNull(_cursorIndexOfDueVaccine)) {
          _item.dueVaccine = null;
        } else {
          _item.dueVaccine = _cursor.getString(_cursorIndexOfDueVaccine);
        }
        if (_cursor.isNull(_cursorIndexOfDueDate)) {
          _item.dueDate = null;
        } else {
          _item.dueDate = _cursor.getString(_cursorIndexOfDueDate);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.months = _cursor.getInt(_cursorIndexOfMonths);
        _item.statusColorRes = _cursor.getInt(_cursorIndexOfStatusColorRes);
        if (_cursor.isNull(_cursorIndexOfBirthDate)) {
          _item.birthDate = null;
        } else {
          _item.birthDate = _cursor.getString(_cursorIndexOfBirthDate);
        }
        if (_cursor.isNull(_cursorIndexOfLocationCode)) {
          _item.locationCode = null;
        } else {
          _item.locationCode = _cursor.getString(_cursorIndexOfLocationCode);
        }
        if (_cursor.isNull(_cursorIndexOfFhirPatientId)) {
          _item.fhirPatientId = null;
        } else {
          _item.fhirPatientId = _cursor.getString(_cursorIndexOfFhirPatientId);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _item.photoPath = null;
        } else {
          _item.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsImmunized);
        _item.isImmunized = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfLastImmunizationDate)) {
          _item.lastImmunizationDate = null;
        } else {
          _item.lastImmunizationDate = _cursor.getString(_cursorIndexOfLastImmunizationDate);
        }
        if (_cursor.isNull(_cursorIndexOfNextImmunizationDate)) {
          _item.nextImmunizationDate = null;
        } else {
          _item.nextImmunizationDate = _cursor.getString(_cursorIndexOfNextImmunizationDate);
        }
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfSynced);
        _item.synced = _tmp_1 != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public ChildEntity getChildByGuardianId(final String guardianId) {
    final String _sql = "SELECT * FROM children WHERE guardianId = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (guardianId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, guardianId);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfCaregiver = CursorUtil.getColumnIndexOrThrow(_cursor, "caregiver");
      final int _cursorIndexOfGuardianId = CursorUtil.getColumnIndexOrThrow(_cursor, "guardianId");
      final int _cursorIndexOfVillage = CursorUtil.getColumnIndexOrThrow(_cursor, "village");
      final int _cursorIndexOfDueVaccine = CursorUtil.getColumnIndexOrThrow(_cursor, "dueVaccine");
      final int _cursorIndexOfDueDate = CursorUtil.getColumnIndexOrThrow(_cursor, "dueDate");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfMonths = CursorUtil.getColumnIndexOrThrow(_cursor, "months");
      final int _cursorIndexOfStatusColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "statusColorRes");
      final int _cursorIndexOfBirthDate = CursorUtil.getColumnIndexOrThrow(_cursor, "birthDate");
      final int _cursorIndexOfLocationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "locationCode");
      final int _cursorIndexOfFhirPatientId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirPatientId");
      final int _cursorIndexOfPhotoPath = CursorUtil.getColumnIndexOrThrow(_cursor, "photoPath");
      final int _cursorIndexOfIsImmunized = CursorUtil.getColumnIndexOrThrow(_cursor, "isImmunized");
      final int _cursorIndexOfLastImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "lastImmunizationDate");
      final int _cursorIndexOfNextImmunizationDate = CursorUtil.getColumnIndexOrThrow(_cursor, "nextImmunizationDate");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final ChildEntity _result;
      if (_cursor.moveToFirst()) {
        final String _tmpId;
        if (_cursor.isNull(_cursorIndexOfId)) {
          _tmpId = null;
        } else {
          _tmpId = _cursor.getString(_cursorIndexOfId);
        }
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        final String _tmpCaregiver;
        if (_cursor.isNull(_cursorIndexOfCaregiver)) {
          _tmpCaregiver = null;
        } else {
          _tmpCaregiver = _cursor.getString(_cursorIndexOfCaregiver);
        }
        final String _tmpVillage;
        if (_cursor.isNull(_cursorIndexOfVillage)) {
          _tmpVillage = null;
        } else {
          _tmpVillage = _cursor.getString(_cursorIndexOfVillage);
        }
        _result = new ChildEntity(_tmpId,_tmpName,_tmpCaregiver,_tmpVillage);
        if (_cursor.isNull(_cursorIndexOfGuardianId)) {
          _result.guardianId = null;
        } else {
          _result.guardianId = _cursor.getString(_cursorIndexOfGuardianId);
        }
        if (_cursor.isNull(_cursorIndexOfDueVaccine)) {
          _result.dueVaccine = null;
        } else {
          _result.dueVaccine = _cursor.getString(_cursorIndexOfDueVaccine);
        }
        if (_cursor.isNull(_cursorIndexOfDueDate)) {
          _result.dueDate = null;
        } else {
          _result.dueDate = _cursor.getString(_cursorIndexOfDueDate);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _result.months = _cursor.getInt(_cursorIndexOfMonths);
        _result.statusColorRes = _cursor.getInt(_cursorIndexOfStatusColorRes);
        if (_cursor.isNull(_cursorIndexOfBirthDate)) {
          _result.birthDate = null;
        } else {
          _result.birthDate = _cursor.getString(_cursorIndexOfBirthDate);
        }
        if (_cursor.isNull(_cursorIndexOfLocationCode)) {
          _result.locationCode = null;
        } else {
          _result.locationCode = _cursor.getString(_cursorIndexOfLocationCode);
        }
        if (_cursor.isNull(_cursorIndexOfFhirPatientId)) {
          _result.fhirPatientId = null;
        } else {
          _result.fhirPatientId = _cursor.getString(_cursorIndexOfFhirPatientId);
        }
        if (_cursor.isNull(_cursorIndexOfPhotoPath)) {
          _result.photoPath = null;
        } else {
          _result.photoPath = _cursor.getString(_cursorIndexOfPhotoPath);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsImmunized);
        _result.isImmunized = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfLastImmunizationDate)) {
          _result.lastImmunizationDate = null;
        } else {
          _result.lastImmunizationDate = _cursor.getString(_cursorIndexOfLastImmunizationDate);
        }
        if (_cursor.isNull(_cursorIndexOfNextImmunizationDate)) {
          _result.nextImmunizationDate = null;
        } else {
          _result.nextImmunizationDate = _cursor.getString(_cursorIndexOfNextImmunizationDate);
        }
        _result.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result.updatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfSynced);
        _result.synced = _tmp_1 != 0;
      } else {
        _result = null;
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
