package com.pulso.game.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {ScoreEntity.class}, version = 1, exportSchema = false)
public abstract class PulsoDatabase extends RoomDatabase {

    private static PulsoDatabase instance;
    private static final String DB_NAME = "pulso_scores.db";

    public abstract ScoreDao scoreDao();

    public static synchronized PulsoDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    PulsoDatabase.class,
                    DB_NAME
            ).fallbackToDestructiveMigration().build();
        }
        return instance;
    }
}
