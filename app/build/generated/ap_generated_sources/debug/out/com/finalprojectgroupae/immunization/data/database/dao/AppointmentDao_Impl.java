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
import com.finalprojectgroupae.immunization.data.database.entity.AppointmentEntity;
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
public final class AppointmentDao_Impl implements AppointmentDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<AppointmentEntity> __insertionAdapterOfAppointmentEntity;

  private final EntityDeletionOrUpdateAdapter<AppointmentEntity> __deletionAdapterOfAppointmentEntity;

  private final EntityDeletionOrUpdateAdapter<AppointmentEntity> __updateAdapterOfAppointmentEntity;

  private final SharedSQLiteStatement __preparedStmtOfMarkAppointmentAsSynced;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAppointmentById;

  public AppointmentDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfAppointmentEntity = new EntityInsertionAdapter<AppointmentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `appointments` (`id`,`childId`,`title`,`location`,`dateTime`,`mode`,`modeColorRes`,`fhirAppointmentId`,`status`,`createdAt`,`updatedAt`,`synced`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final AppointmentEntity entity) {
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
        if (entity.title == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.title);
        }
        if (entity.location == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.location);
        }
        statement.bindLong(5, entity.dateTime);
        if (entity.mode == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.mode);
        }
        statement.bindLong(7, entity.modeColorRes);
        if (entity.fhirAppointmentId == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.fhirAppointmentId);
        }
        if (entity.status == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.status);
        }
        statement.bindLong(10, entity.createdAt);
        statement.bindLong(11, entity.updatedAt);
        final int _tmp = entity.synced ? 1 : 0;
        statement.bindLong(12, _tmp);
      }
    };
    this.__deletionAdapterOfAppointmentEntity = new EntityDeletionOrUpdateAdapter<AppointmentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `appointments` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final AppointmentEntity entity) {
        if (entity.id == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.id);
        }
      }
    };
    this.__updateAdapterOfAppointmentEntity = new EntityDeletionOrUpdateAdapter<AppointmentEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `appointments` SET `id` = ?,`childId` = ?,`title` = ?,`location` = ?,`dateTime` = ?,`mode` = ?,`modeColorRes` = ?,`fhirAppointmentId` = ?,`status` = ?,`createdAt` = ?,`updatedAt` = ?,`synced` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final AppointmentEntity entity) {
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
        if (entity.title == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.title);
        }
        if (entity.location == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.location);
        }
        statement.bindLong(5, entity.dateTime);
        if (entity.mode == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.mode);
        }
        statement.bindLong(7, entity.modeColorRes);
        if (entity.fhirAppointmentId == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.fhirAppointmentId);
        }
        if (entity.status == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.status);
        }
        statement.bindLong(10, entity.createdAt);
        statement.bindLong(11, entity.updatedAt);
        final int _tmp = entity.synced ? 1 : 0;
        statement.bindLong(12, _tmp);
        if (entity.id == null) {
          statement.bindNull(13);
        } else {
          statement.bindString(13, entity.id);
        }
      }
    };
    this.__preparedStmtOfMarkAppointmentAsSynced = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE appointments SET synced = 1, fhirAppointmentId = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAppointmentById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM appointments WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public void insertAppointment(final AppointmentEntity appointment) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfAppointmentEntity.insert(appointment);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void insertAppointments(final List<AppointmentEntity> appointments) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfAppointmentEntity.insert(appointments);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteAppointment(final AppointmentEntity appointment) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfAppointmentEntity.handle(appointment);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateAppointment(final AppointmentEntity appointment) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfAppointmentEntity.handle(appointment);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void markAppointmentAsSynced(final String appointmentId, final String fhirId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfMarkAppointmentAsSynced.acquire();
    int _argIndex = 1;
    if (fhirId == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, fhirId);
    }
    _argIndex = 2;
    if (appointmentId == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, appointmentId);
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
      __preparedStmtOfMarkAppointmentAsSynced.release(_stmt);
    }
  }

  @Override
  public void deleteAppointmentById(final String id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAppointmentById.acquire();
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
      __preparedStmtOfDeleteAppointmentById.release(_stmt);
    }
  }

  @Override
  public List<AppointmentEntity> getAllAppointments() {
    final String _sql = "SELECT * FROM appointments ORDER BY dateTime ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
      final int _cursorIndexOfDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dateTime");
      final int _cursorIndexOfMode = CursorUtil.getColumnIndexOrThrow(_cursor, "mode");
      final int _cursorIndexOfModeColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "modeColorRes");
      final int _cursorIndexOfFhirAppointmentId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirAppointmentId");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<AppointmentEntity> _result = new ArrayList<AppointmentEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final AppointmentEntity _item;
        _item = new AppointmentEntity();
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
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _item.title = null;
        } else {
          _item.title = _cursor.getString(_cursorIndexOfTitle);
        }
        if (_cursor.isNull(_cursorIndexOfLocation)) {
          _item.location = null;
        } else {
          _item.location = _cursor.getString(_cursorIndexOfLocation);
        }
        _item.dateTime = _cursor.getLong(_cursorIndexOfDateTime);
        if (_cursor.isNull(_cursorIndexOfMode)) {
          _item.mode = null;
        } else {
          _item.mode = _cursor.getString(_cursorIndexOfMode);
        }
        _item.modeColorRes = _cursor.getInt(_cursorIndexOfModeColorRes);
        if (_cursor.isNull(_cursorIndexOfFhirAppointmentId)) {
          _item.fhirAppointmentId = null;
        } else {
          _item.fhirAppointmentId = _cursor.getString(_cursorIndexOfFhirAppointmentId);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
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
  public AppointmentEntity getAppointmentById(final String id) {
    final String _sql = "SELECT * FROM appointments WHERE id = ? LIMIT 1";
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
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
      final int _cursorIndexOfDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dateTime");
      final int _cursorIndexOfMode = CursorUtil.getColumnIndexOrThrow(_cursor, "mode");
      final int _cursorIndexOfModeColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "modeColorRes");
      final int _cursorIndexOfFhirAppointmentId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirAppointmentId");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final AppointmentEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new AppointmentEntity();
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
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _result.title = null;
        } else {
          _result.title = _cursor.getString(_cursorIndexOfTitle);
        }
        if (_cursor.isNull(_cursorIndexOfLocation)) {
          _result.location = null;
        } else {
          _result.location = _cursor.getString(_cursorIndexOfLocation);
        }
        _result.dateTime = _cursor.getLong(_cursorIndexOfDateTime);
        if (_cursor.isNull(_cursorIndexOfMode)) {
          _result.mode = null;
        } else {
          _result.mode = _cursor.getString(_cursorIndexOfMode);
        }
        _result.modeColorRes = _cursor.getInt(_cursorIndexOfModeColorRes);
        if (_cursor.isNull(_cursorIndexOfFhirAppointmentId)) {
          _result.fhirAppointmentId = null;
        } else {
          _result.fhirAppointmentId = _cursor.getString(_cursorIndexOfFhirAppointmentId);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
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
  public List<AppointmentEntity> getAppointmentsByChildId(final String childId) {
    final String _sql = "SELECT * FROM appointments WHERE childId = ? ORDER BY dateTime ASC";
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
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
      final int _cursorIndexOfDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dateTime");
      final int _cursorIndexOfMode = CursorUtil.getColumnIndexOrThrow(_cursor, "mode");
      final int _cursorIndexOfModeColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "modeColorRes");
      final int _cursorIndexOfFhirAppointmentId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirAppointmentId");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<AppointmentEntity> _result = new ArrayList<AppointmentEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final AppointmentEntity _item;
        _item = new AppointmentEntity();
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
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _item.title = null;
        } else {
          _item.title = _cursor.getString(_cursorIndexOfTitle);
        }
        if (_cursor.isNull(_cursorIndexOfLocation)) {
          _item.location = null;
        } else {
          _item.location = _cursor.getString(_cursorIndexOfLocation);
        }
        _item.dateTime = _cursor.getLong(_cursorIndexOfDateTime);
        if (_cursor.isNull(_cursorIndexOfMode)) {
          _item.mode = null;
        } else {
          _item.mode = _cursor.getString(_cursorIndexOfMode);
        }
        _item.modeColorRes = _cursor.getInt(_cursorIndexOfModeColorRes);
        if (_cursor.isNull(_cursorIndexOfFhirAppointmentId)) {
          _item.fhirAppointmentId = null;
        } else {
          _item.fhirAppointmentId = _cursor.getString(_cursorIndexOfFhirAppointmentId);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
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
  public List<AppointmentEntity> getAppointmentsByDateRange(final long startTime,
      final long endTime) {
    final String _sql = "SELECT * FROM appointments WHERE dateTime >= ? AND dateTime <= ? ORDER BY dateTime ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, startTime);
    _argIndex = 2;
    _statement.bindLong(_argIndex, endTime);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
      final int _cursorIndexOfDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dateTime");
      final int _cursorIndexOfMode = CursorUtil.getColumnIndexOrThrow(_cursor, "mode");
      final int _cursorIndexOfModeColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "modeColorRes");
      final int _cursorIndexOfFhirAppointmentId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirAppointmentId");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<AppointmentEntity> _result = new ArrayList<AppointmentEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final AppointmentEntity _item;
        _item = new AppointmentEntity();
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
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _item.title = null;
        } else {
          _item.title = _cursor.getString(_cursorIndexOfTitle);
        }
        if (_cursor.isNull(_cursorIndexOfLocation)) {
          _item.location = null;
        } else {
          _item.location = _cursor.getString(_cursorIndexOfLocation);
        }
        _item.dateTime = _cursor.getLong(_cursorIndexOfDateTime);
        if (_cursor.isNull(_cursorIndexOfMode)) {
          _item.mode = null;
        } else {
          _item.mode = _cursor.getString(_cursorIndexOfMode);
        }
        _item.modeColorRes = _cursor.getInt(_cursorIndexOfModeColorRes);
        if (_cursor.isNull(_cursorIndexOfFhirAppointmentId)) {
          _item.fhirAppointmentId = null;
        } else {
          _item.fhirAppointmentId = _cursor.getString(_cursorIndexOfFhirAppointmentId);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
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
  public List<AppointmentEntity> getUnsyncedAppointments() {
    final String _sql = "SELECT * FROM appointments WHERE synced = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
      final int _cursorIndexOfDateTime = CursorUtil.getColumnIndexOrThrow(_cursor, "dateTime");
      final int _cursorIndexOfMode = CursorUtil.getColumnIndexOrThrow(_cursor, "mode");
      final int _cursorIndexOfModeColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "modeColorRes");
      final int _cursorIndexOfFhirAppointmentId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirAppointmentId");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<AppointmentEntity> _result = new ArrayList<AppointmentEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final AppointmentEntity _item;
        _item = new AppointmentEntity();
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
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _item.title = null;
        } else {
          _item.title = _cursor.getString(_cursorIndexOfTitle);
        }
        if (_cursor.isNull(_cursorIndexOfLocation)) {
          _item.location = null;
        } else {
          _item.location = _cursor.getString(_cursorIndexOfLocation);
        }
        _item.dateTime = _cursor.getLong(_cursorIndexOfDateTime);
        if (_cursor.isNull(_cursorIndexOfMode)) {
          _item.mode = null;
        } else {
          _item.mode = _cursor.getString(_cursorIndexOfMode);
        }
        _item.modeColorRes = _cursor.getInt(_cursorIndexOfModeColorRes);
        if (_cursor.isNull(_cursorIndexOfFhirAppointmentId)) {
          _item.fhirAppointmentId = null;
        } else {
          _item.fhirAppointmentId = _cursor.getString(_cursorIndexOfFhirAppointmentId);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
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
