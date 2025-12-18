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
import com.finalprojectgroupae.immunization.data.database.entity.ReminderEntity;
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
public final class ReminderDao_Impl implements ReminderDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ReminderEntity> __insertionAdapterOfReminderEntity;

  private final EntityDeletionOrUpdateAdapter<ReminderEntity> __deletionAdapterOfReminderEntity;

  private final EntityDeletionOrUpdateAdapter<ReminderEntity> __updateAdapterOfReminderEntity;

  private final SharedSQLiteStatement __preparedStmtOfMarkReminderAsSynced;

  private final SharedSQLiteStatement __preparedStmtOfDeleteReminderById;

  public ReminderDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfReminderEntity = new EntityInsertionAdapter<ReminderEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `reminders` (`id`,`childId`,`channel`,`recipient`,`recipientId`,`message`,`status`,`channelColorRes`,`scheduledAt`,`sentAt`,`fhirCommunicationId`,`createdAt`,`updatedAt`,`synced`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ReminderEntity entity) {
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
        if (entity.channel == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.channel);
        }
        if (entity.recipient == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.recipient);
        }
        if (entity.recipientId == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.recipientId);
        }
        if (entity.message == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.message);
        }
        if (entity.status == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.status);
        }
        statement.bindLong(8, entity.channelColorRes);
        statement.bindLong(9, entity.scheduledAt);
        statement.bindLong(10, entity.sentAt);
        if (entity.fhirCommunicationId == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.fhirCommunicationId);
        }
        statement.bindLong(12, entity.createdAt);
        statement.bindLong(13, entity.updatedAt);
        final int _tmp = entity.synced ? 1 : 0;
        statement.bindLong(14, _tmp);
      }
    };
    this.__deletionAdapterOfReminderEntity = new EntityDeletionOrUpdateAdapter<ReminderEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `reminders` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ReminderEntity entity) {
        if (entity.id == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.id);
        }
      }
    };
    this.__updateAdapterOfReminderEntity = new EntityDeletionOrUpdateAdapter<ReminderEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `reminders` SET `id` = ?,`childId` = ?,`channel` = ?,`recipient` = ?,`recipientId` = ?,`message` = ?,`status` = ?,`channelColorRes` = ?,`scheduledAt` = ?,`sentAt` = ?,`fhirCommunicationId` = ?,`createdAt` = ?,`updatedAt` = ?,`synced` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ReminderEntity entity) {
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
        if (entity.channel == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.channel);
        }
        if (entity.recipient == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.recipient);
        }
        if (entity.recipientId == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.recipientId);
        }
        if (entity.message == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.message);
        }
        if (entity.status == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.status);
        }
        statement.bindLong(8, entity.channelColorRes);
        statement.bindLong(9, entity.scheduledAt);
        statement.bindLong(10, entity.sentAt);
        if (entity.fhirCommunicationId == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.fhirCommunicationId);
        }
        statement.bindLong(12, entity.createdAt);
        statement.bindLong(13, entity.updatedAt);
        final int _tmp = entity.synced ? 1 : 0;
        statement.bindLong(14, _tmp);
        if (entity.id == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, entity.id);
        }
      }
    };
    this.__preparedStmtOfMarkReminderAsSynced = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE reminders SET synced = 1, fhirCommunicationId = ?, status = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteReminderById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM reminders WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public void insertReminder(final ReminderEntity reminder) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfReminderEntity.insert(reminder);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void insertReminders(final List<ReminderEntity> reminders) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfReminderEntity.insert(reminders);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteReminder(final ReminderEntity reminder) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfReminderEntity.handle(reminder);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateReminder(final ReminderEntity reminder) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfReminderEntity.handle(reminder);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void markReminderAsSynced(final String reminderId, final String fhirId,
      final String status) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfMarkReminderAsSynced.acquire();
    int _argIndex = 1;
    if (fhirId == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, fhirId);
    }
    _argIndex = 2;
    if (status == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, status);
    }
    _argIndex = 3;
    if (reminderId == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, reminderId);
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
      __preparedStmtOfMarkReminderAsSynced.release(_stmt);
    }
  }

  @Override
  public void deleteReminderById(final String id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteReminderById.acquire();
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
      __preparedStmtOfDeleteReminderById.release(_stmt);
    }
  }

  @Override
  public List<ReminderEntity> getAllReminders() {
    final String _sql = "SELECT * FROM reminders ORDER BY scheduledAt ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
      final int _cursorIndexOfChannel = CursorUtil.getColumnIndexOrThrow(_cursor, "channel");
      final int _cursorIndexOfRecipient = CursorUtil.getColumnIndexOrThrow(_cursor, "recipient");
      final int _cursorIndexOfRecipientId = CursorUtil.getColumnIndexOrThrow(_cursor, "recipientId");
      final int _cursorIndexOfMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "message");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfChannelColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "channelColorRes");
      final int _cursorIndexOfScheduledAt = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledAt");
      final int _cursorIndexOfSentAt = CursorUtil.getColumnIndexOrThrow(_cursor, "sentAt");
      final int _cursorIndexOfFhirCommunicationId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirCommunicationId");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<ReminderEntity> _result = new ArrayList<ReminderEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ReminderEntity _item;
        _item = new ReminderEntity();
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
        if (_cursor.isNull(_cursorIndexOfChannel)) {
          _item.channel = null;
        } else {
          _item.channel = _cursor.getString(_cursorIndexOfChannel);
        }
        if (_cursor.isNull(_cursorIndexOfRecipient)) {
          _item.recipient = null;
        } else {
          _item.recipient = _cursor.getString(_cursorIndexOfRecipient);
        }
        if (_cursor.isNull(_cursorIndexOfRecipientId)) {
          _item.recipientId = null;
        } else {
          _item.recipientId = _cursor.getString(_cursorIndexOfRecipientId);
        }
        if (_cursor.isNull(_cursorIndexOfMessage)) {
          _item.message = null;
        } else {
          _item.message = _cursor.getString(_cursorIndexOfMessage);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.channelColorRes = _cursor.getInt(_cursorIndexOfChannelColorRes);
        _item.scheduledAt = _cursor.getLong(_cursorIndexOfScheduledAt);
        _item.sentAt = _cursor.getLong(_cursorIndexOfSentAt);
        if (_cursor.isNull(_cursorIndexOfFhirCommunicationId)) {
          _item.fhirCommunicationId = null;
        } else {
          _item.fhirCommunicationId = _cursor.getString(_cursorIndexOfFhirCommunicationId);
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
  public ReminderEntity getReminderById(final String id) {
    final String _sql = "SELECT * FROM reminders WHERE id = ? LIMIT 1";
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
      final int _cursorIndexOfChannel = CursorUtil.getColumnIndexOrThrow(_cursor, "channel");
      final int _cursorIndexOfRecipient = CursorUtil.getColumnIndexOrThrow(_cursor, "recipient");
      final int _cursorIndexOfRecipientId = CursorUtil.getColumnIndexOrThrow(_cursor, "recipientId");
      final int _cursorIndexOfMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "message");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfChannelColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "channelColorRes");
      final int _cursorIndexOfScheduledAt = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledAt");
      final int _cursorIndexOfSentAt = CursorUtil.getColumnIndexOrThrow(_cursor, "sentAt");
      final int _cursorIndexOfFhirCommunicationId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirCommunicationId");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final ReminderEntity _result;
      if (_cursor.moveToFirst()) {
        _result = new ReminderEntity();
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
        if (_cursor.isNull(_cursorIndexOfChannel)) {
          _result.channel = null;
        } else {
          _result.channel = _cursor.getString(_cursorIndexOfChannel);
        }
        if (_cursor.isNull(_cursorIndexOfRecipient)) {
          _result.recipient = null;
        } else {
          _result.recipient = _cursor.getString(_cursorIndexOfRecipient);
        }
        if (_cursor.isNull(_cursorIndexOfRecipientId)) {
          _result.recipientId = null;
        } else {
          _result.recipientId = _cursor.getString(_cursorIndexOfRecipientId);
        }
        if (_cursor.isNull(_cursorIndexOfMessage)) {
          _result.message = null;
        } else {
          _result.message = _cursor.getString(_cursorIndexOfMessage);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _result.channelColorRes = _cursor.getInt(_cursorIndexOfChannelColorRes);
        _result.scheduledAt = _cursor.getLong(_cursorIndexOfScheduledAt);
        _result.sentAt = _cursor.getLong(_cursorIndexOfSentAt);
        if (_cursor.isNull(_cursorIndexOfFhirCommunicationId)) {
          _result.fhirCommunicationId = null;
        } else {
          _result.fhirCommunicationId = _cursor.getString(_cursorIndexOfFhirCommunicationId);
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
  public List<ReminderEntity> getRemindersByChildId(final String childId) {
    final String _sql = "SELECT * FROM reminders WHERE childId = ? ORDER BY scheduledAt ASC";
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
      final int _cursorIndexOfChannel = CursorUtil.getColumnIndexOrThrow(_cursor, "channel");
      final int _cursorIndexOfRecipient = CursorUtil.getColumnIndexOrThrow(_cursor, "recipient");
      final int _cursorIndexOfRecipientId = CursorUtil.getColumnIndexOrThrow(_cursor, "recipientId");
      final int _cursorIndexOfMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "message");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfChannelColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "channelColorRes");
      final int _cursorIndexOfScheduledAt = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledAt");
      final int _cursorIndexOfSentAt = CursorUtil.getColumnIndexOrThrow(_cursor, "sentAt");
      final int _cursorIndexOfFhirCommunicationId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirCommunicationId");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<ReminderEntity> _result = new ArrayList<ReminderEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ReminderEntity _item;
        _item = new ReminderEntity();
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
        if (_cursor.isNull(_cursorIndexOfChannel)) {
          _item.channel = null;
        } else {
          _item.channel = _cursor.getString(_cursorIndexOfChannel);
        }
        if (_cursor.isNull(_cursorIndexOfRecipient)) {
          _item.recipient = null;
        } else {
          _item.recipient = _cursor.getString(_cursorIndexOfRecipient);
        }
        if (_cursor.isNull(_cursorIndexOfRecipientId)) {
          _item.recipientId = null;
        } else {
          _item.recipientId = _cursor.getString(_cursorIndexOfRecipientId);
        }
        if (_cursor.isNull(_cursorIndexOfMessage)) {
          _item.message = null;
        } else {
          _item.message = _cursor.getString(_cursorIndexOfMessage);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.channelColorRes = _cursor.getInt(_cursorIndexOfChannelColorRes);
        _item.scheduledAt = _cursor.getLong(_cursorIndexOfScheduledAt);
        _item.sentAt = _cursor.getLong(_cursorIndexOfSentAt);
        if (_cursor.isNull(_cursorIndexOfFhirCommunicationId)) {
          _item.fhirCommunicationId = null;
        } else {
          _item.fhirCommunicationId = _cursor.getString(_cursorIndexOfFhirCommunicationId);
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
  public List<ReminderEntity> getRemindersByStatus(final String status) {
    final String _sql = "SELECT * FROM reminders WHERE status = ? ORDER BY scheduledAt ASC";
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
      final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
      final int _cursorIndexOfChannel = CursorUtil.getColumnIndexOrThrow(_cursor, "channel");
      final int _cursorIndexOfRecipient = CursorUtil.getColumnIndexOrThrow(_cursor, "recipient");
      final int _cursorIndexOfRecipientId = CursorUtil.getColumnIndexOrThrow(_cursor, "recipientId");
      final int _cursorIndexOfMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "message");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfChannelColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "channelColorRes");
      final int _cursorIndexOfScheduledAt = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledAt");
      final int _cursorIndexOfSentAt = CursorUtil.getColumnIndexOrThrow(_cursor, "sentAt");
      final int _cursorIndexOfFhirCommunicationId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirCommunicationId");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<ReminderEntity> _result = new ArrayList<ReminderEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ReminderEntity _item;
        _item = new ReminderEntity();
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
        if (_cursor.isNull(_cursorIndexOfChannel)) {
          _item.channel = null;
        } else {
          _item.channel = _cursor.getString(_cursorIndexOfChannel);
        }
        if (_cursor.isNull(_cursorIndexOfRecipient)) {
          _item.recipient = null;
        } else {
          _item.recipient = _cursor.getString(_cursorIndexOfRecipient);
        }
        if (_cursor.isNull(_cursorIndexOfRecipientId)) {
          _item.recipientId = null;
        } else {
          _item.recipientId = _cursor.getString(_cursorIndexOfRecipientId);
        }
        if (_cursor.isNull(_cursorIndexOfMessage)) {
          _item.message = null;
        } else {
          _item.message = _cursor.getString(_cursorIndexOfMessage);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.channelColorRes = _cursor.getInt(_cursorIndexOfChannelColorRes);
        _item.scheduledAt = _cursor.getLong(_cursorIndexOfScheduledAt);
        _item.sentAt = _cursor.getLong(_cursorIndexOfSentAt);
        if (_cursor.isNull(_cursorIndexOfFhirCommunicationId)) {
          _item.fhirCommunicationId = null;
        } else {
          _item.fhirCommunicationId = _cursor.getString(_cursorIndexOfFhirCommunicationId);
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
  public List<ReminderEntity> getUnsyncedReminders() {
    final String _sql = "SELECT * FROM reminders WHERE synced = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfChildId = CursorUtil.getColumnIndexOrThrow(_cursor, "childId");
      final int _cursorIndexOfChannel = CursorUtil.getColumnIndexOrThrow(_cursor, "channel");
      final int _cursorIndexOfRecipient = CursorUtil.getColumnIndexOrThrow(_cursor, "recipient");
      final int _cursorIndexOfRecipientId = CursorUtil.getColumnIndexOrThrow(_cursor, "recipientId");
      final int _cursorIndexOfMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "message");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfChannelColorRes = CursorUtil.getColumnIndexOrThrow(_cursor, "channelColorRes");
      final int _cursorIndexOfScheduledAt = CursorUtil.getColumnIndexOrThrow(_cursor, "scheduledAt");
      final int _cursorIndexOfSentAt = CursorUtil.getColumnIndexOrThrow(_cursor, "sentAt");
      final int _cursorIndexOfFhirCommunicationId = CursorUtil.getColumnIndexOrThrow(_cursor, "fhirCommunicationId");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<ReminderEntity> _result = new ArrayList<ReminderEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ReminderEntity _item;
        _item = new ReminderEntity();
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
        if (_cursor.isNull(_cursorIndexOfChannel)) {
          _item.channel = null;
        } else {
          _item.channel = _cursor.getString(_cursorIndexOfChannel);
        }
        if (_cursor.isNull(_cursorIndexOfRecipient)) {
          _item.recipient = null;
        } else {
          _item.recipient = _cursor.getString(_cursorIndexOfRecipient);
        }
        if (_cursor.isNull(_cursorIndexOfRecipientId)) {
          _item.recipientId = null;
        } else {
          _item.recipientId = _cursor.getString(_cursorIndexOfRecipientId);
        }
        if (_cursor.isNull(_cursorIndexOfMessage)) {
          _item.message = null;
        } else {
          _item.message = _cursor.getString(_cursorIndexOfMessage);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.channelColorRes = _cursor.getInt(_cursorIndexOfChannelColorRes);
        _item.scheduledAt = _cursor.getLong(_cursorIndexOfScheduledAt);
        _item.sentAt = _cursor.getLong(_cursorIndexOfSentAt);
        if (_cursor.isNull(_cursorIndexOfFhirCommunicationId)) {
          _item.fhirCommunicationId = null;
        } else {
          _item.fhirCommunicationId = _cursor.getString(_cursorIndexOfFhirCommunicationId);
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
