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
import com.finalprojectgroupae.immunization.data.database.entity.ImmunizationEntity;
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
public final class ImmunizationDao_Impl implements ImmunizationDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ImmunizationEntity> __insertionAdapterOfImmunizationEntity;

  private final EntityDeletionOrUpdateAdapter<ImmunizationEntity> __deletionAdapterOfImmunizationEntity;

  private final EntityDeletionOrUpdateAdapter<ImmunizationEntity> __updateAdapterOfImmunizationEntity;

  private final SharedSQLiteStatement __preparedStmtOfMarkImmunizationAsSynced;

  private final SharedSQLiteStatement __preparedStmtOfDeleteImmunizationById;

  public ImmunizationDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfImmunizationEntity = new EntityInsertionAdapter<ImmunizationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `immunizations` (`id`,`childId`,`vaccineCode`,`vaccineName`,`doseNumber`,`administeredOn`,`dateAdministered`,`status`,`lotNumber`,`adverseEvent`,`adverseEventDescription`,`fhirImmunizationId`,`fhirImmunizationCode`,`createdAt`,`updatedAt`,`synced`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ImmunizationEntity entity) {
        if (entity.id == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.id);
        }
        if (entity.childId == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.childId);
        }
        if (entity.vaccineCode == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.vaccineCode);
        }
        if (entity.vaccineName == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.vaccineName);
        }
        statement.bindLong(5, entity.doseNumber);
        statement.bindLong(6, entity.administeredOn);
        if (entity.dateAdministered == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.dateAdministered);
        }
        if (entity.status == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.status);
        }
        if (entity.lotNumber == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.lotNumber);
        }
        final int _tmp = entity.adverseEvent ? 1 : 0;
        statement.bindLong(10, _tmp);
        if (entity.adverseEventDescription == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.adverseEventDescription);
        }
        if (entity.fhirImmunizationId == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.fhirImmunizationId);
        }
        if (entity.fhirImmunizationCode == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.fhirImmunizationCode);
        }
        statement.bindLong(14, entity.createdAt);
        statement.bindLong(15, entity.updatedAt);
        final int _tmp_1 = entity.synced ? 1 : 0;
        statement.bindLong(16, _tmp_1);
      }
    };
    this.__deletionAdapterOfImmunizationEntity = new EntityDeletionOrUpdateAdapter<ImmunizationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `immunizations` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ImmunizationEntity entity) {
        if (entity.id == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.id);
        }
      }
    };
    this.__updateAdapterOfImmunizationEntity = new EntityDeletionOrUpdateAdapter<ImmunizationEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `immunizations` SET `id` = ?,`childId` = ?,`vaccineCode` = ?,`vaccineName` = ?,`doseNumber` = ?,`administeredOn` = ?,`dateAdministered` = ?,`status` = ?,`lotNumber` = ?,`adverseEvent` = ?,`adverseEventDescription` = ?,`fhirImmunizationId` = ?,`fhirImmunizationCode` = ?,`createdAt` = ?,`updatedAt` = ?,`synced` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ImmunizationEntity entity) {
        if (entity.id == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.id);
        }
        if (entity.childId == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.childId);
        }
        if (entity.vaccineCode == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.vaccineCode);
        }
        if (entity.vaccineName == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.vaccineName);
        }
        statement.bindLong(5, entity.doseNumber);
        statement.bindLong(6, entity.administeredOn);
        if (entity.dateAdministered == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.dateAdministered);
        }
        if (entity.status == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.status);
        }
        if (entity.lotNumber == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.lotNumber);
        }
        final int _tmp = entity.adverseEvent ? 1 : 0;
        statement.bindLong(10, _tmp);
        if (entity.adverseEventDescription == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.adverseEventDescription);
        }
        if (entity.fhirImmunizationId == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.fhirImmunizationId);
        }
        if (entity.fhirImmunizationCode == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.fhirImmunizationCode);
        }
        statement.bindLong(14, entity.createdAt);
        statement.bindLong(15, entity.updatedAt);
        final int _tmp_1 = entity.synced ? 1 : 0;
        statement.bindLong(16, _tmp_1);
        if (entity.id == null) {
          statement.bindNull(17);
        } else {
          statement.bindString(17, entity.id);
        }
      }
    };
    this.__preparedStmtOfMarkImmunizationAsSynced = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE immunizations SET synced = 1, fhirImmunizationId = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteImmunizationById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM immunizations WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public void insertImmunization(final ImmunizationEntity immunization) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfImmunizationEntity.insert(immunization);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void insertImmunizations(final List<ImmunizationEntity> immunizations) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfImmunizationEntity.insert(immunizations);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteImmunization(final ImmunizationEntity immunization) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfImmunizationEntity.handle(immunization);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateImmunization(final ImmunizationEntity immunization) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfImmunizationEntity.handle(immunization);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void markImmunizationAsSynced(final String immunizationId, final String fhirId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfMarkImmunizationAsSynced.acquire();
    int _argIndex = 1;
    if (fhirId == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, fhirId);
    }
    _argIndex = 2;
    if (immunizationId == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, immunizationId);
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
      __preparedStmtOfMarkImmunizationAsSynced.release(_stmt);
    }
  }

  @Override
  public void deleteImmunizationById(final String id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteImmunizationById.acquire();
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
      __preparedStmtOfDeleteImmunizationById.release(_stmt);
    }
  }

  @Override
  public List<ImmunizationEntity> getAllImmunizations() {
    final String _sql = "SELECT * FROM immunizations ORDER BY administeredOn DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
      final int _cursorIndexOfVaccineCode = CursorUtil.getColumnIndexOrThrow(_cursor, "vaccineCode");
      final int _cursorIndexOfVaccineName = CursorUtil.getColumnIndexOrThrow(_cursor, "vaccineName");
      final int _cursorIndexOfDoseNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "doseNumber");
      final int _cursorIndexOfAdministeredOn = CursorUtil.getColumnIndexOrThrow(_cursor, "administeredOn");
      final int _cursorIndexOfDateAdministered = CursorUtil.getColumnIndexOrThrow(_cursor, "dateAdministered");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfLotNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "lotNumber");
      final int _cursorIndexOfAdverseEvent = CursorUtil.getColumnIndexOrThrow(_cursor, "adverseEvent");
      final int _cursorIndexOfAdverseEventDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "adverseEventDescription");
      final int _cursorIndexOfFhirImmunizationId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirImmunizationId");
      final int _cursorIndexOfFhirImmunizationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirImmunizationCode");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<ImmunizationEntity> _result = new ArrayList<ImmunizationEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ImmunizationEntity _item;
        _item = new ImmunizationEntity();
        if (_cursor.isNull(_cursorIndexOfId)) {
          _item.id = null;
        } else {
          _item.id = _cursor.getString(_cursorIndexOfId);
        }
        if (_cursor.isNull(_cursorIndexOfChildId)) {
          _item.childId = null;
        } else {
          _item.childId = _cursor.getString(_cursorIndexOfChildId);
        }
        if (_cursor.isNull(_cursorIndexOfVaccineCode)) {
          _item.vaccineCode = null;
        } else {
          _item.vaccineCode = _cursor.getString(_cursorIndexOfVaccineCode);
        }
        if (_cursor.isNull(_cursorIndexOfVaccineName)) {
          _item.vaccineName = null;
        } else {
          _item.vaccineName = _cursor.getString(_cursorIndexOfVaccineName);
        }
        _item.doseNumber = _cursor.getInt(_cursorIndexOfDoseNumber);
        _item.administeredOn = _cursor.getLong(_cursorIndexOfAdministeredOn);
        if (_cursor.isNull(_cursorIndexOfDateAdministered)) {
          _item.dateAdministered = null;
        } else {
          _item.dateAdministered = _cursor.getString(_cursorIndexOfDateAdministered);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        if (_cursor.isNull(_cursorIndexOfLotNumber)) {
          _item.lotNumber = null;
        } else {
          _item.lotNumber = _cursor.getString(_cursorIndexOfLotNumber);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfAdverseEvent);
        _item.adverseEvent = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfAdverseEventDescription)) {
          _item.adverseEventDescription = null;
        } else {
          _item.adverseEventDescription = _cursor.getString(_cursorIndexOfAdverseEventDescription);
        }
        if (_cursor.isNull(_cursorIndexOfFhirImmunizationId)) {
          _item.fhirImmunizationId = null;
        } else {
          _item.fhirImmunizationId = _cursor.getString(_cursorIndexOfFhirImmunizationId);
        }
        if (_cursor.isNull(_cursorIndexOfFhirImmunizationCode)) {
          _item.fhirImmunizationCode = null;
        } else {
          _item.fhirImmunizationCode = _cursor.getString(_cursorIndexOfFhirImmunizationCode);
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
  public ImmunizationEntity getImmunizationById(final String id) {
    final String _sql = "SELECT * FROM immunizations WHERE id = ? LIMIT 1";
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
      final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
      final int _cursorIndexOfVaccineCode = CursorUtil.getColumnIndexOrThrow(_cursor, "vaccineCode");
      final int _cursorIndexOfVaccineName = CursorUtil.getColumnIndexOrThrow(_cursor, "vaccineName");
      final int _cursorIndexOfDoseNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "doseNumber");
      final int _cursorIndexOfAdministeredOn = CursorUtil.getColumnIndexOrThrow(_cursor, "administeredOn");
      final int _cursorIndexOfDateAdministered = CursorUtil.getColumnIndexOrThrow(_cursor, "dateAdministered");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfLotNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "lotNumber");
      final int _cursorIndexOfAdverseEvent = CursorUtil.getColumnIndexOrThrow(_cursor, "adverseEvent");
      final int _cursorIndexOfAdverseEventDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "adverseEventDescription");
      final int _cursorIndexOfFhirImmunizationId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirImmunizationId");
      final int _cursorIndexOfFhirImmunizationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirImmunizationCode");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final ImmunizationEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new ImmunizationEntity();
        if (_cursor.isNull(_cursorIndexOfId)) {
          _result.id = null;
        } else {
          _result.id = _cursor.getString(_cursorIndexOfId);
        }
        if (_cursor.isNull(_cursorIndexOfChildId)) {
          _result.childId = null;
        } else {
          _result.childId = _cursor.getString(_cursorIndexOfChildId);
        }
        if (_cursor.isNull(_cursorIndexOfVaccineCode)) {
          _result.vaccineCode = null;
        } else {
          _result.vaccineCode = _cursor.getString(_cursorIndexOfVaccineCode);
        }
        if (_cursor.isNull(_cursorIndexOfVaccineName)) {
          _result.vaccineName = null;
        } else {
          _result.vaccineName = _cursor.getString(_cursorIndexOfVaccineName);
        }
        _result.doseNumber = _cursor.getInt(_cursorIndexOfDoseNumber);
        _result.administeredOn = _cursor.getLong(_cursorIndexOfAdministeredOn);
        if (_cursor.isNull(_cursorIndexOfDateAdministered)) {
          _result.dateAdministered = null;
        } else {
          _result.dateAdministered = _cursor.getString(_cursorIndexOfDateAdministered);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
        }
        if (_cursor.isNull(_cursorIndexOfLotNumber)) {
          _result.lotNumber = null;
        } else {
          _result.lotNumber = _cursor.getString(_cursorIndexOfLotNumber);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfAdverseEvent);
        _result.adverseEvent = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfAdverseEventDescription)) {
          _result.adverseEventDescription = null;
        } else {
          _result.adverseEventDescription = _cursor.getString(_cursorIndexOfAdverseEventDescription);
        }
        if (_cursor.isNull(_cursorIndexOfFhirImmunizationId)) {
          _result.fhirImmunizationId = null;
        } else {
          _result.fhirImmunizationId = _cursor.getString(_cursorIndexOfFhirImmunizationId);
        }
        if (_cursor.isNull(_cursorIndexOfFhirImmunizationCode)) {
          _result.fhirImmunizationCode = null;
        } else {
          _result.fhirImmunizationCode = _cursor.getString(_cursorIndexOfFhirImmunizationCode);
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
  public List<ImmunizationEntity> getImmunizationsByChildId(final String childId) {
    final String _sql = "SELECT * FROM immunizations WHERE childId = ? ORDER BY administeredOn DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (childId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, childId);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
      final int _cursorIndexOfVaccineCode = CursorUtil.getColumnIndexOrThrow(_cursor, "vaccineCode");
      final int _cursorIndexOfVaccineName = CursorUtil.getColumnIndexOrThrow(_cursor, "vaccineName");
      final int _cursorIndexOfDoseNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "doseNumber");
      final int _cursorIndexOfAdministeredOn = CursorUtil.getColumnIndexOrThrow(_cursor, "administeredOn");
      final int _cursorIndexOfDateAdministered = CursorUtil.getColumnIndexOrThrow(_cursor, "dateAdministered");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfLotNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "lotNumber");
      final int _cursorIndexOfAdverseEvent = CursorUtil.getColumnIndexOrThrow(_cursor, "adverseEvent");
      final int _cursorIndexOfAdverseEventDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "adverseEventDescription");
      final int _cursorIndexOfFhirImmunizationId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirImmunizationId");
      final int _cursorIndexOfFhirImmunizationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirImmunizationCode");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<ImmunizationEntity> _result = new ArrayList<ImmunizationEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ImmunizationEntity _item;
        _item = new ImmunizationEntity();
        if (_cursor.isNull(_cursorIndexOfId)) {
          _item.id = null;
        } else {
          _item.id = _cursor.getString(_cursorIndexOfId);
        }
        if (_cursor.isNull(_cursorIndexOfChildId)) {
          _item.childId = null;
        } else {
          _item.childId = _cursor.getString(_cursorIndexOfChildId);
        }
        if (_cursor.isNull(_cursorIndexOfVaccineCode)) {
          _item.vaccineCode = null;
        } else {
          _item.vaccineCode = _cursor.getString(_cursorIndexOfVaccineCode);
        }
        if (_cursor.isNull(_cursorIndexOfVaccineName)) {
          _item.vaccineName = null;
        } else {
          _item.vaccineName = _cursor.getString(_cursorIndexOfVaccineName);
        }
        _item.doseNumber = _cursor.getInt(_cursorIndexOfDoseNumber);
        _item.administeredOn = _cursor.getLong(_cursorIndexOfAdministeredOn);
        if (_cursor.isNull(_cursorIndexOfDateAdministered)) {
          _item.dateAdministered = null;
        } else {
          _item.dateAdministered = _cursor.getString(_cursorIndexOfDateAdministered);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        if (_cursor.isNull(_cursorIndexOfLotNumber)) {
          _item.lotNumber = null;
        } else {
          _item.lotNumber = _cursor.getString(_cursorIndexOfLotNumber);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfAdverseEvent);
        _item.adverseEvent = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfAdverseEventDescription)) {
          _item.adverseEventDescription = null;
        } else {
          _item.adverseEventDescription = _cursor.getString(_cursorIndexOfAdverseEventDescription);
        }
        if (_cursor.isNull(_cursorIndexOfFhirImmunizationId)) {
          _item.fhirImmunizationId = null;
        } else {
          _item.fhirImmunizationId = _cursor.getString(_cursorIndexOfFhirImmunizationId);
        }
        if (_cursor.isNull(_cursorIndexOfFhirImmunizationCode)) {
          _item.fhirImmunizationCode = null;
        } else {
          _item.fhirImmunizationCode = _cursor.getString(_cursorIndexOfFhirImmunizationCode);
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
  public List<ImmunizationEntity> getUnsyncedImmunizations() {
    final String _sql = "SELECT * FROM immunizations WHERE synced = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
      final int _cursorIndexOfVaccineCode = CursorUtil.getColumnIndexOrThrow(_cursor, "vaccineCode");
      final int _cursorIndexOfVaccineName = CursorUtil.getColumnIndexOrThrow(_cursor, "vaccineName");
      final int _cursorIndexOfDoseNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "doseNumber");
      final int _cursorIndexOfAdministeredOn = CursorUtil.getColumnIndexOrThrow(_cursor, "administeredOn");
      final int _cursorIndexOfDateAdministered = CursorUtil.getColumnIndexOrThrow(_cursor, "dateAdministered");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfLotNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "lotNumber");
      final int _cursorIndexOfAdverseEvent = CursorUtil.getColumnIndexOrThrow(_cursor, "adverseEvent");
      final int _cursorIndexOfAdverseEventDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "adverseEventDescription");
      final int _cursorIndexOfFhirImmunizationId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirImmunizationId");
      final int _cursorIndexOfFhirImmunizationCode = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirImmunizationCode");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<ImmunizationEntity> _result = new ArrayList<ImmunizationEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ImmunizationEntity _item;
        _item = new ImmunizationEntity();
        if (_cursor.isNull(_cursorIndexOfId)) {
          _item.id = null;
        } else {
          _item.id = _cursor.getString(_cursorIndexOfId);
        }
        if (_cursor.isNull(_cursorIndexOfChildId)) {
          _item.childId = null;
        } else {
          _item.childId = _cursor.getString(_cursorIndexOfChildId);
        }
        if (_cursor.isNull(_cursorIndexOfVaccineCode)) {
          _item.vaccineCode = null;
        } else {
          _item.vaccineCode = _cursor.getString(_cursorIndexOfVaccineCode);
        }
        if (_cursor.isNull(_cursorIndexOfVaccineName)) {
          _item.vaccineName = null;
        } else {
          _item.vaccineName = _cursor.getString(_cursorIndexOfVaccineName);
        }
        _item.doseNumber = _cursor.getInt(_cursorIndexOfDoseNumber);
        _item.administeredOn = _cursor.getLong(_cursorIndexOfAdministeredOn);
        if (_cursor.isNull(_cursorIndexOfDateAdministered)) {
          _item.dateAdministered = null;
        } else {
          _item.dateAdministered = _cursor.getString(_cursorIndexOfDateAdministered);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        if (_cursor.isNull(_cursorIndexOfLotNumber)) {
          _item.lotNumber = null;
        } else {
          _item.lotNumber = _cursor.getString(_cursorIndexOfLotNumber);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfAdverseEvent);
        _item.adverseEvent = _tmp != 0;
        if (_cursor.isNull(_cursorIndexOfAdverseEventDescription)) {
          _item.adverseEventDescription = null;
        } else {
          _item.adverseEventDescription = _cursor.getString(_cursorIndexOfAdverseEventDescription);
        }
        if (_cursor.isNull(_cursorIndexOfFhirImmunizationId)) {
          _item.fhirImmunizationId = null;
        } else {
          _item.fhirImmunizationId = _cursor.getString(_cursorIndexOfFhirImmunizationId);
        }
        if (_cursor.isNull(_cursorIndexOfFhirImmunizationCode)) {
          _item.fhirImmunizationCode = null;
        } else {
          _item.fhirImmunizationCode = _cursor.getString(_cursorIndexOfFhirImmunizationCode);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
