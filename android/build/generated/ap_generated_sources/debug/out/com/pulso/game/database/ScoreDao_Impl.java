package com.pulso.game.database;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@SuppressWarnings({"unchecked", "deprecation"})
public final class ScoreDao_Impl implements ScoreDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ScoreEntity> __insertionAdapterOfScoreEntity;

  public ScoreDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfScoreEntity = new EntityInsertionAdapter<ScoreEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `scores` (`id`,`level`,`score`,`pulsos`,`rebotes`,`timestamp`,`fecha`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ScoreEntity entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.level);
        statement.bindLong(3, entity.score);
        statement.bindLong(4, entity.pulsos);
        statement.bindLong(5, entity.rebotes);
        statement.bindLong(6, entity.timestamp);
        if (entity.fecha == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.fecha);
        }
      }
    };
  }

  @Override
  public void insertScore(final ScoreEntity score) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfScoreEntity.insert(score);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public List<ScoreEntity> getTopScores() {
    final String _sql = "SELECT * FROM scores ORDER BY score DESC LIMIT 20";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
      final int _cursorIndexOfScore = CursorUtil.getColumnIndexOrThrow(_cursor, "score");
      final int _cursorIndexOfPulsos = CursorUtil.getColumnIndexOrThrow(_cursor, "pulsos");
      final int _cursorIndexOfRebotes = CursorUtil.getColumnIndexOrThrow(_cursor, "rebotes");
      final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
      final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
      final List<ScoreEntity> _result = new ArrayList<ScoreEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ScoreEntity _item;
        final int _tmpLevel;
        _tmpLevel = _cursor.getInt(_cursorIndexOfLevel);
        final int _tmpScore;
        _tmpScore = _cursor.getInt(_cursorIndexOfScore);
        final int _tmpPulsos;
        _tmpPulsos = _cursor.getInt(_cursorIndexOfPulsos);
        final int _tmpRebotes;
        _tmpRebotes = _cursor.getInt(_cursorIndexOfRebotes);
        final long _tmpTimestamp;
        _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
        final String _tmpFecha;
        if (_cursor.isNull(_cursorIndexOfFecha)) {
          _tmpFecha = null;
        } else {
          _tmpFecha = _cursor.getString(_cursorIndexOfFecha);
        }
        _item = new ScoreEntity(_tmpLevel,_tmpScore,_tmpPulsos,_tmpRebotes,_tmpTimestamp,_tmpFecha);
        _item.id = _cursor.getInt(_cursorIndexOfId);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<ScoreEntity> getTopScoresByLevel(final int level) {
    final String _sql = "SELECT * FROM scores WHERE level = ? ORDER BY score DESC LIMIT 10";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, level);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
      final int _cursorIndexOfScore = CursorUtil.getColumnIndexOrThrow(_cursor, "score");
      final int _cursorIndexOfPulsos = CursorUtil.getColumnIndexOrThrow(_cursor, "pulsos");
      final int _cursorIndexOfRebotes = CursorUtil.getColumnIndexOrThrow(_cursor, "rebotes");
      final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
      final int _cursorIndexOfFecha = CursorUtil.getColumnIndexOrThrow(_cursor, "fecha");
      final List<ScoreEntity> _result = new ArrayList<ScoreEntity>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ScoreEntity _item;
        final int _tmpLevel;
        _tmpLevel = _cursor.getInt(_cursorIndexOfLevel);
        final int _tmpScore;
        _tmpScore = _cursor.getInt(_cursorIndexOfScore);
        final int _tmpPulsos;
        _tmpPulsos = _cursor.getInt(_cursorIndexOfPulsos);
        final int _tmpRebotes;
        _tmpRebotes = _cursor.getInt(_cursorIndexOfRebotes);
        final long _tmpTimestamp;
        _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
        final String _tmpFecha;
        if (_cursor.isNull(_cursorIndexOfFecha)) {
          _tmpFecha = null;
        } else {
          _tmpFecha = _cursor.getString(_cursorIndexOfFecha);
        }
        _item = new ScoreEntity(_tmpLevel,_tmpScore,_tmpPulsos,_tmpRebotes,_tmpTimestamp,_tmpFecha);
        _item.id = _cursor.getInt(_cursorIndexOfId);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public int getHighScore() {
    final String _sql = "SELECT MAX(score) FROM scores";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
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
